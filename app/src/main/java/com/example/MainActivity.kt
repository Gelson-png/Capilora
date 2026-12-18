package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppPreferences
import com.example.core.PreferencesStore
import com.example.core.configureAppCheck
import com.example.data.ai.CapiloraAiService
import com.example.data.repository.CapiloraRepository
import com.example.navigation.CapiloraAppShell
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.CapiloraTheme
import com.example.viewmodel.CapiloraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge layout
        enableEdgeToEdge()

        setContent {
            CapiloraRoot()
        }
    }
}

@Composable
private fun CapiloraRoot() {
    val context = LocalContext.current.applicationContext
    val preferencesStore = remember(context) { PreferencesStore(context) }
    val preferences by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = AppPreferences()
    )

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    CapiloraTheme(darkTheme = preferences.darkModeEnabled) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        } else {
            val uid = user.uid
            key(uid) {
                val capiloraViewModel: CapiloraViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            CapiloraViewModel(
                                repository = CapiloraRepository(context),
                                preferencesStore = preferencesStore,
                                aiService = CapiloraAiService(),
                                initialDisplayName = user.displayName
                            )
                        }
                    }
                )
                CapiloraAppShell(
                    userEmail = user.email,
                    viewModel = capiloraViewModel,
                    onSignedOut = {
                        currentUser = null
                    }
                )
            }
        }
    }
}
