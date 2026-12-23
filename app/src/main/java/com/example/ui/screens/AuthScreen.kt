package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.auth.registerLocalAccount
import com.example.auth.registerWithEmailPassword
import com.example.auth.recoverLocalAccount
import com.example.auth.sendPasswordResetEmail
import com.example.auth.signInLocalAccount
import com.example.auth.signInWithEmailPassword
import com.example.ui.components.CapiloraErrorBanner
import com.example.ui.components.CapiloraMascotImage
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val db = remember { Firebase.firestore }

    var authType by remember { mutableStateOf(AuthType.LOCAL) } // LOCAL, EMAIL, GOOGLE
    var localMode by remember { mutableStateOf(LocalMode.LOGIN) } // LOGIN, REGISTER, RECOVER

    // Local form fields
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var recoveryCodeInput by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    // Email form fields
    var email by remember { mutableStateOf("") }
    var emailPassword by remember { mutableStateOf("") }
    var emailDisplayName by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var generatedRecoveryCodeModal by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                    )
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CapiloraMascotImage(size = 130.dp)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "CAPILORA",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Seja bem-vinda!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "A tua beleza começa na raiz. O teu cabelo merece cuidado e atenção.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (errorMessage != null) {
                CapiloraErrorBanner(message = errorMessage!!)
            }

            if (successMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = successMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Main Auth Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { authType = AuthType.LOCAL; errorMessage = null; successMessage = null },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (authType == AuthType.LOCAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Conta Local", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = { authType = AuthType.EMAIL; errorMessage = null; successMessage = null },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (authType == AuthType.EMAIL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("E-mail", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = {
                        authType = AuthType.GOOGLE
                        errorMessage = null
                        successMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { isLoading = false }
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (authType == AuthType.GOOGLE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Google", style = MaterialTheme.typography.labelMedium)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (authType) {
                        AuthType.LOCAL -> {
                            // Local Account Sub-modes: LOGIN, REGISTER, RECOVER
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(onClick = { localMode = LocalMode.LOGIN; errorMessage = null }) {
                                    Text(
                                        "Entrar",
                                        fontWeight = if (localMode == LocalMode.LOGIN) FontWeight.Bold else FontWeight.Normal,
                                        color = if (localMode == LocalMode.LOGIN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { localMode = LocalMode.REGISTER; errorMessage = null }) {
                                    Text(
                                        "Criar Conta",
                                        fontWeight = if (localMode == LocalMode.REGISTER) FontWeight.Bold else FontWeight.Normal,
                                        color = if (localMode == LocalMode.REGISTER) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { localMode = LocalMode.RECOVER; errorMessage = null }) {
                                    Text(
                                        "Recuperar",
                                        fontWeight = if (localMode == LocalMode.RECOVER) FontWeight.Bold else FontWeight.Normal,
                                        color = if (localMode == LocalMode.RECOVER) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (localMode == LocalMode.REGISTER) {
                                // Profile photo picker
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(86.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .clickable {
                                                photoPicker.launch(
                                                    androidx.activity.result.PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                                    )
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selectedPhotoUri != null) {
                                            AsyncImage(
                                                model = selectedPhotoUri,
                                                contentDescription = "Fotografia de perfil",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.AddAPhoto,
                                                contentDescription = "Adicionar foto",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = { displayName = it },
                                    label = { Text("Para começarmos, como podemos te chamar?") },
                                    placeholder = { Text("Digite seu nome aqui...") },
                                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }

                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it.trim().lowercase() },
                                label = { Text("Nome de utilizador (ex: naima_soares)") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            if (localMode == LocalMode.RECOVER) {
                                OutlinedTextField(
                                    value = recoveryCodeInput,
                                    onValueChange = { recoveryCodeInput = it.uppercase() },
                                    label = { Text("Código de Recuperação (ex: CAP-1234ABCD)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            } else {
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Palavra-passe (mín. 6 caracteres)") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                if (localMode == LocalMode.REGISTER) {
                                    OutlinedTextField(
                                        value = confirmPassword,
                                        onValueChange = { confirmPassword = it },
                                        label = { Text("Confirmar palavra-passe") },
                                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                        singleLine = true,
                                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    errorMessage = null
                                    successMessage = null
                                    isLoading = true
                                    when (localMode) {
                                        LocalMode.LOGIN -> {
                                            signInLocalAccount(
                                                db = db,
                                                username = username,
                                                password = password,
                                                onSuccess = {
                                                    isLoading = false
                                                    onAuthSuccess()
                                                },
                                                onError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope
                                            )
                                        }
                                        LocalMode.REGISTER -> {
                                            if (password != confirmPassword) {
                                                isLoading = false
                                                errorMessage = "As palavras-passe não coincidem."
                                                return@Button
                                            }
                                            registerLocalAccount(
                                                db = db,
                                                username = username,
                                                password = password,
                                                displayName = displayName,
                                                photoUri = selectedPhotoUri,
                                                context = context,
                                                onSuccess = { code ->
                                                    isLoading = false
                                                    generatedRecoveryCodeModal = code
                                                    successMessage = "Conta criada com sucesso!"
                                                },
                                                onError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope
                                            )
                                        }
                                        LocalMode.RECOVER -> {
                                            recoverLocalAccount(
                                                db = db,
                                                username = username,
                                                recoveryCode = recoveryCodeInput,
                                                onSuccess = { msg ->
                                                    isLoading = false
                                                    successMessage = msg
                                                },
                                                onError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope
                                            )
                                        }
                                    }
                                },
                                enabled = !isLoading && !isCheckingSession,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("A processar...")
                                } else {
                                    Text(
                                        text = when (localMode) {
                                            LocalMode.LOGIN -> "Entrar na Conta Local"
                                            LocalMode.REGISTER -> "Criar Conta Local"
                                            LocalMode.RECOVER -> "Recuperar Conta"
                                        }
                                    )
                                }
                            }
                        }

                        AuthType.EMAIL -> {
                            OutlinedTextField(
                                value = emailDisplayName,
                                onValueChange = { emailDisplayName = it },
                                label = { Text("Nome de Apresentação") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("E-mail") },
                                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = emailPassword,
                                onValueChange = { emailPassword = it },
                                label = { Text("Palavra-passe (mín. 6 caracteres)") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    registerWithEmailPassword(
                                        email = email,
                                        password = emailPassword,
                                        displayName = emailDisplayName,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        scope = scope
                                    )
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Criar / Entrar com E-mail")
                            }
                        }

                        AuthType.GOOGLE -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }

    if (generatedRecoveryCodeModal != null) {
        AlertDialog(
            onDismissRequest = {
                generatedRecoveryCodeModal = null
                onAuthSuccess()
            },
            title = { Text("Guarda o teu Código de Recuperação") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Como a tua conta local não exige e-mail, este código é a única forma de recuperar o acesso se perderes a palavra-passe.")
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = generatedRecoveryCodeModal!!,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Text("Guarda este código num local seguro.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(onClick = {
                    generatedRecoveryCodeModal = null
                    onAuthSuccess()
                }) {
                    Text("Já guardei o código, continuar")
                }
            }
        )
    }
}

private enum class AuthType {
    LOCAL, EMAIL, GOOGLE
}

private enum class LocalMode {
    LOGIN, REGISTER, RECOVER
}
