package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppStrings
import com.example.data.GameLanguage
import com.example.data.GameSettings
import com.example.data.cloud.CloudRoadTripSave
import com.example.data.cloud.onGoogleSignInClicked
import com.example.ui.theme.CanyonSlate
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.GoldenSand
import com.example.ui.theme.MutedDust
import com.example.ui.theme.NightAsphalt
import com.example.ui.theme.RadioPhosphor
import com.example.ui.theme.WarningRed
import com.example.ui.theme.WarmBone
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AuthTitleScreen(
    strings: AppStrings,
    language: GameLanguage,
    onSelectLanguage: (GameLanguage) -> Unit,
    isFirebaseReady: Boolean,
    onOfflineModeContinue: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "authRadioPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "authPulseAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_title_sunset),
            contentDescription = "Dead Frequency 1998",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.92f),
                            NightAsphalt.copy(alpha = 0.62f),
                            NightAsphalt.copy(alpha = 0.16f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NightAsphalt.copy(alpha = 0.78f))
                        .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = RadioPhosphor.copy(alpha = pulseAlpha),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = strings.usa1998, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RadioPhosphor)
                }

                // Quick Language Switcher on entry screen
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameLanguage.entries.forEach { lang ->
                        val active = language == lang
                        OutlinedButton(
                            onClick = { onSelectLanguage(lang) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) DesertAmber.copy(alpha = 0.26f) else NightAsphalt.copy(alpha = 0.76f),
                                contentColor = if (active) DesertAmber else WarmBone
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(lang.code.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "DEAD FREQUENCY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        letterSpacing = 2.5.sp
                    ),
                    color = WarmBone
                )

                Text(
                    text = strings.roadToRedstone,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = GoldenSand
                )

                if (isFirebaseReady) {
                    Text(
                        text = strings.authSubtitle,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = WarmBone.copy(alpha = 0.88f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isSigningIn = false
                                },
                                scope = scope
                            )
                        },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DesertAmber,
                            contentColor = NightAsphalt
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 240.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                color = NightAsphalt,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.signingIn, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.signInGoogle, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = NightAsphalt.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.border(1.dp, WarningRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                fontSize = 11.sp,
                                color = WarningRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = NightAsphalt.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(strings.offlineModeTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldenSand)
                            Text(strings.offlineModeDesc, fontSize = 11.sp, lineHeight = 14.sp, color = WarmBone.copy(alpha = 0.86f))
                        }
                    }

                    Button(
                        onClick = onOfflineModeContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DesertAmber,
                            contentColor = NightAsphalt
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 240.dp)
                            .testTag("enter_offline_menu_button")
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.enterMainMenu, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = strings.footerTagline,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MutedDust
            )
        }
    }
}

@Composable
fun TitleScreen(
    strings: AppStrings,
    hasSavedJourney: Boolean,
    savedRegionSummary: String?,
    cloudSaveState: CloudUiState<CloudRoadTripSave?>?,
    userLabel: String?,
    settings: GameSettings,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onResetSettings: () -> Unit,
    onContinueJourney: () -> Unit,
    onNewJourney: () -> Unit,
    onSignOut: (() -> Unit)?
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radioPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    var showSettings by remember { mutableStateOf(false) }
    var showTutorials by remember { mutableStateOf(false) }
    var showConfirmNew by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_title_sunset),
            contentDescription = "Dead Frequency 1998",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.93f),
                            NightAsphalt.copy(alpha = 0.62f),
                            NightAsphalt.copy(alpha = 0.14f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status & Account Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NightAsphalt.copy(alpha = 0.78f))
                            .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = RadioPhosphor.copy(alpha = pulseAlpha),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.usa1998, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RadioPhosphor)
                    }

                    val syncText = when (cloudSaveState) {
                        null -> strings.localSaveBadge
                        is CloudUiState.Loading -> strings.cloudSyncing
                        is CloudUiState.Success -> if (cloudSaveState.data != null) "${strings.cloudSavedPrefix}: ${cloudSaveState.data.regionName.uppercase()}" else strings.cloudReady
                        is CloudUiState.Error -> strings.localFallbackBadge
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NightAsphalt.copy(alpha = 0.78f))
                            .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (cloudSaveState == null) Icons.Default.Save else Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = GoldenSand,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(syncText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = GoldenSand)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick language chip in Top Bar
                    OutlinedButton(
                        onClick = {
                            val next = if (settings.language == GameLanguage.PT) GameLanguage.EN else GameLanguage.PT
                            onUpdateSettings { it.copy(language = next) }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NightAsphalt.copy(alpha = 0.76f),
                            contentColor = GoldenSand
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(settings.language.code.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (onSignOut != null) {
                        if (!userLabel.isNullOrBlank()) {
                            Text(
                                text = userLabel,
                                fontSize = 11.sp,
                                color = WarmBone.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NightAsphalt.copy(alpha = 0.76f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NightAsphalt.copy(alpha = 0.76f),
                                contentColor = WarmBone
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("title_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(strings.signOut, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Sleek Glassmorphic Menu Stack (Fits comfortably with zero clutter & zero scroll!)
            Surface(
                color = NightAsphalt.copy(alpha = 0.68f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .widthIn(min = 310.dp, max = 390.dp)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(DesertAmber.copy(alpha = 0.55f), RadioPhosphor.copy(alpha = 0.25f))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DEAD FREQUENCY",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            letterSpacing = 2.sp
                        ),
                        color = WarmBone
                    )
                    Text(
                        text = strings.roadToRedstone,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = GoldenSand
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    if (hasSavedJourney) {
                        Button(
                            onClick = onContinueJourney,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesertAmber,
                                contentColor = NightAsphalt
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("continue_journey_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.continueJourney, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                if (!savedRegionSummary.isNullOrBlank()) {
                                    Text(
                                        text = savedRegionSummary,
                                        fontSize = 10.sp,
                                        color = NightAsphalt.copy(alpha = 0.82f)
                                    )
                                }
                            }
                        }
                    }

                    if (hasSavedJourney) {
                        OutlinedButton(
                            onClick = { showConfirmNew = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CanyonSlate.copy(alpha = 0.72f),
                                contentColor = WarmBone
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("new_journey_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = GoldenSand, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.newJourney, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        Button(
                            onClick = onNewJourney,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesertAmber,
                                contentColor = NightAsphalt
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_journey_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Flight, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.newJourney, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showTutorials = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CanyonSlate.copy(alpha = 0.72f),
                                contentColor = WarmBone
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tutorials_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = RadioPhosphor, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(strings.tutorials, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }

                        OutlinedButton(
                            onClick = { showSettings = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CanyonSlate.copy(alpha = 0.72f),
                                contentColor = WarmBone
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_button")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = GoldenSand, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(strings.settings, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Text(
                text = strings.footerTagline,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MutedDust
            )
        }

        if (showSettings) {
            SettingsOverlay(
                strings = strings,
                settings = settings,
                onUpdate = onUpdateSettings,
                onResetDefaults = onResetSettings,
                onClose = { showSettings = false }
            )
        }

        if (showTutorials) {
            TutorialsOverlay(
                strings = strings,
                onClose = { showTutorials = false }
            )
        }

        if (showConfirmNew) {
            ConfirmNewJourneyDialog(
                strings = strings,
                onConfirm = {
                    showConfirmNew = false
                    onNewJourney()
                },
                onDismiss = { showConfirmNew = false }
            )
        }
    }
}

@Composable
fun LoadingScreen(
    strings: AppStrings,
    progress: Float,
    tip: String,
    isBootSequence: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loadingAnim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val bgZoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgZoom"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_loading_night),
            contentDescription = "Dead Frequency Loading Screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgZoom
                    scaleY = bgZoom
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.56f),
                            Color.Transparent,
                            NightAsphalt.copy(alpha = 0.45f),
                            NightAsphalt.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 30.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.usa1998, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldenSand)
                    Text(
                        text = "DEAD FREQUENCY",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            letterSpacing = 2.5.sp
                        ),
                        color = WarmBone
                    )
                }

                Surface(
                    color = NightAsphalt.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(1.dp, RadioPhosphor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Text(strings.carrierSignal, fontSize = 9.sp, color = MutedDust)
                            Text("104.7 MHz", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RadioPhosphor)
                        }
                        Canvas(
                            modifier = Modifier
                                .width(92.dp)
                                .height(26.dp)
                        ) {
                            val midY = size.height * 0.5f
                            val path = Path()
                            val steps = 32
                            for (i in 0..steps) {
                                val t = i / steps.toFloat()
                                val x = t * size.width
                                val env = sin(t * PI).toFloat()
                                val y = midY + sin(t * 14f + wavePhase) * (size.height * 0.36f) * env
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawLine(
                                color = WarmBone.copy(alpha = 0.16f),
                                start = Offset(0f, midY),
                                end = Offset(size.width, midY),
                                strokeWidth = 1.5f
                            )
                            drawPath(
                                path = path,
                                color = RadioPhosphor,
                                style = Stroke(width = 3f, cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }

            Surface(
                color = NightAsphalt.copy(alpha = 0.82f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DesertAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 14.dp)) {
                            Text(
                                text = if (isBootSequence) strings.bootHeader else strings.worldLoadHeader,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = RadioPhosphor
                            )
                            Text(
                                text = tip,
                                fontSize = 12.sp,
                                color = WarmBone
                            )
                        }
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DesertAmber
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CanyonSlate)
                            .border(1.dp, GoldenSand.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(DesertAmber, GoldenSand, RadioPhosphor)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}
