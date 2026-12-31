package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameScreenRoute
import com.example.data.cloud.CloudSaveRepository
import com.example.data.cloud.attemptAutoSignIn
import com.example.data.cloud.authStateFlow
import com.example.data.cloud.isFirebaseConfigured
import com.example.data.cloud.signOut
import com.example.data.db.GameDatabase
import com.example.data.db.GameRepository
import com.example.ui.AuthTitleScreen
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.LoadingScreen
import com.example.ui.TitleScreen
import com.example.ui.theme.DeadFrequencyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive landscape fullscreen for the 3D road trip game
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            DeadFrequencyTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    if (!isFirebaseConfigured(context)) {
        AuthTitleScreen(onAuthSuccess = {})
        return
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        AuthTitleScreen(onAuthSuccess = {})
    } else {
        key(signedInUser.uid) {
            AuthenticatedGameHost(
                currentUserId = signedInUser.uid,
                userLabel = signedInUser.email ?: signedInUser.displayName,
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    currentUserId: String,
    userLabel: String?,
    onSignOut: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                GameViewModel(
                    repository = GameRepository(GameDatabase.getInstance(app).saveDao()),
                    cloudRepository = CloudSaveRepository(FirebaseFirestore.getInstance(dbId)),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val hud by gameViewModel.hudState.collectAsStateWithLifecycle()
    val cloudSaveState by gameViewModel.cloudSaveState.collectAsStateWithLifecycle()

    when (hud.route) {
        GameScreenRoute.TITLE -> TitleScreen(
            hasSavedJourney = hud.hasSavedJourney,
            cloudSaveState = cloudSaveState,
            userLabel = userLabel,
            onContinueJourney = { gameViewModel.continueJourney() },
            onNewJourney = { gameViewModel.startNewJourney() },
            onSignOut = onSignOut
        )
        GameScreenRoute.LOADING -> LoadingScreen(
            progress = hud.loadingProgress,
            tip = hud.loadingTip
        )
        GameScreenRoute.PLAYING -> GameScreen(
            hud = hud,
            viewModel = gameViewModel,
            onSignOut = onSignOut
        )
    }
}
