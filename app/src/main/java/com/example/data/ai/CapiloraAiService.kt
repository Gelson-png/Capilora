package com.example.data.ai

import android.util.Log
import com.example.data.model.HairGoal
import com.example.data.model.HairLength
import com.example.data.model.HairPorosity
import com.example.data.model.HairType
import com.example.data.model.ProtocolStage
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CapiloraAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedProtocolDraft(
    val dayLabel: String,
    val stage: ProtocolStage,
    val title: String,
    val description: String,
    val durationMinutes: Int
)

class CapiloraAiService {

    private val advisorSystemInstruction = content {
        text(
            "És a Consultora Capilar IA da plataforma CAPILORA ('A beleza começa na raiz'). " +
                "Respondes sempre em português elegante, acolhedor, educativo e prático. " +
                "Focas em cuidados capilares naturais, ingredientes botânicos (gengibre, alecrim, babosa, karité, hibisco, baobá), " +
                "saúde cosmética do couro cabeludo, cabelos crespos, cacheados, ondulados, lisos e tranças protetoras. " +
                "Nunca apresentes diagnósticos médicos nem prescrevas tratamentos clínicos."
        )
    }

    private fun createAdvisorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = advisorSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryAdvisorModel by lazy {
        createAdvisorModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackAdvisorModel by lazy {
        createAdvisorModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val protocolSchema = Schema.obj(
        properties = mapOf(
            "steps" to Schema.array(
                description = "Lista de 3 etapas práticas do cronograma semanal natural.",
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "Dia da semana, ex: Segunda, Quarta, Sábado"),
                        "stage" to Schema.enumeration(
                            values = listOf("HIDRATACAO", "NUTRICAO", "RECONSTRUCAO", "DETOX", "MASSAGEM"),
                            description = "Fase do protocolo"
                        ),
                        "title" to Schema.string(description = "Título curto e claro da etapa (máx 70 caracteres)"),
                        "description" to Schema.string(description = "Instrução prática com ingredientes naturais (máx 260 caracteres)"),
                        "durationMinutes" to Schema.integer(description = "Tempo estimado em minutos entre 5 e 60")
                    )
                )
            )
        )
    )

    private fun createProtocolModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = advisorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = protocolSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryProtocolModel by lazy {
        createProtocolModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackProtocolModel by lazy {
        createProtocolModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun formatProfileContext(profile: UserProfile?): String {
        val hairType = HairType.fromRaw(profile?.hairType.orEmpty())
        val hairLength = HairLength.fromRaw(profile?.hairLength.orEmpty())
        val hairGoal = HairGoal.fromRaw(profile?.hairGoal.orEmpty())
        val porosity = HairPorosity.fromRaw(profile?.porosity.orEmpty())
        return buildString {
            appendLine("- Tipo de cabelo: ${hairType.label}")
            appendLine("- Comprimento: ${hairLength.label}")
            appendLine("- Objetivo principal: ${hairGoal.label}")
            appendLine("- Porosidade: ${porosity.label}")
            if (!profile?.characteristics.isNullOrEmpty()) {
                appendLine("- Características: ${profile?.characteristics?.joinToString(", ")}")
            }
            if (!profile?.difficulties.isNullOrEmpty()) {
                appendLine("- Dificuldades: ${profile?.difficulties?.joinToString(", ")}")
            }
            if (!profile?.habits.isNullOrEmpty()) {
                appendLine("- Hábitos: ${profile?.habits?.joinToString(", ")}")
            }
            if (!profile?.preferences.isNullOrEmpty()) {
                appendLine("- Preferências: ${profile?.preferences?.joinToString(", ")}")
            }
        }
    }

    suspend fun streamHairAdvice(
        question: String,
        profile: UserProfile?,
        onPartialText: (String) -> Unit
    ): String {
        val enrichedPrompt = buildString {
            appendLine("Perfil capilar educativo da utilizadora:")
            append(formatProfileContext(profile))
            appendLine()
            appendLine("Pedido da utilizadora: $question")
        }

        return runWithFallback(primaryAdvisorModel, fallbackAdvisorModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generatePersonalizedProtocol(profile: UserProfile?): List<GeneratedProtocolDraft> {
        val prompt = buildString {
            appendLine("Cria um protocolo capilar semanal natural com exatamente 3 etapas (Segunda, Quarta e Sábado) em português para:")
            append(formatProfileContext(profile))
            appendLine("Inclui receitas naturais práticas e educativas sem fazer diagnósticos médicos.")
        }

        val jsonString = runWithFallback(primaryProtocolModel, fallbackProtocolModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("O modelo devolveu uma resposta vazia.")
        }

        val root = JSONObject(jsonString)
        val stepsArray = root.getJSONArray("steps")
        return (0 until stepsArray.length()).map { index ->
            val obj = stepsArray.getJSONObject(index)
            GeneratedProtocolDraft(
                dayLabel = obj.optString("dayLabel", "Dia ${index + 1}").take(40),
                stage = ProtocolStage.fromRaw(obj.optString("stage", "HIDRATACAO")),
                title = obj.optString("title", "Cuidado Natural").take(100),
                description = obj.optString("description", "").take(500),
                durationMinutes = obj.optInt("durationMinutes", 20).coerceIn(5, 180)
            )
        }
    }
}
