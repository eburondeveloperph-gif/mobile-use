package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.auth.signOut
import com.example.core.common.ThemeMode
import com.example.core.database.NovaRepository
import com.example.core.security.configureAppCheck
import com.example.core.settings.SettingsStore
import com.example.features.auth.AuthScreen
import com.example.features.chat.NovaViewModel
import com.example.features.shell.NovaAppShell
import com.example.ui.theme.NovaLiveTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge display
        enableEdgeToEdge()

        setContent {
            NovaLiveRoot()
        }
    }
}

@Composable
private fun NovaLiveRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        NovaLiveTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedNovaApp(uid = uid)
        }
    }
}

@Composable
private fun AuthenticatedNovaApp(uid: String) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val novaViewModel: NovaViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                NovaViewModel(
                    appContext = context,
                    repository = NovaRepository(context),
                    settingsStore = SettingsStore(context)
                )
            }
        }
    )

    val profile by novaViewModel.userProfile.collectAsStateWithLifecycle()
    val themeMode = ThemeMode.fromRaw(profile?.themeMode)
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    NovaLiveTheme(darkTheme = darkTheme) {
        NovaAppShell(
            viewModel = novaViewModel,
            onSignOut = {
                novaViewModel.cleanupOnSignOut()
                signOut(credentialManager = credentialManager, scope = scope)
            }
        )
    }
}
