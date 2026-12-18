package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AdminContentType(val label: String) {
    RECEITA("Receita"),
    VIDEO("Vídeo"),
    DICA("Dica"),
    EBOOK("E-book"),
    CURSO("Curso"),
    DESAFIO("Desafio");

    companion object {
        fun fromRaw(raw: String): AdminContentType =
            entries.firstOrNull { it.name == raw } ?: RECEITA
    }
}

@Keep
@IgnoreExtraProperties
data class AdminContentItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val contentType: String = AdminContentType.RECEITA.name,
    val category: String = "Hidratação",
    val summary: String = "",
    val details: String = "",
    val mediaUrl: String = "",
    val coverUrl: String = "",
    val premiumOnly: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val planTier: String = "FREE",
    val role: String = "USER", // USER, ADMIN, OWNER
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val target: String = "",
    @ServerTimestamp val timestamp: Timestamp? = null
)
