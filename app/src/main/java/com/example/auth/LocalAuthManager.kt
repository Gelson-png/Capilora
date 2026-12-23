package com.example.auth

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch
import java.util.UUID

private const val LOCAL_AUTH_TAG = "LocalAuth"

suspend fun checkUsernameAvailable(db: FirebaseFirestore, username: String): Boolean {
    val clean = username.trim().lowercase()
    if (clean.length < 3) return false
    val doc = db.collection("usernames").document(clean).get().await()
    return !doc.exists()
}

fun registerLocalAccount(
    db: FirebaseFirestore,
    username: String,
    password: String,
    displayName: String,
    photoUri: Uri?,
    context: Context,
    onSuccess: (String) -> Unit, // returns recovery code
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanUser = username.trim().lowercase()
    val cleanName = displayName.trim().take(80)
    val cleanPass = password

    if (cleanUser.length < 3) {
        onError("O nome de utilizador deve ter pelo menos 3 caracteres.")
        return
    }
    if (cleanPass.length < 6) {
        onError("A palavra-passe deve ter pelo menos 6 caracteres.")
        return
    }
    if (cleanName.isBlank()) {
        onError("Indica o teu nome de apresentação.")
        return
    }

    scope.launch {
        try {
            val available = checkUsernameAvailable(db, cleanUser)
            if (!available) {
                onError("Este nome de utilizador já está em uso. Escolhe outro.")
                return@launch
            }

            val internalEmail = "$cleanUser@capilora.app"
            val authResult = Firebase.auth.createUserWithEmailAndPassword(internalEmail, cleanPass).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("Falha ao criar identidade.")

            var photoUrl = ""
            if (photoUri != null) {
                try {
                    val ref = Firebase.storage.reference.child("users/$uid/profile_photo.jpg")
                    ref.putFile(photoUri).await()
                    photoUrl = ref.downloadUrl.await().toString()
                } catch (e: Exception) {
                    Log.w(LOCAL_AUTH_TAG, "Failed to upload profile photo", e)
                }
            }

            val recoveryCode = "CAP-${UUID.randomUUID().toString().substring(0, 8).uppercase()}"

            // Save username mapping
            db.collection("usernames").document(cleanUser).set(
                mapOf("uid" to uid, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp())
            ).await()

            // Save user profile
            val profilePayload = mapOf(
                "userId" to uid,
                "username" to cleanUser,
                "displayName" to cleanName,
                "recoveryCode" to recoveryCode,
                "photoUrl" to photoUrl,
                "hairType" to "CRESPO",
                "hairLength" to "MEDIO",
                "hairGoal" to "CRESCIMENTO",
                "porosity" to "MEDIA",
                "characteristics" to emptyList<String>(),
                "difficulties" to emptyList<String>(),
                "habits" to emptyList<String>(),
                "preferences" to emptyList<String>(),
                "onboardingCompleted" to false,
                "planTier" to "FREE",
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(profilePayload).await()

            onSuccess(recoveryCode)
        } catch (e: Exception) {
            Log.e(LOCAL_AUTH_TAG, "Local account registration failed", e)
            onError(e.localizedMessage ?: "Não foi possível criar a conta local.")
        }
    }
}

fun signInLocalAccount(
    db: FirebaseFirestore,
    username: String,
    password: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanUser = username.trim().lowercase()
    if (cleanUser.isBlank() || password.isBlank()) {
        onError("Introduz o nome de utilizador e a palavra-passe.")
        return
    }

    scope.launch {
        try {
            val userDoc = db.collection("usernames").document(cleanUser).get().await()
            if (!userDoc.exists()) {
                onError("Nome de utilizador não encontrado.")
                return@launch
            }
            val internalEmail = "$cleanUser@capilora.app"
            Firebase.auth.signInWithEmailAndPassword(internalEmail, password).await()
            onSuccess()
        } catch (e: Exception) {
            Log.e(LOCAL_AUTH_TAG, "Local account login failed", e)
            onError("Palavra-passe incorreta ou nome de utilizador inválido.")
        }
    }
}

fun recoverLocalAccount(
    db: FirebaseFirestore,
    username: String,
    recoveryCode: String,
    onSuccess: (String) -> Unit, // returns email sent message or temporary reset
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanUser = username.trim().lowercase()
    val cleanCode = recoveryCode.trim().uppercase()

    if (cleanUser.isBlank() || cleanCode.isBlank()) {
        onError("Preenche o nome de utilizador e o código de recuperação.")
        return
    }

    scope.launch {
        try {
            val userDoc = db.collection("usernames").document(cleanUser).get().await()
            if (!userDoc.exists()) {
                onError("Nome de utilizador não encontrado.")
                return@launch
            }
            val uid = userDoc.getString("uid").orEmpty()
            val profileDoc = db.collection("users").document(uid).get().await()
            val storedCode = profileDoc.getString("recoveryCode").orEmpty()

            if (storedCode != cleanCode) {
                onError("Código de recuperação incorreto.")
                return@launch
            }

            val internalEmail = "$cleanUser@capilora.app"
            Firebase.auth.sendPasswordResetEmail(internalEmail).await()
            onSuccess("Código validado! Instruções de redefinição enviadas para a conta associada.")
        } catch (e: Exception) {
            Log.e(LOCAL_AUTH_TAG, "Account recovery failed", e)
            onError(e.localizedMessage ?: "Falha ao recuperar conta.")
        }
    }
}
