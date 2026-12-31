package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameSettings
import com.example.data.GraphicsQuality
import com.example.data.TimeCycleSpeed
import com.example.ui.theme.CanyonSlate
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.GoldenSand
import com.example.ui.theme.MutedDust
import com.example.ui.theme.NightAsphalt
import com.example.ui.theme.RadioPhosphor
import com.example.ui.theme.WarmBone

@Composable
fun SettingsOverlay(
    settings: GameSettings,
    onUpdate: ((GameSettings) -> GameSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 420.dp, max = 720.dp)
                .fillMaxWidth()
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = DesertAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GAME SETTINGS", style = MaterialTheme.typography.headlineMedium, color = DesertAmber)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_settings_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close settings", tint = WarmBone)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    item {
                        SettingsSectionCard(title = "3D VIEW DISTANCE & QUALITY") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GraphicsQuality.entries.forEach { tier ->
                                    val selected = settings.graphicsQuality == tier
                                    OutlinedButton(
                                        onClick = { onUpdate { it.copy(graphicsQuality = tier) } },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) DesertAmber.copy(alpha = 0.24f) else Color.Transparent,
                                            contentColor = if (selected) DesertAmber else WarmBone
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text(tier.name, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = settings.graphicsQuality.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedDust
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "CAMERA & STEERING") {
                            Text(
                                text = "Camera Orbit Sensitivity (${"%.1f".format(settings.cameraSensitivity)}x)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmBone
                            )
                            Slider(
                                value = settings.cameraSensitivity,
                                onValueChange = { value -> onUpdate { it.copy(cameraSensitivity = value) } },
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = DesertAmber,
                                    activeTrackColor = DesertAmber
                                )
                            )

                            Text(
                                text = "Steering Response (${"%.1f".format(settings.steeringSensitivity)}x)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmBone
                            )
                            Slider(
                                value = settings.steeringSensitivity,
                                onValueChange = { value -> onUpdate { it.copy(steeringSensitivity = value) } },
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldenSand,
                                    activeTrackColor = GoldenSand
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Invert Camera Drag", style = MaterialTheme.typography.bodyMedium, color = WarmBone)
                                    Text("Reverse horizontal touch orbit direction", style = MaterialTheme.typography.labelSmall, color = MutedDust)
                                }
                                Switch(
                                    checked = settings.invertCameraOrbit,
                                    onCheckedChange = { checked -> onUpdate { it.copy(invertCameraOrbit = checked) } },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NightAsphalt, checkedTrackColor = DesertAmber)
                                )
                            }
                        }
                    }

                    item {
                        SettingsSectionCard(title = "WORLD & HUD") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Live Radio Ticker", style = MaterialTheme.typography.bodyMedium, color = WarmBone)
                                    Text("Show 104.7 MHz & regional radio subtitles on HUD", style = MaterialTheme.typography.labelSmall, color = MutedDust)
                                }
                                Switch(
                                    checked = settings.showRadioTicker,
                                    onCheckedChange = { checked -> onUpdate { it.copy(showRadioTicker = checked) } },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NightAsphalt, checkedTrackColor = RadioPhosphor)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Day / Night Cycle Speed", style = MaterialTheme.typography.bodyMedium, color = WarmBone)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TimeCycleSpeed.entries.forEach { spd ->
                                    val selected = settings.timeCycleSpeed == spd
                                    OutlinedButton(
                                        onClick = { onUpdate { it.copy(timeCycleSpeed = spd) } },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) RadioPhosphor.copy(alpha = 0.22f) else Color.Transparent,
                                            contentColor = if (selected) RadioPhosphor else WarmBone
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text(spd.label, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetDefaults,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Defaults")
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Save & Back", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NightAsphalt.copy(alpha = 0.62f), RoundedCornerShape(12.dp))
            .border(1.dp, WarmBone.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = GoldenSand)
        content()
    }
}

private data class TutorialTopic(
    val title: String,
    val icon: ImageVector,
    val bullets: List<Pair<String, String>>
)

@Composable
fun TutorialsOverlay(
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var selectedTab by remember { mutableIntStateOf(0) }

    val topics = remember {
        listOf(
            TutorialTopic(
                title = "Controls",
                icon = Icons.Default.Gamepad,
                bullets = listOf(
                    "Left Joystick (On Foot)" to "Walk smoothly in any direction. Toggle RUN to sprint using stamina.",
                    "Drag Screen" to "Orbit the 3D camera freely around your survivor or station wagon.",
                    "Interact & Pick Up" to "Approach green glowing beacons, parts, diners, or pumps and tap Interact.",
                    "Partner Swap" to "Tap the top-center character pill anytime to switch driving/repair roles."
                )
            ),
            TutorialTopic(
                title = "Wagon Rebuild",
                icon = Icons.Default.Build,
                bullets = listOf(
                    "Step 1 — Scavenge Parts" to "Search around the Hollow Creek hangar, crane, and fuel tanks for the V6 Engine, Radiator, 12V Battery, and two missing wheels.",
                    "Step 2 — Carry & Install" to "Carry each part back to the Station Wagon and tap Install Part.",
                    "Step 3 — Under-Hood Bench" to "Open Hood / Repair next to the car to tune engine health, flush the radiator, seal leaks, or pour a 20L Jerry Can.",
                    "Step 4 — Garage Customization" to "Visit Dry Valley or Redstone workshops to repaint, swap rims/tires, lift suspension, or drop in a Turbo V8."
                )
            ),
            TutorialTopic(
                title = "Driving",
                icon = Icons.Default.DirectionsCar,
                bullets = listOf(
                    "Pedals & Steering" to "Use the right-side GAS and BRAKE/REV pedals with the left STEER pad. Hold Brake at a stop to shift into Reverse.",
                    "Camera Views" to "Switch between 3D Chase Cam and Dashboard Cockpit view while driving.",
                    "Engine Heat & Slopes" to "Climbing Black Mountain Pass heats the engine—slow down or service the radiator if Temp passes 104°C.",
                    "Headlights & Signals" to "Toggle headlights at night (uses battery faster unless the Alternator is installed)."
                )
            ),
            TutorialTopic(
                title = "Survival & Radio",
                icon = Icons.Default.Radio,
                bullets = listOf(
                    "Hunger, Thirst & Stamina" to "Eat rations or drink water from your Survival Pack, or stop at Route 66 diners and general stores.",
                    "Rest & Time" to "Sleep at motels, camps, or your survival pack to restore full stamina and advance 6 hours.",
                    "Radio 104.7 MHz" to "Tap the top-right Radio tuner to cycle FM/AM stations or track the mysterious 104.7 MHz Dead Frequency north toward Redstone.",
                    "5 Interconnected Regions" to "Drive seamlessly from Hollow Creek → Route 66 → Dry Valley → Black Mountain Pass → Redstone."
                )
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 440.dp, max = 780.dp)
                .fillMaxWidth()
                .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, tint = GoldenSand)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SURVIVOR FIELD GUIDE", style = MaterialTheme.typography.headlineMedium, color = GoldenSand)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_tutorials_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close field guide", tint = WarmBone)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topics.forEachIndexed { idx, topic ->
                        val active = selectedTab == idx
                        OutlinedButton(
                            onClick = { selectedTab = idx },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) DesertAmber.copy(alpha = 0.24f) else NightAsphalt.copy(alpha = 0.45f),
                                contentColor = if (active) DesertAmber else WarmBone
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(topic.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(topic.title, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val current = topics[selectedTab]
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(current.bullets) { (heading, desc) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NightAsphalt.copy(alpha = 0.62f), RoundedCornerShape(10.dp))
                                .border(1.dp, WarmBone.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(heading, style = MaterialTheme.typography.titleMedium, color = DesertAmber)
                            Text(desc, style = MaterialTheme.typography.bodyMedium, color = WarmBone.copy(alpha = 0.9f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ConfirmNewJourneyDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.80f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 320.dp, max = 460.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("START A NEW JOURNEY?", style = MaterialTheme.typography.titleLarge, color = DesertAmber)
                Text(
                    text = "You already have a saved road trip. Starting a new trip will overwrite your current progress and vehicle upgrades.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmBone
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_new_journey_button")
                    ) {
                        Text("Start Fresh", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
