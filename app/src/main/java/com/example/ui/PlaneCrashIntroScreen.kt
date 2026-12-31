package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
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
fun PlaneCrashIntroScreen(
    strings: AppStrings,
    onIntroFinished: () -> Unit
) {
    var stage by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "planeCockpitAnim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val alarmPulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alarm"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0C12))) {
        // First-Person Cargo Jet Cockpit & Horizon Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val bankDeg = when (stage) {
                0 -> sin(animPhase) * 2.5f
                1 -> sin(animPhase * 3f) * 14f - 6f
                else -> -9f
            }
            val pitchOffset = when (stage) {
                0 -> 0f
                1 -> h * 0.12f + sin(animPhase * 4f) * 12f
                else -> h * 0.24f
            }

            // Sky & Ocean / Island outside cockpit windshield
            rotate(degrees = bankDeg, pivot = Offset(w * 0.5f, h * 0.42f)) {
                val horizonY = h * 0.46f + pitchOffset
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = when (stage) {
                            0 -> listOf(Color(0xFF091326), Color(0xFF1E2D4A), Color(0xFFE07A3C))
                            1 -> listOf(Color(0xFF140C16), Color(0xFF3A1A22), Color(0xFFD4522A))
                            else -> listOf(Color(0xFF1B1410), Color(0xFF472515), Color(0xFFE68A2E))
                        }
                    ),
                    topLeft = Offset(-w * 0.2f, -h * 0.3f),
                    size = Size(w * 1.4f, horizonY + h * 0.3f)
                )

                // Ocean / Island Terrain below horizon
                drawRect(
                    color = if (stage < 2) Color(0xFF0C1824) else Color(0xFF2B2118),
                    topLeft = Offset(-w * 0.2f, horizonY),
                    size = Size(w * 1.4f, h * 0.9f)
                )

                // Island silhouette appearing ahead in stages 1 and 2
                if (stage >= 1) {
                    val islandPath = Path().apply {
                        moveTo(w * 0.18f, horizonY)
                        lineTo(w * 0.36f, horizonY - h * (if (stage == 1) 0.05f else 0.11f))
                        lineTo(w * 0.55f, horizonY - h * (if (stage == 1) 0.03f else 0.07f))
                        lineTo(w * 0.74f, horizonY - h * (if (stage == 1) 0.06f else 0.12f))
                        lineTo(w * 0.88f, horizonY)
                        close()
                    }
                    drawPath(islandPath, color = Color(0xFF221A14))
                }
            }

            // Cockpit Windshield Frame & Pillars
            val pillarColor = Color(0xFF14161B)
            drawLine(pillarColor, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h * 0.62f), strokeWidth = 22f)
            drawLine(pillarColor, Offset(w * 0.18f, 0f), Offset(w * 0.06f, h * 0.65f), strokeWidth = 26f)
            drawLine(pillarColor, Offset(w * 0.82f, 0f), Offset(w * 0.94f, h * 0.65f), strokeWidth = 26f)

            // Cockpit Glare Shield / Instrument Panel along lower half
            drawRect(
                color = Color(0xFF111317),
                topLeft = Offset(0f, h * 0.58f),
                size = Size(w, h * 0.42f)
            )
            drawLine(Color(0xFF2B303A), Offset(0f, h * 0.58f), Offset(w, h * 0.58f), strokeWidth = 4f)

            // Primary Flight Display (Artificial Horizon) + Warning Glow
            val pfdX = w * 0.14f
            val pfdY = h * 0.62f
            drawRect(Color(0xFF0A1412), Offset(pfdX, pfdY), Size(150f, 92f))
            drawRect(
                color = if (stage == 1) WarningRed.copy(alpha = alarmPulse) else RadioPhosphor.copy(alpha = 0.65f),
                topLeft = Offset(pfdX, pfdY),
                size = Size(150f, 92f),
                style = Stroke(width = 3f)
            )
            // Radio Waveform on Center Avionics Screen
            val radX = w * 0.45f
            drawRect(Color(0xFF0C1014), Offset(radX, pfdY), Size(170f, 92f))
            val wavePath = Path()
            for (i in 0..28) {
                val t = i / 28f
                val x = radX + 10f + t * 150f
                val amp = if (stage == 0) 8f else 28f
                val y = pfdY + 46f + sin(t * 16f + animPhase * 2f) * amp
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            }
            drawPath(
                wavePath,
                color = if (stage == 1) WarningRed else RadioPhosphor,
                style = Stroke(width = 3f)
            )

            // Red cockpit alert wash during turbine fire / crash
            if (stage == 1) {
                drawRect(WarningRed.copy(alpha = 0.16f * alarmPulse), Offset.Zero, size)
            } else if (stage == 2) {
                drawRect(DesertAmber.copy(alpha = 0.12f), Offset.Zero, size)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Telemetry Strip + Skip Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (stage == 1) WarningRed.copy(alpha = 0.90f) else NightAsphalt.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(
                            1.dp,
                            if (stage == 1) WarningRed else RadioPhosphor.copy(alpha = 0.6f),
                            RoundedCornerShape(8.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (stage == 1) Icons.Default.Warning else Icons.Default.Flight,
                                contentDescription = null,
                                tint = if (stage == 1) WarmBone else RadioPhosphor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.introStageBadge[stage],
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmBone
                            )
                        }
                    }

                    Surface(
                        color = NightAsphalt.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${strings.introAltitude[stage]}  •  ${strings.introSpeed[stage]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (stage == 1) DesertAmber else GoldenSand,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onIntroFinished,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NightAsphalt.copy(alpha = 0.78f),
                        contentColor = WarmBone
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(strings.introSkip, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Bottom Compact Story Card (Zero scrolling, sharp readability)
            Surface(
                color = NightAsphalt.copy(alpha = 0.90f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (stage == 1) WarningRed.copy(alpha = 0.7f) else DesertAmber.copy(alpha = 0.5f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.introTitles[stage],
                                style = MaterialTheme.typography.titleMedium,
                                color = if (stage == 1) WarningRed else DesertAmber
                            )
                            Text(
                                text = "• ${strings.introLocation[stage]}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedDust
                            )
                        }

                        Surface(
                            color = CanyonSlate.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${strings.introSpeaker1[stage]}: ${strings.introLine1[stage]}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmBone
                                )
                                Text(
                                    text = "${strings.introSpeaker2[stage]}: ${strings.introLine2[stage]}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldenSand
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (stage < 2) stage++ else onIntroFinished()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (stage == 1) WarningRed else DesertAmber,
                            contentColor = if (stage == 1) WarmBone else NightAsphalt
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("intro_next_button")
                    ) {
                        Text(
                            text = strings.introActionLabels[stage],
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
