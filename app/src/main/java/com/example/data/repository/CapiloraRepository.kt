package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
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
import com.example.data.model.AdminAuditLog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.storage
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CapiloraRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Utilizador deve iniciar sessão com Google antes de aceder ao Firestore.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    // --- USER PROFILE & QUESTIONNAIRE ---

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureInitialProfile(displayName: String?): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sessão não iniciada"))
        val path = "users/$uid"
        return try {
            val existing = userDocRef(uid).get().await()
            if (!existing.exists()) {
                val cleanName = displayName?.trim()?.take(80).takeUnless { it.isNullOrBlank() }
                    ?: "Membro Capilora"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "hairType" to HairType.CRESPO.name,
                    "hairLength" to HairLength.MEDIO.name,
                    "hairGoal" to HairGoal.CRESCIMENTO.name,
                    "porosity" to HairPorosity.MEDIA.name,
                    "characteristics" to emptyList<String>(),
                    "difficulties" to emptyList<String>(),
                    "habits" to emptyList<String>(),
                    "preferences" to emptyList<String>(),
                    "onboardingCompleted" to false,
                    "planTier" to "FREE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef(uid).set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        hairType: HairType,
        hairLength: HairLength,
        hairGoal: HairGoal,
        porosity: HairPorosity,
        characteristics: List<String>,
        difficulties: List<String>,
        habits: List<String>,
        preferences: List<String>,
        onboardingCompleted: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotBlank()) { "O nome não pode ficar vazio." }
            path = "users/$uid"
            userDocRef(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "hairType" to hairType.name,
                    "hairLength" to hairLength.name,
                    "hairGoal" to hairGoal.name,
                    "porosity" to porosity.name,
                    "characteristics" to characteristics.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(8),
                    "difficulties" to difficulties.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(8),
                    "habits" to habits.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(8),
                    "preferences" to preferences.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(8),
                    "onboardingCompleted" to onboardingCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MEU PROTOCOLO ---

    fun observeProtocolSteps(): Flow<List<ProtocolStep>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/protocolSteps"
        emitAll(
            userDocRef(uid).collection("protocolSteps")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ProtocolStep::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addProtocolStep(
        dayLabel: String,
        stage: ProtocolStage,
        title: String,
        description: String,
        durationMinutes: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/protocolSteps"
        return try {
            val uid = requireUserId()
            val cleanDay = dayLabel.trim().take(40)
            val cleanTitle = title.trim().take(100)
            val cleanDesc = description.trim().take(500)
            val safeDuration = durationMinutes.coerceIn(1, 180)
            require(cleanDay.isNotBlank()) { "Indica o dia da rotina." }
            require(cleanTitle.isNotBlank()) { "Indica o título da etapa." }

            val docRef = userDocRef(uid).collection("protocolSteps").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dayLabel" to cleanDay,
                "stage" to stage.name,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "durationMinutes" to safeDuration,
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleProtocolStep(stepId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/protocolSteps/$stepId"
        return try {
            val uid = requireUserId()
            require(stepId.isNotBlank()) { "Identificador de etapa inválido." }
            val docRef = userDocRef(uid).collection("protocolSteps").document(stepId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProtocolStep(stepId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/protocolSteps/$stepId"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("protocolSteps").document(stepId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProtocolStep(
        stepId: String,
        dayLabel: String,
        stage: ProtocolStage,
        title: String,
        description: String,
        durationMinutes: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/protocolSteps/$stepId"
        return try {
            val uid = requireUserId()
            val cleanDay = dayLabel.trim().take(40)
            val cleanTitle = title.trim().take(100)
            val cleanDesc = description.trim().take(500)
            val safeDuration = durationMinutes.coerceIn(1, 180)
            require(cleanDay.isNotBlank()) { "Indica o dia da rotina." }
            require(cleanTitle.isNotBlank()) { "Indica o título da etapa." }

            val docRef = userDocRef(uid).collection("protocolSteps").document(stepId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "dayLabel" to cleanDay,
                    "stage" to stage.name,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "durationMinutes" to safeDuration,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PROGRESSO CAPILAR ---

    fun observeGrowthLogs(): Flow<List<GrowthLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/growthLogs"
        emitAll(
            userDocRef(uid).collection("growthLogs")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        GrowthLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addGrowthLog(
        lengthCm: Double,
        scalpHealth: ScalpHealth,
        notes: String,
        photoUrl: String = ""
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/growthLogs"
        return try {
            val uid = requireUserId()
            require(lengthCm in 1.0..200.0) { "O comprimento deve estar entre 1 cm e 200 cm." }
            val cleanNotes = notes.trim().take(400)
            val cleanPhoto = photoUrl.trim().take(500)
            val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale("pt", "PT")).format(Date()).take(30)

            val docRef = userDocRef(uid).collection("growthLogs").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "lengthCm" to lengthCm,
                "scalpHealth" to scalpHealth.name,
                "notes" to cleanNotes,
                "photoUrl" to cleanPhoto,
                "recordedDateLabel" to dateLabel,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGrowthLog(logId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/growthLogs/$logId"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("growthLogs").document(logId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FAVORITOS ---

    fun observeFavorites(): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/favorites"
        emitAll(
            userDocRef(uid).collection("favorites")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        FavoriteItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(
        itemId: String,
        itemType: FavoriteItemType,
        title: String,
        subtitle: String,
        category: String,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        val safeDocId = "fav_${itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}".take(120)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$safeDocId"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("favorites").document(safeDocId)
            path = docRef.path
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "itemId" to itemId.take(80),
                    "itemType" to itemType.name,
                    "title" to title.trim().take(120).ifBlank { "Favorito" },
                    "subtitle" to subtitle.trim().take(240),
                    "category" to category.trim().take(50).ifBlank { "Geral" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE,
                path
            )
            Result.failure(e)
        }
    }

    // --- VIDEO LIKES ---

    fun observeVideoLikes(): Flow<List<VideoLike>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/videoLikes"
        emitAll(
            userDocRef(uid).collection("videoLikes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        VideoLike::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun toggleVideoLike(videoId: String, currentlyLiked: Boolean): Result<Unit> {
        val safeDocId = videoId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/videoLikes/$safeDocId"
        return try {
            val uid = requireUserId()
            require(safeDocId.isNotBlank()) { "ID de vídeo inválido." }
            val docRef = userDocRef(uid).collection("videoLikes").document(safeDocId)
            path = docRef.path
            if (currentlyLiked) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "videoId" to safeDocId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyLiked) OperationType.DELETE else OperationType.CREATE,
                path
            )
            Result.failure(e)
        }
    }

    // --- CUSTOM TIPS MANAGEMENT ---

    fun observeCustomTips(): Flow<List<CustomHairTip>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/customTips"
        emitAll(
            userDocRef(uid).collection("customTips")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CustomHairTip::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addCustomTip(
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customTips"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSummary = summary.trim().take(400)
            require(cleanTitle.isNotBlank()) { "Indica o título da dica." }
            require(cleanSummary.isNotBlank()) { "Indica o resumo da dica." }
            val cleanSteps = actionSteps.map { it.trim().take(180) }.filter { it.isNotBlank() }.take(8)

            val docRef = userDocRef(uid).collection("customTips").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "category" to category.name,
                    "summary" to cleanSummary,
                    "readMinutes" to readMinutes.coerceIn(1, 30),
                    "premiumOnly" to premiumOnly,
                    "actionSteps" to cleanSteps,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCustomTip(
        tipId: String,
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customTips/$tipId"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSummary = summary.trim().take(400)
            require(tipId.isNotBlank()) { "ID da dica inválido." }
            require(cleanTitle.isNotBlank()) { "Indica o título da dica." }
            require(cleanSummary.isNotBlank()) { "Indica o resumo da dica." }
            val cleanSteps = actionSteps.map { it.trim().take(180) }.filter { it.isNotBlank() }.take(8)

            val docRef = userDocRef(uid).collection("customTips").document(tipId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "category" to category.name,
                    "summary" to cleanSummary,
                    "readMinutes" to readMinutes.coerceIn(1, 30),
                    "premiumOnly" to premiumOnly,
                    "actionSteps" to cleanSteps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomTip(tipId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customTips/$tipId"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid).collection("customTips").document(tipId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- PEDIDOS DE PAGAMENTO MANUAL ---

    fun observePaymentRequests(): Flow<List<ManualPaymentRequest>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/paymentRequests"
        emitAll(
            userDocRef(uid).collection("paymentRequests")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ManualPaymentRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun submitManualPaymentRequest(
        itemTitle: String,
        itemCategory: String,
        amountLabel: String,
        paymentMethod: ManualPaymentMethod,
        referenceCode: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/paymentRequests"
        return try {
            val uid = requireUserId()
            val cleanRef = referenceCode.trim().take(80)
            require(cleanRef.isNotBlank()) { "Insere a referência do comprovativo." }
            val safeCategory = if (itemCategory in setOf("PREMIUM", "LOJA", "CURSO")) itemCategory else "PREMIUM"

            val docRef = userDocRef(uid).collection("paymentRequests").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "itemTitle" to itemTitle.trim().take(120).ifBlank { "Pedido Capilora" },
                "itemCategory" to safeCategory,
                "amountLabel" to amountLabel.trim().take(40).ifBlank { "0,00 €" },
                "paymentMethod" to paymentMethod.name,
                "referenceCode" to cleanRef,
                "status" to "PENDENTE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadFileToStorage(uri: android.net.Uri, folder: String): Result<String> {
        return try {
            val uid = requireUserId()
            val filename = "${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().substring(0, 8)}"
            val ref = Firebase.storage.reference.child("users/$uid/$folder/$filename")
            ref.putFile(uri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- ADMIN & CMS REPOSITORY ---

    fun observeAdminContent(): Flow<List<AdminContentItem>> = flow {
        emitAll(
            db.collection("adminContent")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminContentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    suspend fun saveAdminContent(
        contentId: String?,
        title: String,
        contentType: AdminContentType,
        category: String,
        summary: String,
        details: String,
        mediaUrl: String,
        coverUrl: String,
        premiumOnly: Boolean,
        published: Boolean
    ): Result<Unit> {
        return try {
            val docRef = if (contentId.isNullOrBlank()) {
                db.collection("adminContent").document()
            } else {
                db.collection("adminContent").document(contentId)
            }
            val payload = mapOf(
                "title" to title.trim().take(120),
                "contentType" to contentType.name,
                "category" to category.trim().take(50),
                "summary" to summary.trim().take(400),
                "details" to details.trim().take(2000),
                "mediaUrl" to mediaUrl.trim(),
                "coverUrl" to coverUrl.trim(),
                "premiumOnly" to premiumOnly,
                "published" to published,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload, com.google.firebase.firestore.SetOptions.merge()).await()
            logAdminAction("SAVE_CONTENT", title)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAdminContent(contentId: String): Result<Unit> {
        return try {
            db.collection("adminContent").document(contentId).delete().await()
            logAdminAction("DELETE_CONTENT", contentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeAllUsers(): Flow<List<AdminUserRecord>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.documents.map { doc ->
                        AdminUserRecord(
                            id = doc.id,
                            userId = doc.getString("userId").orEmpty(),
                            email = doc.getString("email").orEmpty(),
                            displayName = doc.getString("displayName").orEmpty(),
                            planTier = doc.getString("planTier").orEmpty().ifBlank { "FREE" },
                            role = doc.getString("role").orEmpty().ifBlank { "USER" },
                            suspended = doc.getBoolean("suspended") ?: false
                        )
                    }
                }
        )
    }

    suspend fun suspendUser(userId: String, suspended: Boolean): Result<Unit> {
        return try {
            db.collection("users").document(userId).update(
                mapOf("suspended" to suspended, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAdminAction("SUSPEND_USER", "User $userId suspended=$suspended")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approvePaymentRequest(requestId: String, userId: String, status: String): Result<Unit> {
        return try {
            db.collection("users").document(userId).collection("paymentRequests").document(requestId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (status == "APROVADO") {
                db.collection("users").document(userId).update(
                    mapOf("planTier" to "PREMIUM", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            logAdminAction("PAYMENT_$status", "Request $requestId for user $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logAdminAction(action: String, target: String) {
        try {
            val email = auth.currentUser?.email ?: "admin@capilora.app"
            val payload = mapOf(
                "adminEmail" to email,
                "action" to action,
                "target" to target,
                "timestamp" to FieldValue.serverTimestamp()
            )
            db.collection("adminAuditLogs").add(payload).await()
        } catch (_: Exception) {}
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    fun observeNotificationsList(): Flow<List<com.example.data.model.CapiloraNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            userDocRef(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(com.example.data.model.CapiloraNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            userDocRef(uid).collection("notifications").document(notificationId).update(
                mapOf("read" to true)
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
