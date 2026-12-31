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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Language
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.GameLanguage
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
    strings: AppStrings,
    settings: GameSettings,
    onUpdate: ((GameSettings) -> GameSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate.copy(alpha = 0.96f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 520.dp, max = 820.dp)
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(DesertAmber.copy(alpha = 0.65f), RadioPhosphor.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = DesertAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = DesertAmber
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_settings_button")) {
                        Icon(Icons.Default.Close, contentDescription = strings.saveBack, tint = WarmBone, modifier = Modifier.size(18.dp))
                    }
                }

                // 2-Column Compact Grid (No scrolling required in standard landscape!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Column: Language, 3D Quality & Day/Night
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSectionCard(title = strings.secLanguage, accent = RadioPhosphor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GameLanguage.entries.forEach { lang ->
                                    val selected = settings.language == lang
                                    OutlinedButton(
                                        onClick = { onUpdate { it.copy(language = lang) } },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) RadioPhosphor.copy(alpha = 0.22f) else NightAsphalt.copy(alpha = 0.4f),
                                            contentColor = if (selected) RadioPhosphor else WarmBone
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("lang_${lang.code}_button")
                                    ) {
                                        Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = lang.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        CompactSectionCard(title = strings.secGraphics, accent = DesertAmber) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GraphicsQuality.entries.forEach { tier ->
                                    val selected = settings.graphicsQuality == tier
                                    OutlinedButton(
                                        onClick = { onUpdate { it.copy(graphicsQuality = tier) } },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) DesertAmber.copy(alpha = 0.24f) else NightAsphalt.copy(alpha = 0.4f),
                                            contentColor = if (selected) DesertAmber else WarmBone
                                        ),
                                        contentPadding = PaddingValues(horizontal = 6.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text(
                                            text = strings.graphicsLabels[tier] ?: tier.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        CompactSectionCard(title = strings.timeCycleLabel, accent = GoldenSand) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TimeCycleSpeed.entries.forEach { spd ->
                                    val selected = settings.timeCycleSpeed == spd
                                    OutlinedButton(
                                        onClick = { onUpdate { it.copy(timeCycleSpeed = spd) } },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) GoldenSand.copy(alpha = 0.22f) else NightAsphalt.copy(alpha = 0.4f),
                                            contentColor = if (selected) GoldenSand else WarmBone
                                        ),
                                        contentPadding = PaddingValues(horizontal = 6.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text(
                                            text = strings.timeSpeedLabels[spd] ?: spd.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right Column: Camera & Driving Controls + Toggles
                    Column(
                        modifier = Modifier.weight(1.08f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSectionCard(title = strings.secControls, accent = GoldenSand) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${strings.cameraSensLabel}: ${"%.1f".format(settings.cameraSensitivity)}x",
                                    fontSize = 11.sp,
                                    color = WarmBone
                                )
                                Slider(
                                    value = settings.cameraSensitivity,
                                    onValueChange = { value -> onUpdate { it.copy(cameraSensitivity = value) } },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(thumbColor = DesertAmber, activeTrackColor = DesertAmber),
                                    modifier = Modifier.height(28.dp)
                                )
                                Text(
                                    text = "${strings.steerSensLabel}: ${"%.1f".format(settings.steeringSensitivity)}x",
                                    fontSize = 11.sp,
                                    color = WarmBone
                                )
                                Slider(
                                    value = settings.steeringSensitivity,
                                    onValueChange = { value -> onUpdate { it.copy(steeringSensitivity = value) } },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(thumbColor = GoldenSand, activeTrackColor = GoldenSand),
                                    modifier = Modifier.height(28.dp)
                                )
                            }
                        }

                        CompactSectionCard(title = strings.secWorldHud, accent = RadioPhosphor) {
                            CompactSwitchRow(
                                label = strings.fpDrivingLabel,
                                checked = settings.firstPersonDriving,
                                accent = DesertAmber,
                                onCheckedChange = { checked -> onUpdate { it.copy(firstPersonDriving = checked) } }
                            )
                            CompactSwitchRow(
                                label = strings.invertCameraLabel,
                                checked = settings.invertCameraOrbit,
                                accent = GoldenSand,
                                onCheckedChange = { checked -> onUpdate { it.copy(invertCameraOrbit = checked) } }
                            )
                            CompactSwitchRow(
                                label = strings.radioTickerLabel,
                                checked = settings.showRadioTicker,
                                accent = RadioPhosphor,
                                onCheckedChange = { checked -> onUpdate { it.copy(showRadioTicker = checked) } }
                            )
                        }
                    }
                }

                // Bottom Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetDefaults,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.resetDefaults, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1.3f).height(48.dp)
                    ) {
                        Text(strings.saveBack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NightAsphalt.copy(alpha = 0.68f), RoundedCornerShape(10.dp))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = accent
        )
        content()
    }
}

@Composable
private fun CompactSwitchRow(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = WarmBone,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NightAsphalt, checkedTrackColor = accent)
        )
    }
}

@Composable
fun TutorialsOverlay(
    strings: AppStrings,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabIcons = remember {
        listOf(
            Icons.Default.Gamepad,
            Icons.Default.Build,
            Icons.Default.DirectionsCar,
            Icons.Default.Radio
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate.copy(alpha = 0.96f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 500.dp, max = 760.dp)
                .fillMaxWidth()
                .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = GoldenSand, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.guideTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = GoldenSand
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_tutorials_button")) {
                        Icon(Icons.Default.Close, contentDescription = strings.gotIt, tint = WarmBone, modifier = Modifier.size(18.dp))
                    }
                }

                // Compact Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    strings.guideTabs.forEachIndexed { idx, tabTitle ->
                        val active = selectedTab == idx
                        OutlinedButton(
                            onClick = { selectedTab = idx },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) DesertAmber.copy(alpha = 0.24f) else NightAsphalt.copy(alpha = 0.45f),
                                contentColor = if (active) DesertAmber else WarmBone
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(tabIcons[idx.coerceAtMost(tabIcons.lastIndex)], contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tabTitle, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                // Compact 3 Cards (fits cleanly without scrolling!)
                val bullets = strings.guideContent[selectedTab.coerceIn(0, strings.guideContent.lastIndex)]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    bullets.forEach { (heading, desc) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NightAsphalt.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .border(1.dp, WarmBone.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(heading, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                            Text(desc, fontSize = 11.sp, lineHeight = 14.sp, color = WarmBone.copy(alpha = 0.90f))
                        }
                    }
                }

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(strings.gotIt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ConfirmNewJourneyDialog(
    strings: AppStrings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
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
                .widthIn(min = 320.dp, max = 440.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.confirmNewTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                Text(
                    text = strings.confirmNewBody,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = WarmBone.copy(alpha = 0.9f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(strings.cancel, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_new_journey_button")
                    ) {
                        Text(strings.startFresh, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
