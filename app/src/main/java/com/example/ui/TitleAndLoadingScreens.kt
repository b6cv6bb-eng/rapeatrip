package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.cloud.CloudRoadTripSave
import com.example.data.cloud.onGoogleSignInClicked
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.GoldenSand
import com.example.ui.theme.MutedDust
import com.example.ui.theme.NightAsphalt
import com.example.ui.theme.RadioPhosphor
import com.example.ui.theme.WarningRed
import com.example.ui.theme.WarmBone

@Composable
fun AuthTitleScreen(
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
                            NightAsphalt.copy(alpha = 0.58f),
                            NightAsphalt.copy(alpha = 0.28f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NightAsphalt.copy(alpha = 0.72f))
                        .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = null,
                        tint = RadioPhosphor.copy(alpha = pulseAlpha),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "USA • 1998 • CARRIER 104.7 MHz",
                        style = MaterialTheme.typography.labelLarge,
                        color = RadioPhosphor
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "DEAD FREQUENCY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 54.sp,
                        letterSpacing = 3.sp
                    ),
                    color = WarmBone
                )

                Text(
                    text = "SIGN IN TO SYNC YOUR 1998 ROAD TRIP LOG",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenSand
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Sign in with your Google account to back up your station wagon restoration, survival inventory, and progress toward Redstone across devices.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmBone.copy(alpha = 0.88f)
                )

                Spacer(modifier = Modifier.height(20.dp))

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
                    modifier = Modifier
                        .height(52.dp)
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
                            text = "CONNECTING...",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SIGN IN WITH GOOGLE",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarningRed,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NightAsphalt.copy(alpha = 0.82f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(24.dp))

            Surface(
                color = NightAsphalt.copy(alpha = 0.78f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .border(1.dp, DesertAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FLIGHT MANIFEST // SURVIVORS",
                        style = MaterialTheme.typography.labelLarge,
                        color = DesertAmber
                    )
                    ProtagonistSummaryRow(
                        name = "Dante Moreira, 36",
                        role = "Pilot & Navigator",
                        perk = "Fuel conservation, steady mountain handling & compass routes"
                    )
                    ProtagonistSummaryRow(
                        name = "Rogério Batista, 41",
                        role = "Logistics & Mechanic",
                        perk = "2x faster car rebuilds, stronger repairs & 25% shop discounts"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(WarmBone.copy(alpha = 0.14f))
                    )
                    Text(
                        text = "5 SEAMLESS 3D REGIONS: Hollow Creek • Route 66 • Dry Valley • Black Mountain • Redstone",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedDust
                    )
                }
            }
        }
    }
}

@Composable
fun TitleScreen(
    hasSavedJourney: Boolean,
    cloudSaveState: CloudUiState<CloudRoadTripSave?>,
    userLabel: String?,
    onContinueJourney: () -> Unit,
    onNewJourney: () -> Unit,
    onSignOut: () -> Unit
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

    Box(modifier = Modifier.fillMaxSize()) {
        // User-provided Sunset Highway Artwork (Full-bleed landscape)
        Image(
            painter = painterResource(id = R.drawable.bg_title_sunset),
            contentDescription = "Dead Frequency 1998 Desert Sunset Highway",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic dark gradient scrim for razor-sharp typography legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NightAsphalt.copy(alpha = 0.88f),
                            NightAsphalt.copy(alpha = 0.52f),
                            NightAsphalt.copy(alpha = 0.25f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Title, Setting Tagline, Primary Actions
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NightAsphalt.copy(alpha = 0.72f))
                            .border(1.dp, RadioPhosphor.copy(alpha = pulseAlpha * 0.7f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = RadioPhosphor.copy(alpha = pulseAlpha),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "USA • 1998 • CARRIER 104.7 MHz",
                            style = MaterialTheme.typography.labelLarge,
                            color = RadioPhosphor
                        )
                    }

                    val cloudBadgeText = when (cloudSaveState) {
                        is CloudUiState.Loading -> "CLOUD SYNC..."
                        is CloudUiState.Success -> if (cloudSaveState.data != null) "CLOUD SAVE: ${cloudSaveState.data.regionName.uppercase()}" else "CLOUD READY"
                        is CloudUiState.Error -> "LOCAL CACHE"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NightAsphalt.copy(alpha = 0.72f))
                            .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = GoldenSand,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = cloudBadgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenSand
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "DEAD FREQUENCY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 54.sp,
                        letterSpacing = 3.sp
                    ),
                    color = WarmBone
                )

                Text(
                    text = "HOLLOW CREEK TO REDSTONE — 3D OPEN-WORLD ROAD TRIP",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenSand
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Stranded after a secret cargo flight crash, pilot Dante Moreira and mechanic Rogério Batista must rebuild a stripped 1998 station wagon and drive across five interconnected desert and mountain regions.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmBone.copy(alpha = 0.88f)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (hasSavedJourney) {
                        Button(
                            onClick = onContinueJourney,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesertAmber,
                                contentColor = NightAsphalt
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("continue_journey_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CONTINUE TRIP",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onNewJourney,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmBone),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("new_journey_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("NEW TRIP", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Button(
                            onClick = onNewJourney,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesertAmber,
                                contentColor = NightAsphalt
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("start_journey_button")
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "START ROAD TRIP",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(24.dp))

            // Right Column: Protagonist & World Briefing Card + Account Sign Out
            Surface(
                color = NightAsphalt.copy(alpha = 0.78f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .border(1.dp, DesertAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FLIGHT MANIFEST // SURVIVORS",
                        style = MaterialTheme.typography.labelLarge,
                        color = DesertAmber
                    )
                    ProtagonistSummaryRow(
                        name = "Dante Moreira, 36",
                        role = "Pilot & Navigator",
                        perk = "Fuel conservation, steady mountain handling & compass routes"
                    )
                    ProtagonistSummaryRow(
                        name = "Rogério Batista, 41",
                        role = "Logistics & Mechanic",
                        perk = "2x faster car rebuilds, stronger repairs & 25% shop discounts"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(WarmBone.copy(alpha = 0.14f))
                    )
                    Text(
                        text = "5 SEAMLESS 3D REGIONS: Hollow Creek • Route 66 • Dry Valley • Black Mountain • Redstone",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedDust
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = userLabel ?: "Signed in with Google",
                            style = MaterialTheme.typography.labelSmall,
                            color = RadioPhosphor
                        )
                        OutlinedButton(
                            onClick = onSignOut,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmBone),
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
        }
    }
}

@Composable
private fun ProtagonistSummaryRow(name: String, role: String, perk: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = WarmBone)
            Text(role, style = MaterialTheme.typography.labelSmall, color = GoldenSand)
        }
        Text(perk, style = MaterialTheme.typography.bodyMedium, color = MutedDust)
    }
}

@Composable
fun LoadingScreen(
    progress: Float,
    tip: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // User-provided Night Crescent Moon Gas Station Artwork (Full-bleed landscape)
        Image(
            painter = painterResource(id = R.drawable.bg_loading_night),
            contentDescription = "Dead Frequency Night Desert Gas Station Loading Screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NightAsphalt.copy(alpha = 0.35f),
                            NightAsphalt.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 36.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "TUNING 104.7 MHz — LOADING 3D WORLD",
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

            // Analog radio dial progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(WarmBone.copy(alpha = 0.16f))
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
