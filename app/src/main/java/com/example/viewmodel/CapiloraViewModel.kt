package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPreferences
import com.example.core.PreferencesStore
import com.example.data.ai.CapiloraAiService
import com.example.data.model.CustomHairTip
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteItemType
import com.example.data.model.GrowthLog
import com.example.data.model.HairGoal
import com.example.data.model.HairLength
import com.example.data.model.HairPorosity
import com.example.data.model.HairType
import com.example.data.model.ManualPaymentMethod
import com.example.data.model.ManualPaymentRequest
import com.example.data.model.ProtocolStage
import com.example.data.model.ProtocolStep
import com.example.data.model.ScalpHealth
import com.example.data.model.TipCategory
import com.example.data.model.UserProfile
import com.example.data.model.VideoLike
import com.example.data.model.AdminContentItem
import com.example.data.model.AdminContentType
import com.example.data.model.AdminUserRecord
import com.example.data.repository.CapiloraRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "CapiloraViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiAdvisorState {
    data object Idle : AiAdvisorState
    data object Loading : AiAdvisorState
    data class Streaming(val text: String) : AiAdvisorState
    data class Success(val text: String) : AiAdvisorState
    data class Error(val message: String) : AiAdvisorState
}

class CapiloraViewModel(
    private val repository: CapiloraRepository,
    private val preferencesStore: PreferencesStore,
    private val aiService: CapiloraAiService,
    private val initialDisplayName: String?
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppPreferences())

    val userProfileState: StateFlow<DataUiState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar perfil."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val protocolState: StateFlow<DataUiState<List<ProtocolStep>>> = repository.observeProtocolSteps()
        .map<List<ProtocolStep>, DataUiState<List<ProtocolStep>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar protocolo."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val growthLogsState: StateFlow<DataUiState<List<GrowthLog>>> = repository.observeGrowthLogs()
        .map<List<GrowthLog>, DataUiState<List<GrowthLog>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar progresso."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val favoritesState: StateFlow<DataUiState<List<FavoriteItem>>> = repository.observeFavorites()
        .map<List<FavoriteItem>, DataUiState<List<FavoriteItem>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar favoritos."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val videoLikesState: StateFlow<DataUiState<List<VideoLike>>> = repository.observeVideoLikes()
        .map<List<VideoLike>, DataUiState<List<VideoLike>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar gostos."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val customTipsState: StateFlow<DataUiState<List<CustomHairTip>>> = repository.observeCustomTips()
        .map<List<CustomHairTip>, DataUiState<List<CustomHairTip>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar dicas."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val paymentRequestsState: StateFlow<DataUiState<List<ManualPaymentRequest>>> =
        repository.observePaymentRequests()
            .map<List<ManualPaymentRequest>, DataUiState<List<ManualPaymentRequest>>> {
                DataUiState.Success(it)
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                emit(DataUiState.Error(root.message ?: "Erro ao carregar pedidos."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    private val _aiAdvisorState = MutableStateFlow<AiAdvisorState>(AiAdvisorState.Idle)
    val aiAdvisorState: StateFlow<AiAdvisorState> = _aiAdvisorState.asStateFlow()

    private val _isGeneratingProtocol = MutableStateFlow(false)
    val isGeneratingProtocol: StateFlow<Boolean> = _isGeneratingProtocol.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialProfile(initialDisplayName)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    private fun currentProfile(): UserProfile? =
        (userProfileState.value as? DataUiState.Success)?.data

    // --- PROFILE & QUESTIONNAIRE ---

    fun saveProfile(
        displayName: String,
        hairType: HairType,
        hairLength: HairLength,
        hairGoal: HairGoal,
        porosity: HairPorosity,
        characteristics: List<String>,
        difficulties: List<String>,
        habits: List<String>,
        preferences: List<String>
    ) {
        viewModelScope.launch {
            val result = repository.updateUserProfile(
                displayName = displayName,
                hairType = hairType,
                hairLength = hairLength,
                hairGoal = hairGoal,
                porosity = porosity,
                characteristics = characteristics,
                difficulties = difficulties,
                habits = habits,
                preferences = preferences,
                onboardingCompleted = true
            )
            if (result.isSuccess) {
                showMessage("Questionário e perfil capilar guardados na tua conta.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Não foi possível atualizar o perfil.")
            }
        }
    }

    // --- PROTOCOL ---

    fun addProtocolStep(
        dayLabel: String,
        stage: ProtocolStage,
        title: String,
        description: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            val result = repository.addProtocolStep(dayLabel, stage, title, description, durationMinutes)
            if (result.isSuccess) {
                showMessage("Etapa adicionada ao teu protocolo.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao guardar etapa.")
            }
        }
    }

    fun toggleProtocolStep(stepId: String, completed: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleProtocolStep(stepId, completed)
            if (result.isFailure) {
                showMessage("Não foi possível atualizar a etapa.")
            }
        }
    }

    fun deleteProtocolStep(stepId: String) {
        viewModelScope.launch {
            val result = repository.deleteProtocolStep(stepId)
            if (result.isSuccess) {
                showMessage("Etapa removida do protocolo.")
            } else {
                showMessage("Erro ao remover etapa.")
            }
        }
    }

    fun updateProtocolStep(
        stepId: String,
        dayLabel: String,
        stage: ProtocolStage,
        title: String,
        description: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            val result = repository.updateProtocolStep(stepId, dayLabel, stage, title, description, durationMinutes)
            if (result.isSuccess) {
                showMessage("Etapa atualizada com sucesso.")
            } else {
                showMessage("Não foi possível atualizar a etapa.")
            }
        }
    }

    fun generateProtocolWithAi() {
        if (_isGeneratingProtocol.value) return
        viewModelScope.launch {
            _isGeneratingProtocol.value = true
            try {
                val drafts = aiService.generatePersonalizedProtocol(currentProfile())
                var savedCount = 0
                for (draft in drafts) {
                    val res = repository.addProtocolStep(
                        dayLabel = draft.dayLabel,
                        stage = draft.stage,
                        title = draft.title,
                        description = draft.description,
                        durationMinutes = draft.durationMinutes
                    )
                    if (res.isSuccess) savedCount++
                }
                showMessage("Protocolo IA criado: $savedCount etapas personalizadas guardadas.")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Protocol AI generation timed out", e)
                showMessage("A geração do protocolo expirou. Tenta novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Protocol AI generation failed", e)
                showMessage(e.localizedMessage ?: "Falha ao gerar protocolo com IA.")
            } finally {
                _isGeneratingProtocol.value = false
            }
        }
    }

    // --- AI ADVISOR ---

    fun askAiAdvisor(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) return
        viewModelScope.launch {
            _aiAdvisorState.value = AiAdvisorState.Loading
            try {
                val fullReply = aiService.streamHairAdvice(
                    question = cleanQuestion,
                    profile = currentProfile()
                ) { partial ->
                    _aiAdvisorState.value = AiAdvisorState.Streaming(partial)
                }
                if (fullReply.isNotBlank()) {
                    _aiAdvisorState.value = AiAdvisorState.Success(fullReply)
                } else {
                    _aiAdvisorState.value = AiAdvisorState.Error("A Consultora IA não devolveu resposta.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI advisor timed out", e)
                _aiAdvisorState.value = AiAdvisorState.Error("Tempo limite excedido. Tenta novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI advisor failed", e)
                _aiAdvisorState.value = AiAdvisorState.Error(
                    e.localizedMessage ?: "Não foi possível obter resposta da Consultora IA."
                )
            }
        }
    }

    // --- GROWTH LOGS ---

    fun addGrowthLog(lengthCm: Double, scalpHealth: ScalpHealth, notes: String, photoUri: android.net.Uri?) {
        viewModelScope.launch {
            var photoUrl = ""
            if (photoUri != null) {
                val uploadRes = repository.uploadFileToStorage(photoUri, "evolution_photos")
                if (uploadRes.isSuccess) {
                    photoUrl = uploadRes.getOrNull().orEmpty()
                }
            }
            val result = repository.addGrowthLog(lengthCm, scalpHealth, notes, photoUrl)
            if (result.isSuccess) {
                showMessage("Registo de progresso e fotografia guardados.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao guardar medição.")
            }
        }
    }

    fun deleteGrowthLog(logId: String) {
        viewModelScope.launch {
            val result = repository.deleteGrowthLog(logId)
            if (result.isSuccess) {
                showMessage("Registo removido.")
            } else {
                showMessage("Não foi possível remover o registo.")
            }
        }
    }

    // --- FAVORITES & VIDEO LIKES ---

    fun toggleFavorite(
        itemId: String,
        itemType: FavoriteItemType,
        title: String,
        subtitle: String,
        category: String,
        currentlyFavorite: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(
                itemId = itemId,
                itemType = itemType,
                title = title,
                subtitle = subtitle,
                category = category,
                currentlyFavorite = currentlyFavorite
            )
            if (result.isSuccess) {
                showMessage(if (currentlyFavorite) "Removido dos favoritos." else "Guardado nos favoritos.")
            } else {
                showMessage("Erro ao atualizar favoritos.")
            }
        }
    }

    fun toggleVideoLike(videoId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleVideoLike(videoId, currentlyLiked)
            if (result.isFailure) {
                showMessage("Não foi possível atualizar o gosto do vídeo.")
            }
        }
    }

    // --- CUSTOM TIPS MANAGEMENT ---

    fun addCustomTip(
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ) {
        viewModelScope.launch {
            val result = repository.addCustomTip(title, category, summary, readMinutes, premiumOnly, actionSteps)
            if (result.isSuccess) {
                showMessage("Dica guardada com sucesso.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao guardar dica.")
            }
        }
    }

    fun updateCustomTip(
        tipId: String,
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ) {
        viewModelScope.launch {
            val result = repository.updateCustomTip(tipId, title, category, summary, readMinutes, premiumOnly, actionSteps)
            if (result.isSuccess) {
                showMessage("Dica atualizada com sucesso.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar dica.")
            }
        }
    }

    fun deleteCustomTip(tipId: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomTip(tipId)
            if (result.isSuccess) {
                showMessage("Dica removida.")
            } else {
                showMessage("Erro ao remover dica.")
            }
        }
    }

    // --- MANUAL PAYMENTS ---

    fun submitPaymentRequest(
        itemTitle: String,
        itemCategory: String,
        amountLabel: String,
        paymentMethod: ManualPaymentMethod,
        referenceCode: String
    ) {
        viewModelScope.launch {
            val result = repository.submitManualPaymentRequest(
                itemTitle = itemTitle,
                itemCategory = itemCategory,
                amountLabel = amountLabel,
                paymentMethod = paymentMethod,
                referenceCode = referenceCode
            )
            if (result.isSuccess) {
                showMessage("Pedido registado como PENDENTE para validação manual.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao submeter pedido.")
            }
        }
    }

    // --- CLIENT SETTINGS ---

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDarkMode(enabled) }
    }

    fun setDataSaver(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDataSaver(enabled) }
    }

    fun setDailyReminders(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDailyReminders(enabled) }
    }

    val adminContentState: StateFlow<DataUiState<List<AdminContentItem>>> = repository.observeAdminContent()
        .map<List<AdminContentItem>, DataUiState<List<AdminContentItem>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar conteúdos administrativos."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val adminUsersState: StateFlow<DataUiState<List<AdminUserRecord>>> = repository.observeAllUsers()
        .map<List<AdminUserRecord>, DataUiState<List<AdminUserRecord>>> { DataUiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            emit(DataUiState.Error(root.message ?: "Erro ao carregar clientes."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    fun saveAdminContent(
        contentId: String?,
        title: String,
        contentType: AdminContentType,
        category: String,
        summary: String,
        details: String,
        mediaUri: android.net.Uri?,
        coverUri: android.net.Uri?,
        existingMediaUrl: String,
        existingCoverUrl: String,
        premiumOnly: Boolean,
        published: Boolean
    ) {
        viewModelScope.launch {
            var mediaUrl = existingMediaUrl
            if (mediaUri != null) {
                val res = repository.uploadFileToStorage(mediaUri, "admin_media")
                if (res.isSuccess) mediaUrl = res.getOrNull().orEmpty()
            }
            var coverUrl = existingCoverUrl
            if (coverUri != null) {
                val res = repository.uploadFileToStorage(coverUri, "admin_covers")
                if (res.isSuccess) coverUrl = res.getOrNull().orEmpty()
            }
            val result = repository.saveAdminContent(
                contentId = contentId,
                title = title,
                contentType = contentType,
                category = category,
                summary = summary,
                details = details,
                mediaUrl = mediaUrl,
                coverUrl = coverUrl,
                premiumOnly = premiumOnly,
                published = published
            )
            if (result.isSuccess) {
                showMessage("Conteúdo guardado e publicado com sucesso.")
            } else {
                showMessage(result.exceptionOrNull()?.localizedMessage ?: "Erro ao guardar conteúdo.")
            }
        }
    }

    fun deleteAdminContent(contentId: String) {
        viewModelScope.launch {
            val result = repository.deleteAdminContent(contentId)
            if (result.isSuccess) {
                showMessage("Conteúdo eliminado.")
            } else {
                showMessage("Erro ao eliminar conteúdo.")
            }
        }
    }

    fun suspendUser(userId: String, suspended: Boolean) {
        viewModelScope.launch {
            val result = repository.suspendUser(userId, suspended)
            if (result.isSuccess) {
                showMessage(if (suspended) "Conta suspensa." else "Conta reativada.")
            } else {
                showMessage("Erro ao atualizar estado da conta.")
            }
        }
    }

    fun approvePaymentRequest(requestId: String, userId: String, status: String) {
        viewModelScope.launch {
            val result = repository.approvePaymentRequest(requestId, userId, status)
            if (result.isSuccess) {
                showMessage("Pedido atualizado para $status.")
            } else {
                showMessage("Erro ao atualizar pedido.")
            }
        }
    }

    fun setCompactCards(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setCompactCards(enabled) }
    }

    val notificationsState: StateFlow<DataUiState<List<com.example.data.model.CapiloraNotification>>> =
        repository.observeNotificationsList()
            .map<List<com.example.data.model.CapiloraNotification>, DataUiState<List<com.example.data.model.CapiloraNotification>>> {
                DataUiState.Success(it)
            }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                emit(DataUiState.Error(root.message ?: "Erro ao carregar notificações."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesStore.setLanguageCode(code)
            showMessage("Idioma alterado para ${code.uppercase()}.")
        }
    }
}
