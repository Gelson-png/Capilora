package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HairType(val label: String) {
    CRESPO("Crespo (4A-4C)"),
    CACHEADO("Cacheado (3A-3C)"),
    ONDULADO("Ondulado (2A-2C)"),
    LISO("Liso (1A-1C)"),
    TRANSICAO("Em Transição"),
    TRANCAS("Com Tranças / Protetor");

    companion object {
        fun fromRaw(raw: String): HairType =
            entries.firstOrNull { it.name == raw } ?: CRESPO
    }
}

enum class HairLength(val label: String) {
    CURTO("Curto (até orelha/nuca)"),
    MEDIO("Médio (ombros)"),
    LONGO("Longo (meio das costas)"),
    MUITO_LONGO("Muito longo (cintura+)");

    companion object {
        fun fromRaw(raw: String): HairLength =
            entries.firstOrNull { it.name == raw } ?: MEDIO
    }
}

enum class HairGoal(val label: String) {
    CRESCIMENTO("Crescimento Saudável"),
    HIDRATACAO("Hidratação Profunda"),
    FORTALECIMENTO("Fortalecimento da Raiz"),
    DEFINICAO("Definição e Brilho"),
    ANTIQUEDA("Redução de Quebra");

    companion object {
        fun fromRaw(raw: String): HairGoal =
            entries.firstOrNull { it.name == raw } ?: CRESCIMENTO
    }
}

enum class HairPorosity(val label: String) {
    BAIXA("Porosidade Baixa"),
    MEDIA("Porosidade Média"),
    ALTA("Porosidade Alta");

    companion object {
        fun fromRaw(raw: String): HairPorosity =
            entries.firstOrNull { it.name == raw } ?: MEDIA
    }
}

enum class ProtocolStage(val label: String) {
    HIDRATACAO("Hidratação"),
    NUTRICAO("Nutrição"),
    RECONSTRUCAO("Reconstrução"),
    DETOX("Detox da Raiz"),
    MASSAGEM("Massagem Capilar");

    companion object {
        fun fromRaw(raw: String): ProtocolStage =
            entries.firstOrNull { it.name == raw } ?: HIDRATACAO
    }
}

enum class ScalpHealth(val label: String) {
    OTIMO("Ótimo"),
    EQUILIBRADO("Equilibrado"),
    SENSIVEL("Sensível"),
    SECO("Seco");

    companion object {
        fun fromRaw(raw: String): ScalpHealth =
            entries.firstOrNull { it.name == raw } ?: EQUILIBRADO
    }
}

enum class TipCategory(val label: String) {
    HIDRATACAO("Hidratação"),
    NUTRICAO("Nutrição"),
    HIGIENE("Higiene"),
    CRESCIMENTO("Crescimento saudável"),
    PROTECAO("Proteção"),
    TRANCAS("Tranças"),
    CUIDADOS_DIARIOS("Cuidados diários");

    companion object {
        fun fromRaw(raw: String): TipCategory =
            entries.firstOrNull { it.name == raw } ?: HIDRATACAO
    }
}

enum class FavoriteItemType(val label: String) {
    RECEITA("Receita"),
    VIDEO("Vídeo"),
    DICA("Dica"),
    AUDIO("Áudio"),
    EBOOK("E-book"),
    CURSO("Curso"),
    AULA("Aula"),
    PROTOCOLO("Protocolo"),
    PRODUTO("Produto");

    companion object {
        fun fromRaw(raw: String): FavoriteItemType =
            entries.firstOrNull { it.name == raw } ?: RECEITA
    }
}

enum class ManualPaymentMethod(val label: String) {
    TRANSFERENCIA("Transferência Bancária"),
    MULTICAIXA("Multicaixa Express"),
    MBWAY("MB WAY"),
    DEPOSITO("Depósito Direto");

    companion object {
        fun fromRaw(raw: String): ManualPaymentMethod =
            entries.firstOrNull { it.name == raw } ?: TRANSFERENCIA
    }
}

object HairQuestionnaireOptions {
    val characteristics = listOf(
        "Fios finos",
        "Fios grossos",
        "Couro cabeludo seco",
        "Couro cabeludo oleoso",
        "Volume natural",
        "Pontas delicadas"
    )
    val difficulties = listOf(
        "Ressecamento",
        "Quebra nas pontas",
        "Frizz excessivo",
        "Crescimento lento",
        "Falta de brilho",
        "Nós ao desembaraçar"
    )
    val habits = listOf(
        "Lava 1-2x por semana",
        "Usa touca de cetim",
        "Faz umectação natural",
        "Usa tranças protetoras",
        "Usa fontes de calor",
        "Faz massagem na raiz"
    )
    val preferences = listOf(
        "Receitas 100% naturais",
        "Rotina rápida (<20 min)",
        "Óleos africanos puros",
        "Cuidados com tranças",
        "Ingredientes económicos",
        "Cronograma semanal guiado"
    )
}

// --- FIRESTORE DATA MODELS (1:1 PARITY WITH firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "Membro Capilora",
    val photoUrl: String = "",
    val recoveryCode: String = "",
    val hairType: String = HairType.CRESPO.name,
    val hairLength: String = HairLength.MEDIO.name,
    val hairGoal: String = HairGoal.CRESCIMENTO.name,
    val porosity: String = HairPorosity.MEDIA.name,
    val characteristics: List<String> = emptyList(),
    val difficulties: List<String> = emptyList(),
    val habits: List<String> = emptyList(),
    val preferences: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val planTier: String = "FREE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProtocolStep(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayLabel: String = "Segunda",
    val stage: String = ProtocolStage.HIDRATACAO.name,
    val title: String = "",
    val description: String = "",
    val durationMinutes: Int = 25,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GrowthLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lengthCm: Double = 25.0,
    val scalpHealth: String = ScalpHealth.EQUILIBRADO.name,
    val notes: String = "",
    val photoUrl: String = "",
    val recordedDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = FavoriteItemType.RECEITA.name,
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoLike(
    @DocumentId val id: String = "",
    val userId: String = "",
    val videoId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomHairTip(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = TipCategory.HIDRATACAO.name,
    val summary: String = "",
    val readMinutes: Int = 2,
    val premiumOnly: Boolean = false,
    val actionSteps: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ManualPaymentRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemTitle: String = "",
    val itemCategory: String = "PREMIUM",
    val amountLabel: String = "",
    val paymentMethod: String = ManualPaymentMethod.TRANSFERENCIA.name,
    val referenceCode: String = "",
    val status: String = "PENDENTE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- EDITORIAL CATALOG MODELS ---

data class NaturalRecipe(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val frequencyLabel: String,
    val benefit: String,
    val ingredients: List<String>,
    val materials: List<String>,
    val steps: List<String>,
    val usageInstructions: String,
    val educationalBenefits: List<String>,
    val precautions: List<String>,
    val premiumOnly: Boolean,
    @DrawableRes val imageRes: Int
)

data class HairVideoLesson(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val durationSeconds: Int,
    val instructor: String,
    val summary: String,
    val chapters: List<String>,
    val premiumOnly: Boolean,
    @DrawableRes val imageRes: Int
)

data class DailyHairTip(
    val id: String,
    val title: String,
    val category: TipCategory,
    val readMinutes: Int,
    val summary: String,
    val actionChecklist: List<String>,
    val premiumOnly: Boolean = false,
    val customDocId: String? = null
)

data class StoreProduct(
    val id: String,
    val name: String,
    val category: String,
    val priceLabel: String,
    val volumeLabel: String,
    val summary: String,
    val keyBotanicals: List<String>,
    @DrawableRes val imageRes: Int
)

data class HairCourse(
    val id: String,
    val title: String,
    val level: String,
    val lessonsCount: Int,
    val durationLabel: String,
    val priceLabel: String,
    val summary: String,
    val modules: List<String>,
    @DrawableRes val imageRes: Int
)

object CapiloraCatalog {
    val dailyMotivationalQuotes: List<String> = listOf(
        "Cada gesto de carinho na raiz floresce em força, brilho e confiança ao longo dos fios.",
        "A consistência suave vence a pressa: cuida do teu cabelo hoje com amor e paciência.",
        "A tua textura natural é uma coroa viva — nutre-a com ingredientes puros da natureza.",
        "Pequenos rituais semanais constroem resultados duradouros da raiz às pontas.",
        "Beleza real nasce do respeito pelo teu tempo, pela tua raiz e pela tua essência."
    )

    val recipes: List<NaturalRecipe> = listOf(
        NaturalRecipe(
            id = "receita_tonico_gengibre",
            title = "Tónico Raiz de Gengibre & Alecrim",
            category = "Crescimento",
            durationLabel = "15 min",
            frequencyLabel = "2x a 3x por semana",
            benefit = "Revitaliza o couro cabeludo e apoia uma rotina de crescimento saudável.",
            ingredients = listOf(
                "2 rodelas frescas de gengibre ralado",
                "2 ramos de alecrim natural fresco ou seco",
                "200 ml de água filtrada",
                "5 gotas de óleo vegetal de rícino"
            ),
            materials = listOf(
                "Panela pequena com tampa",
                "Coador fino ou pano de algodão limpo",
                "Frasco borrifador âmbar de 200 ml"
            ),
            steps = listOf(
                "Aquece a água até levantar fervura e desliga imediatamente o lume.",
                "Adiciona o gengibre e o alecrim, tapa e deixa em infusão por 20 minutos.",
                "Coa cuidadosamente até não restarem partículas sólidas.",
                "Transfere para o borrifador frio e mistura o óleo de rícino agitando suavemente."
            ),
            usageInstructions = "Aplica diretamente na raiz limpa dividida em riscas. Massaja com as pontas dos dedos em círculos suaves por 3 minutos. Não é obrigatório enxaguar se o couro cabeludo tolerar bem.",
            educationalBenefits = listOf(
                "O gengibre e o alecrim são amplamente usados na fitoterapia cosmética para proporcionar sensação tonificante na raiz.",
                "A massagem mecânica leve ajuda a relaxar o couro cabeludo e a distribuir a oleosidade natural."
            ),
            precautions = listOf(
                "Faz sempre um teste de sensibilidade atrás da orelha 24h antes da primeira aplicação.",
                "Conserva no frigorífico por no máximo 5 dias e evita contacto com os olhos.",
                "Não aplicar sobre o couro cabeludo irritado ou com feridas."
            ),
            premiumOnly = false,
            imageRes = R.drawable.img_hero_capilora_1797464239596
        ),
        NaturalRecipe(
            id = "receita_abacate_karite",
            title = "Máscara Nutritiva de Abacate & Karité",
            category = "Nutrição",
            durationLabel = "30 min",
            frequencyLabel = "1x por semana",
            benefit = "Repõe lípidos essenciais, devolve maciez intensa e sela pontas ressecadas.",
            ingredients = listOf(
                "1/2 abacate bem maduro",
                "1 colher de sopa de manteiga de karité pura",
                "1 colher de chá de óleo vegetal de jojoba ou argão",
                "2 colheres de sopa de máscara base neutra"
            ),
            materials = listOf(
                "Taça de cerâmica ou vidro",
                "Colher de madeira ou espátula",
                "Peneira fina (para creme sem grumos)",
                "Touca térmica ou de cetim"
            ),
            steps = listOf(
                "Passa a polpa do abacate pela peneira para obter um creme totalmente liso.",
                "Amorna ligeiramente a manteiga de karité em banho-maria suave até ficar cremosa.",
                "Envolve o abacate, o karité, o óleo vegetal e a máscara base até ficar homogéneo."
            ),
            usageInstructions = "Após lavar com champô suave, retira o excesso de água com toalha. Aplica mecha a mecha a 2 cm da raiz até às pontas, enluvando bem. Deixa atuar 25 minutos e enxagua com água morna.",
            educationalBenefits = listOf(
                "Rica em ácidos gordos naturais que ajudam a alinhar as cutículas e reduzir o toque áspero.",
                "Favorece a retenção de humidade em fios crespos, cacheados ou de porosidade alta."
            ),
            precautions = listOf(
                "Prepara apenas a quantidade para uso imediato; por conter fruto fresco, não deve ser guardada.",
                "Evita aplicar diretamente na raiz para não acumular resíduos."
            ),
            premiumOnly = false,
            imageRes = R.drawable.img_recipes_botanical_1797464240442
        ),
        NaturalRecipe(
            id = "receita_babosa_hibisco",
            title = "Gel Hidratante de Babosa & Hibisco",
            category = "Hidratação",
            durationLabel = "25 min",
            frequencyLabel = "1x a 2x por semana",
            benefit = "Retém água na fibra capilar, suaviza o frizz e devolve brilho espelhado.",
            ingredients = listOf(
                "3 colheres de sopa de gel puro de aloé vera (babosa)",
                "100 ml de infusão concentrada de flor de hibisco",
                "1 colher de chá de glicerina vegetal"
            ),
            materials = listOf(
                "Faca limpa para extrair o gel",
                "Liquidificador pequeno ou varinha mágica",
                "Taça e pincel aplicador"
            ),
            steps = listOf(
                "Deixa a folha de babosa cortada de molho em água limpa por 20 minutos para eliminar a aloína amarelada.",
                "Extrai apenas o gel transparente interior e tritura com o chá de hibisco já frio.",
                "Mistura a glicerina vegetal até formar um gel leve e sedoso."
            ),
            usageInstructions = "Aplica no comprimento e pontas húmidos após a lavagem. Deixa atuar 20 minutos sob touca, enxagua bem e sela com creme de pentear ou algumas gotas de óleo vegetal.",
            educationalBenefits = listOf(
                "A babosa é rica em água e mucilagens naturais que ajudam a hidratar sem pesar.",
                "O hibisco oferece suavidade e ajuda a realçar o brilho natural dos fios."
            ),
            precautions = listOf(
                "Remove sempre completamente a casca verde e a seiva amarela (aloína) antes de usar.",
                "Em cabelos muito claros ou descolorados, o hibisco pode dar leve tonalidade avermelhada."
            ),
            premiumOnly = true,
            imageRes = R.drawable.img_growth_protocol_1797464240533
        ),
        NaturalRecipe(
            id = "receita_detox_argila",
            title = "Detox Botânico de Argila Verde & Hortelã",
            category = "Detox",
            durationLabel = "20 min",
            frequencyLabel = "1x a cada 15 ou 30 dias",
            benefit = "Limpa resíduos acumulados e deixa o couro cabeludo leve e fresco.",
            ingredients = listOf(
                "2 colheres de sopa de argila verde cosmética",
                "4 colheres de sopa de infusão fresca de hortelã",
                "1 colher de chá de óleo de jojoba"
            ),
            materials = listOf(
                "Taça de cerâmica ou vidro (evitar metal)",
                "Colher de madeira ou plástico",
                "Pente de cabo fino para dividir secções"
            ),
            steps = listOf(
                "Coloca a argila na taça e adiciona a infusão fria aos poucos mexendo com colher de madeira.",
                "Junta o óleo de jojoba para evitar ressecamento excessivo durante a pausa.",
                "Obtém uma pasta cremosa fácil de espalhar."
            ),
            usageInstructions = "Aplica somente no couro cabeludo húmido antes do champô. Deixa atuar 8 a 10 minutos sem deixar secar totalmente e enxagua abundantemente antes de hidratar o comprimento.",
            educationalBenefits = listOf(
                "Auxilia na remoção suave de acumulação de manteigas, cremes e poluição urbana.",
                "Prepara a raiz para absorver melhor tónicos e massagens capilares."
            ),
            precautions = listOf(
                "Não deixes a argila endurecer ou secar totalmente na cabeça para evitar desconforto.",
                "Evita em couros cabeludos muito sensibilizados ou com descamação intensa."
            ),
            premiumOnly = true,
            imageRes = R.drawable.img_store_boutique_1797464241445
        )
    )

    val videos: List<HairVideoLesson> = listOf(
        HairVideoLesson(
            id = "video_massagem_inversao",
            title = "Massagem Folicular de 4 Minutos na Raiz",
            category = "Crescimento",
            durationLabel = "04:00",
            durationSeconds = 240,
            instructor = "Naíma Soares · Educadora Capilar",
            summary = "Técnica suave com as polpas dos dedos e elixir de gengibre para cuidar da raiz sem fricção.",
            chapters = listOf(
                "00:00 — Preparação com 4 gotas de óleo leve",
                "01:00 — Movimentos circulares nas têmporas",
                "02:15 — Relaxamento na nuca e topo",
                "03:20 — Frequência semanal recomendada"
            ),
            premiumOnly = false,
            imageRes = R.drawable.img_growth_protocol_1797464240533
        ),
        HairVideoLesson(
            id = "video_cuidado_trancas",
            title = "Rotina Completa para Tranças sem Tração",
            category = "Tranças",
            durationLabel = "03:30",
            durationSeconds = 210,
            instructor = "Soraia Mendes · Especialista em Tranças",
            summary = "Como higienizar, refrescar a raiz e proteger as pontas enquanto usas tranças compridas.",
            chapters = listOf(
                "00:00 — Diluição correta do champô suave",
                "01:05 — Aplicação do tónico entre as divisões",
                "02:10 — Proteção noturna com cetim largo",
                "03:00 — Quando fazer pausa entre tranças"
            ),
            premiumOnly = false,
            imageRes = R.drawable.img_hero_capilora_1797464239596
        ),
        HairVideoLesson(
            id = "video_metodo_loc",
            title = "Método L.O.C. & L.C.O. na Porosidade Alta",
            category = "Hidratação",
            durationLabel = "05:00",
            durationSeconds = 300,
            instructor = "Naíma Soares · Educadora Capilar",
            summary = "A ordem ideal entre líquido, óleo vegetal e creme para manter maciez prolongada.",
            chapters = listOf(
                "00:00 — Como identificar porosidade alta",
                "01:20 — Ordem L.O.C. passo a passo",
                "03:10 — Quantidade exata de karité nas pontas",
                "04:20 — Selagem sem pesar"
            ),
            premiumOnly = true,
            imageRes = R.drawable.img_recipes_botanical_1797464240442
        ),
        HairVideoLesson(
            id = "video_umectacao_noturna",
            title = "Umectação Botânica Sem Deixar Oleoso",
            category = "Nutrição",
            durationLabel = "03:45",
            durationSeconds = 225,
            instructor = "Aline Tavares · Fitoterapia Capilar",
            summary = "Aplica óleos vegetais puros no comprimento seco e remove facilmente com o método UCPE.",
            chapters = listOf(
                "00:00 — Escolha do óleo vegetal certo",
                "01:15 — Aplicação por secções sem excesso",
                "02:20 — Remoção suave com condicionador (UCPE)",
                "03:15 — Resultado de brilho natural"
            ),
            premiumOnly = false,
            imageRes = R.drawable.img_store_boutique_1797464241445
        )
    )

    val tips: List<DailyHairTip> = listOf(
        DailyHairTip(
            id = "dica_hidratacao_agua",
            title = "Hidratação Começa com Água Limpa e Enluvamento",
            category = TipCategory.HIDRATACAO,
            readMinutes = 2,
            summary = "Aplicar máscara em cabelo encharcado dilui o tratamento; remove o excesso de água antes.",
            actionChecklist = listOf(
                "Retira o excesso de água suavemente com toalha de microfibra.",
                "Divide em 4 secções e enluva no sentido da cutícula.",
                "Enxagua com água morna ou fresca para selar o brilho."
            ),
            premiumOnly = false
        ),
        DailyHairTip(
            id = "dica_nutricao_oleos",
            title = "Escolhe Óleos 100% Vegetais Prensados a Frio",
            category = TipCategory.NUTRICAO,
            readMinutes = 3,
            summary = "Óleos puros de jojoba, abacate, rícino e baobá nutrem sem criar camada plástica pesada.",
            actionChecklist = listOf(
                "Confirma no rótulo que o óleo é vegetal puro sem óleo mineral.",
                "Usa 3 a 5 gotas nas pontas húmidas após a hidratação.",
                "Guarda os frascos longe da luz solar direta."
            ),
            premiumOnly = false
        ),
        DailyHairTip(
            id = "dica_higiene_raiz",
            title = "Higiene Suave Mantém os Folículos Livres",
            category = TipCategory.HIGIENE,
            readMinutes = 2,
            summary = "Lava o couro cabeludo com as pontas dos dedos, nunca com as unhas, a cada 5 a 7 dias.",
            actionChecklist = listOf(
                "Dilui o champô num pouco de água para distribuir melhor na raiz.",
                "Deixa a espuma escorrer naturalmente para o comprimento.",
                "Evita acumular cremes pesados diretamente no couro cabeludo."
            ),
            premiumOnly = false
        ),
        DailyHairTip(
            id = "dica_crescimento_retencao",
            title = "Crescimento Saudável Depende de Retenção das Pontas",
            category = TipCategory.CRESCIMENTO,
            readMinutes = 3,
            summary = "O cabelo cresce todos os meses na raiz — proteger as pontas evita que o comprimento se perca por quebra.",
            actionChecklist = listOf(
                "Mantém as pontas nutridas com manteiga leve ou óleo vegetal.",
                "Evita elásticos com partes metálicas que partem os fios.",
                "Desembaraça sempre das pontas para a raiz com cabelo húmido."
            ),
            premiumOnly = true
        ),
        DailyHairTip(
            id = "dica_protecao_cetim",
            title = "Proteção Noturna em Cetim ou Seda",
            category = TipCategory.PROTECAO,
            readMinutes = 2,
            summary = "Reduz o atrito durante o sono, preserva a hidratação natural e reduz o frizz matinal.",
            actionChecklist = listOf(
                "Usa touca de cetim confortável sem apertar a linha frontal.",
                "Alterna com fronha de cetim se preferires dormir com cabelo solto.",
                "Faz 2 a 4 twists largos antes de deitar."
            ),
            premiumOnly = false
        ),
        DailyHairTip(
            id = "dica_trancas_leveza",
            title = "Respeita a Linha Frontal ao Fazer Tranças",
            category = TipCategory.TRANCAS,
            readMinutes = 3,
            summary = "Tranças demasiado apertadas geram tensão excessiva nas têmporas; conforto é regra de ouro.",
            actionChecklist = listOf(
                "Pede tranças mais soltas na linha frontal (baby hair).",
                "Limpa a raiz com tónico leve ou champô diluído semanalmente.",
                "Faz pausa de hidratação profunda entre um estilo protetor e outro."
            ),
            premiumOnly = true
        ),
        DailyHairTip(
            id = "dica_cuidados_diarios",
            title = "Ritual Diário de 3 Minutos pela Manhã",
            category = TipCategory.CUIDADOS_DIARIOS,
            readMinutes = 2,
            summary = "Reaviva a hidratação com bruma leve de água filtrada + aloé vera sem precisar de lavar todos os dias.",
            actionChecklist = listOf(
                "Borrifa água filtrada nas zonas mais secas.",
                "Sela suavemente com 2 gotas de óleo vegetal nas pontas.",
                "Manipula o mínimo possível ao longo do dia."
            ),
            premiumOnly = false
        )
    )

    val products: List<StoreProduct> = listOf(
        StoreProduct(
            id = "prod_elixir_gengibre",
            name = "Elixir Raiz Dourada — Gengibre & Rícino",
            category = "Óleos & Séruns",
            priceLabel = "18,50 €",
            volumeLabel = "60 ml",
            summary = "Sérum botânico concentrado de absorção rápida para estimular o cuidado da raiz e nutrir o couro cabeludo.",
            keyBotanicals = listOf("Gengibre Biológico", "Alecrim Puro", "Óleo de Rícino Negro", "Vitamina E"),
            imageRes = R.drawable.img_hero_capilora_1797464239596
        ),
        StoreProduct(
            id = "prod_manteiga_karite",
            name = "Manteiga Chantilly Karité & Baobá",
            category = "Nutrição",
            priceLabel = "22,00 €",
            volumeLabel = "250 g",
            summary = "Textura aerada que derrete nas mãos para selar hidratação profunda sem pesar os fios.",
            keyBotanicals = listOf("Karité Não Refinado", "Óleo de Baobá", "Jojoba Dourada"),
            imageRes = R.drawable.img_recipes_botanical_1797464240442
        ),
        StoreProduct(
            id = "prod_touca_cetim_rose",
            name = "Touca Dupla de Cetim Rosé Nude",
            category = "Acessórios",
            priceLabel = "14,00 €",
            volumeLabel = "Ajustável",
            summary = "Cetim premium dupla face com elástico suave anti-marcação para tranças e cabelos volumosos.",
            keyBotanicals = listOf("Cetim Anti-Frizz", "Elástico Confortável", "Tamanho XL"),
            imageRes = R.drawable.img_store_boutique_1797464241445
        ),
        StoreProduct(
            id = "prod_kit_raiz_forte",
            name = "Ritual Completo Raiz Forte Capilora",
            category = "Kits",
            priceLabel = "44,90 €",
            volumeLabel = "3 peças",
            summary = "Inclui Elixir de Gengibre, Pente de Madeira Artesanal e Touca de Cetim Rosé.",
            keyBotanicals = listOf("Elixir 60ml", "Pente Madeira", "Touca Cetim"),
            imageRes = R.drawable.img_growth_protocol_1797464240533
        )
    )

    val courses: List<HairCourse> = listOf(
        HairCourse(
            id = "curso_raiz_saudavel",
            title = "Método Raiz Viva: 90 Dias de Crescimento",
            level = "Iniciante ao Avançado",
            lessonsCount = 18,
            durationLabel = "4h 30m",
            priceLabel = "29,90 €",
            summary = "Domina o cronograma natural, lê rótulos cosméticos e constrói uma rotina realista de crescimento.",
            modules = listOf(
                "Módulo 1 · Anatomia do Couro Cabeludo e Porosidade",
                "Módulo 2 · Receitas Botânicas Seguras e Conservação",
                "Módulo 3 · Cronograma de 12 Semanas com Retenção de Comprimento",
                "Módulo 4 · Proteção em Tranças e Transição Capilar"
            ),
            imageRes = R.drawable.img_hero_capilora_1797464239596
        ),
        HairCourse(
            id = "curso_fitoterapia_capilar",
            title = "Fitoterapia & Óleos Africanos na Prática",
            level = "Intermédio",
            lessonsCount = 12,
            durationLabel = "3h 15m",
            priceLabel = "24,90 €",
            summary = "Aprende a combinar gengibre, hibisco, baobá, moringa e karité segundo a necessidade de cada fio.",
            modules = listOf(
                "Módulo 1 · Óleos Penetrantes vs. Óleos Selantes",
                "Módulo 2 · Infusões Tónicas para Raiz Frágil",
                "Módulo 3 · Formulações Caseiras Sem Sobrecarga"
            ),
            imageRes = R.drawable.img_recipes_botanical_1797464240442
        )
    )
}

@Keep
@IgnoreExtraProperties
data class CapiloraNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "GERAL",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
