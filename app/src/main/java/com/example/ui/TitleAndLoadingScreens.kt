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
            contentDescription = "Dead Frequency 1998 Desert Sunset Highway",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.90f),
                            NightAsphalt.copy(alpha = 0.56f),
                            NightAsphalt.copy(alpha = 0.14f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(NightAsphalt.copy(alpha = 0.72f))
                    .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.75f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = null,
                    tint = RadioPhosphor.copy(alpha = pulseAlpha),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "USA • 1998 • CARRIER 104.7 MHz",
                    style = MaterialTheme.typography.labelLarge,
                    color = RadioPhosphor
                )
            }

            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DEAD FREQUENCY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 58.sp,
                        letterSpacing = 3.sp
                    ),
                    color = WarmBone
                )

                Text(
                    text = "HOLLOW CREEK TO REDSTONE",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenSand
                )

                if (isFirebaseReady) {
                    Text(
                        text = "Sign in with your Google account to sync your road trip log, vehicle upgrades, and progress across devices.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmBone.copy(alpha = 0.88f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .widthIn(min = 260.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                color = NightAsphalt,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "SIGNING IN...",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "SIGN IN WITH GOOGLE",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = NightAsphalt.copy(alpha = 0.86f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.border(1.dp, WarningRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarningRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "LOCAL SAVE MODE",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldenSand
                            )
                            Text(
                                text = "Cloud sync is disabled in this APK because google-services.json was not bundled. Your road trip will save directly on this device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmBone.copy(alpha = 0.86f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOfflineModeContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DesertAmber,
                            contentColor = NightAsphalt
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .widthIn(min = 260.dp)
                            .testTag("enter_offline_menu_button")
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ENTER MAIN MENU",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Text(
                text = "3D OPEN-WORLD SURVIVAL ROAD TRIP • MOJAVE TO REDSTONE",
                style = MaterialTheme.typography.labelSmall,
                color = MutedDust
            )
        }
    }
}

@Composable
fun TitleScreen(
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
        // User-provided Sunset Highway Artwork (Full-bleed landscape)
        Image(
            painter = painterResource(id = R.drawable.bg_title_sunset),
            contentDescription = "Dead Frequency 1998 Desert Sunset Highway",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic dark scrim on the left so the menu is crisp while the sunset road shines on the right
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.92f),
                            NightAsphalt.copy(alpha = 0.58f),
                            NightAsphalt.copy(alpha = 0.12f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 20.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NightAsphalt.copy(alpha = 0.76f))
                            .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = RadioPhosphor.copy(alpha = pulseAlpha),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "104.7 MHz • USA 1998",
                            style = MaterialTheme.typography.labelLarge,
                            color = RadioPhosphor
                        )
                    }

                    val syncText = when (cloudSaveState) {
                        null -> "LOCAL DEVICE SAVE"
                        is CloudUiState.Loading -> "CLOUD SYNC..."
                        is CloudUiState.Success -> if (cloudSaveState.data != null) "CLOUD: ${cloudSaveState.data.regionName.uppercase()}" else "CLOUD READY"
                        is CloudUiState.Error -> "LOCAL FALLBACK"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NightAsphalt.copy(alpha = 0.76f))
                            .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (cloudSaveState == null) Icons.Default.Save else Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = GoldenSand,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(syncText, style = MaterialTheme.typography.labelSmall, color = GoldenSand)
                    }
                }

                if (onSignOut != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!userLabel.isNullOrBlank()) {
                            Text(
                                text = userLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmBone.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NightAsphalt.copy(alpha = 0.74f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NightAsphalt.copy(alpha = 0.74f),
                                contentColor = WarmBone
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("title_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Main Menu Stack (Clean Left Focal Column, Zero Clutter)
            Column(
                modifier = Modifier.widthIn(min = 320.dp, max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "DEAD FREQUENCY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 54.sp,
                        letterSpacing = 3.sp
                    ),
                    color = WarmBone
                )
                Text(
                    text = "THE ROAD TO REDSTONE",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenSand
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (hasSavedJourney) {
                    Button(
                        onClick = onContinueJourney,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DesertAmber,
                            contentColor = NightAsphalt
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("continue_journey_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "CONTINUE JOURNEY",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            if (!savedRegionSummary.isNullOrBlank()) {
                                Text(
                                    text = savedRegionSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NightAsphalt.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                if (hasSavedJourney) {
                    OutlinedButton(
                        onClick = { showConfirmNew = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NightAsphalt.copy(alpha = 0.72f),
                            contentColor = WarmBone
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("new_journey_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = GoldenSand)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("NEW JOURNEY", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                } else {
                    Button(
                        onClick = onNewJourney,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DesertAmber,
                            contentColor = NightAsphalt
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_journey_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "NEW JOURNEY",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showTutorials = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NightAsphalt.copy(alpha = 0.72f),
                            contentColor = WarmBone
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tutorials_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = RadioPhosphor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tutorials", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = { showSettings = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NightAsphalt.copy(alpha = 0.72f),
                            contentColor = WarmBone
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = GoldenSand, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Settings", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Subtle footer
            Text(
                text = "5 INTERCONNECTED REGIONS • FULL VEHICLE RESTORATION • 1998 MOJAVE",
                style = MaterialTheme.typography.labelSmall,
                color = MutedDust
            )
        }

        if (showSettings) {
            SettingsOverlay(
                settings = settings,
                onUpdate = onUpdateSettings,
                onResetDefaults = onResetSettings,
                onClose = { showSettings = false }
            )
        }

        if (showTutorials) {
            TutorialsOverlay(onClose = { showTutorials = false })
        }

        if (showConfirmNew) {
            ConfirmNewJourneyDialog(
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
        // User-provided Night Crescent Moon Gas Station Artwork with subtle Ken Burns drift
        Image(
            painter = painterResource(id = R.drawable.bg_loading_night),
            contentDescription = "Dead Frequency Night Desert Gas Station Loading Screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgZoom
                    scaleY = bgZoom
                }
        )

        // Cinematic dark gradient scrim preserving twilight sky and glowing red pump
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.58f),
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
                .padding(horizontal = 36.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Lockup: Brand + Animated 104.7 MHz Radio Oscilloscope
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "USA • 1998",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldenSand
                    )
                    Text(
                        text = "DEAD FREQUENCY",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 42.sp,
                            letterSpacing = 3.sp
                        ),
                        color = WarmBone
                    )
                }

                Surface(
                    color = NightAsphalt.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, RadioPhosphor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text("CARRIER SIGNAL", style = MaterialTheme.typography.labelSmall, color = MutedDust)
                            Text("104.7 MHz", style = MaterialTheme.typography.titleMedium, color = RadioPhosphor)
                        }
                        Canvas(
                            modifier = Modifier
                                .width(110.dp)
                                .height(30.dp)
                        ) {
                            val midY = size.height * 0.5f
                            val path = Path()
                            val steps = 36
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
                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }

            // Bottom Analog Radio Dial Progress Bar
            Surface(
                color = NightAsphalt.copy(alpha = 0.76f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DesertAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Text(
                                text = if (isBootSequence) "INITIALIZING 104.7 MHz RECEIVER" else "TUNING 104.7 MHz — LOADING 3D WORLD",
                                style = MaterialTheme.typography.labelLarge,
                                color = RadioPhosphor
                            )
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmBone
                            )
                        }
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DesertAmber
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(CanyonSlate)
                            .border(1.dp, GoldenSand.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                                .clip(RoundedCornerShape(5.dp))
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
