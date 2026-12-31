package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.example.data.GameSettingsStore
import com.example.data.stringsFor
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
import com.example.ui.PlaneCrashIntroScreen
import com.example.ui.TitleScreen
import com.example.ui.theme.DeadFrequencyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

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
    val firebaseReady = remember(context) { isFirebaseConfigured(context) }
    val settingsStore = remember(context) { GameSettingsStore(context) }
    val settings by settingsStore.settings.collectAsStateWithLifecycle()
    val strings = stringsFor(settings.language)

    // Initial animated startup loading screen before entering Auth / Main Menu
    var bootComplete by remember { mutableStateOf(false) }
    var bootProgress by remember { mutableFloatStateOf(0.04f) }
    var bootStepIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        for (step in 1..24) {
            delay(70L)
            bootProgress = step / 24f
            bootStepIndex = (step / 9).coerceAtMost(2)
        }
        bootComplete = true
    }

    if (!bootComplete) {
        LoadingScreen(
            strings = strings,
            progress = bootProgress,
            tip = strings.bootMessages.getOrElse(bootStepIndex) { strings.bootMessages.first() },
            isBootSequence = true
        )
        return
    }

    if (!firebaseReady) {
        var offlineMenuEntered by remember { mutableStateOf(false) }
        if (!offlineMenuEntered) {
            AuthTitleScreen(
                strings = strings,
                language = settings.language,
                onSelectLanguage = { lang -> settingsStore.update { it.copy(language = lang) } },
                isFirebaseReady = false,
                onOfflineModeContinue = { offlineMenuEntered = true },
                onAuthSuccess = {}
            )
        } else {
            key("offline_local") {
                GameSessionHost(
                    currentUserId = "offline_local",
                    cloudEnabled = false,
                    userLabel = null,
                    settingsStore = settingsStore,
                    onSignOut = null
                )
            }
        }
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
        AuthTitleScreen(
            strings = strings,
            language = settings.language,
            onSelectLanguage = { lang -> settingsStore.update { it.copy(language = lang) } },
            isFirebaseReady = true,
            onOfflineModeContinue = {},
            onAuthSuccess = {}
        )
    } else {
        key(signedInUser.uid) {
            GameSessionHost(
                currentUserId = signedInUser.uid,
                cloudEnabled = true,
                userLabel = signedInUser.email ?: signedInUser.displayName,
                settingsStore = settingsStore,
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
private fun GameSessionHost(
    currentUserId: String,
    cloudEnabled: Boolean,
    userLabel: String?,
    settingsStore: GameSettingsStore,
    onSignOut: (() -> Unit)?
) {
    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val cloudRepo = if (cloudEnabled) {
                    val dbId = app.getString(R.string.firestore_database_id)
                    CloudSaveRepository(FirebaseFirestore.getInstance(dbId))
                } else {
                    null
                }
                GameViewModel(
                    repository = GameRepository(GameDatabase.getInstance(app).saveDao()),
                    cloudRepository = cloudRepo,
                    currentUserId = currentUserId,
                    settingsStore = settingsStore
                )
            }
        }
    )

    val hud by gameViewModel.hudState.collectAsStateWithLifecycle()
    val cloudSaveState by gameViewModel.cloudSaveState.collectAsStateWithLifecycle()
    val settings by gameViewModel.settingsState.collectAsStateWithLifecycle()
    val strings = stringsFor(settings.language)

    when (hud.route) {
        GameScreenRoute.TITLE -> TitleScreen(
            strings = strings,
            hasSavedJourney = hud.hasSavedJourney,
            savedRegionSummary = hud.savedRegionSummary,
            cloudSaveState = if (cloudEnabled) cloudSaveState else null,
            userLabel = userLabel,
            settings = settings,
            onUpdateSettings = { gameViewModel.updateSettings(it) },
            onResetSettings = { gameViewModel.resetSettings() },
            onContinueJourney = { gameViewModel.continueJourney() },
            onNewJourney = { gameViewModel.startNewJourney() },
            onSignOut = onSignOut
        )
        GameScreenRoute.INTRO_FLIGHT -> PlaneCrashIntroScreen(
            strings = strings,
            onIntroFinished = { gameViewModel.finishPlaneIntro() }
        )
        GameScreenRoute.LOADING -> LoadingScreen(
            strings = strings,
            progress = hud.loadingProgress,
            tip = hud.loadingTip,
            isBootSequence = false
        )
        GameScreenRoute.PLAYING -> GameScreen(
            strings = strings,
            hud = hud,
            viewModel = gameViewModel,
            onSignOut = onSignOut
        )
    }
}
