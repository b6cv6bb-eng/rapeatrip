package com.example.ui

import android.opengl.GLSurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.data.ActiveOverlay
import com.example.data.TurnSignal
import com.example.engine3d.GameRenderer
import com.example.ui.theme.CharredRust
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.GoldenSand
import com.example.ui.theme.MutedDust
import com.example.ui.theme.NightAsphalt
import com.example.ui.theme.RadioPhosphor
import com.example.ui.theme.WarningRed
import com.example.ui.theme.WarmBone
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun GameScreen(
    hud: GameHudState,
    viewModel: GameViewModel,
    onSignOut: (() -> Unit)?
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }
    val settings by viewModel.settingsState.collectAsState()
    var showPauseSettings by remember { mutableStateOf(false) }
    var showPauseTutorials by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewRef?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glViewRef?.onPause()
        }
    }

    val activeCharState = if (hud.activeCharacter == com.example.data.CharacterId.DANTE) hud.dante else hud.rogerio
    val isDriving = activeCharState.insideVehicle

    Box(modifier = Modifier.fillMaxSize()) {
        // Live 3D OpenGL ES 3.0 Open World Viewport
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(3)
                    preserveEGLContextOnPause = true
                    val renderer = GameRenderer(
                        snapshotProvider = { viewModel.getRenderSnapshot() },
                        onStepSimulation = { dt -> viewModel.stepSimulation(dt) }
                    )
                    setRenderer(renderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef = this
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(settings.cameraSensitivity, settings.invertCameraOrbit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val sign = if (settings.invertCameraOrbit) 1f else -1f
                        viewModel.addCameraOrbit(dragAmount.x * 0.0045f * settings.cameraSensitivity * sign)
                    }
                }
        )

        // Landscape HUD Overlay (Safe-drawing padded so notches/gestures never clip!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // 1. TOP INSTRUMENTATION BAR
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Region, Time & Cash
                Surface(
                    color = NightAsphalt.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(1.dp, DesertAmber.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(hud.currentRegion.title.uppercase(), style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                            Text(
                                text = "${hud.currentRegion.mileMarker} • ${formatClock(hud.timeOfDayHours)} • $${hud.cash}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmBone
                            )
                        }
                    }
                }

                // Active Character Switcher + Survival Micro-Bars
                Surface(
                    onClick = { viewModel.switchCharacter() },
                    color = NightAsphalt.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .testTag("switch_character_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Switch character", tint = GoldenSand, modifier = Modifier.size(20.dp))
                        Column {
                            Text("${hud.activeCharacter.displayName.uppercase()} (${hud.activeCharacter.age}) • SWAP", style = MaterialTheme.typography.labelLarge, color = WarmBone)
                            Text(
                                text = "Food ${activeCharState.hunger.toInt()}% • Water ${activeCharState.thirst.toInt()}% • Stam ${activeCharState.stamina.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedDust
                            )
                        }
                    }
                }

                // Radio Frequency Strip + Quick Action Icons (48dp touch targets)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val channel = hud.radioChannels.getOrElse(hud.activeRadioIndex) { hud.radioChannels.first() }
                    Surface(
                        onClick = { viewModel.tuneRadio((hud.activeRadioIndex + 1) % hud.radioChannels.size) },
                        color = NightAsphalt.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .border(1.dp, RadioPhosphor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .testTag("radio_tuner_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Radio, contentDescription = "Tune radio", tint = RadioPhosphor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("${channel.frequency} • ${channel.stationName}", style = MaterialTheme.typography.labelSmall, color = RadioPhosphor)
                                Text(channel.signalQuality, style = MaterialTheme.typography.labelSmall, color = MutedDust)
                            }
                        }
                    }

                    Surface(color = NightAsphalt.copy(alpha = 0.78f), shape = RoundedCornerShape(10.dp)) {
                        Row {
                            IconButton(onClick = { viewModel.openOverlay(ActiveOverlay.MAP_JOURNAL) }, modifier = Modifier.testTag("map_button")) {
                                Icon(Icons.Default.Map, contentDescription = "Open map and journal", tint = WarmBone)
                            }
                            IconButton(onClick = { viewModel.openOverlay(ActiveOverlay.INVENTORY_SURVIVAL) }, modifier = Modifier.testTag("pack_button")) {
                                Icon(Icons.Default.Backpack, contentDescription = "Open survival pack", tint = WarmBone)
                            }
                            IconButton(onClick = { viewModel.openOverlay(ActiveOverlay.PAUSE_MENU) }, modifier = Modifier.testTag("pause_button")) {
                                Icon(Icons.Default.Pause, contentDescription = "Pause game", tint = WarmBone)
                            }
                        }
                    }
                }
            }

            // Objective & Live Radio Broadcast Ticker (Subtle, top-left below bar)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 54.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = NightAsphalt.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = hud.objectiveText,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldenSand,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (hud.radioOn && settings.showRadioTicker) {
                    val ch = hud.radioChannels.getOrElse(hud.activeRadioIndex) { hud.radioChannels.first() }
                    Text(
                        text = "${ch.frequency}: ${ch.currentBroadcast}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadioPhosphor.copy(alpha = 0.9f),
                        modifier = Modifier
                            .background(NightAsphalt.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Status Toast
            AnimatedVisibility(
                visible = hud.statusToast != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
            ) {
                Surface(
                    color = DesertAmber,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = hud.statusToast.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = NightAsphalt,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // 2. BOTTOM-LEFT: VIRTUAL ANALOG JOYSTICK / STEERING PAD
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VirtualJoystick(
                    label = if (isDriving) "STEER" else "MOVE",
                    onMove = { x, y -> viewModel.setJoystick(x, y) }
                )

                if (!isDriving) {
                    OutlinedButton(
                        onClick = { viewModel.toggleSprint() },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (hud.isSprinting) DesertAmber.copy(alpha = 0.35f) else NightAsphalt.copy(alpha = 0.72f),
                            contentColor = if (hud.isSprinting) DesertAmber else WarmBone
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.DirectionsRun, contentDescription = "Toggle sprint", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (hud.isSprinting) "RUN" else "WALK", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    // Turn signals & Headlights quick strip
                    Surface(
                        color = NightAsphalt.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.cycleTurnSignal(TurnSignal.LEFT) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("◀", color = if (hud.vehicle.turnSignal == TurnSignal.LEFT) DesertAmber else WarmBone)
                            }
                            IconButton(onClick = { viewModel.toggleHeadlights() }) {
                                Icon(
                                    Icons.Default.Highlight,
                                    contentDescription = "Toggle headlights",
                                    tint = if (hud.vehicle.headlightsOn) GoldenSand else MutedDust
                                )
                            }
                            OutlinedButton(
                                onClick = { viewModel.cycleTurnSignal(TurnSignal.RIGHT) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("▶", color = if (hud.vehicle.turnSignal == TurnSignal.RIGHT) DesertAmber else WarmBone)
                            }
                        }
                    }
                }
            }

            // 3. BOTTOM-CENTER: 1998 VEHICLE DASHBOARD CLUSTER (Visible when driving!)
            if (isDriving) {
                val v = hud.vehicle
                val mph = (abs(v.speed) * 2.237f).toInt()
                Surface(
                    color = NightAsphalt.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$mph MPH", style = MaterialTheme.typography.titleLarge, color = WarmBone)
                            Text("GEAR ${v.gear.label} • ${v.rpm.toInt()} RPM", style = MaterialTheme.typography.labelSmall, color = RadioPhosphor)
                        }
                        Column {
                            Text(
                                text = "FUEL ${v.fuelLevel.toInt()}% • BAT ${v.batteryCharge.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (v.fuelLevel < 15f) WarningRed else GoldenSand
                            )
                            Text(
                                text = "TEMP ${v.engineTemp.toInt()}°C • COND ${v.overallCondition}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (v.engineTemp > 104f) WarningRed else MutedDust
                            )
                        }
                    }
                }
            }

            // 4. BOTTOM-RIGHT: CONTEXTUAL ACTION PAD OR DRIVING PEDALS
            if (isDriving) {
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.End) {
                        OutlinedButton(
                            onClick = { viewModel.cycleCameraMode() },
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = NightAsphalt.copy(alpha = 0.78f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Switch camera", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(hud.cameraMode.label, style = MaterialTheme.typography.labelSmall, color = WarmBone)
                        }
                        Button(
                            onClick = { viewModel.toggleEnterExitVehicle() },
                            colors = ButtonDefaults.buttonColors(containerColor = CharredRust, contentColor = WarmBone),
                            modifier = Modifier.height(48.dp).testTag("exit_car_button")
                        ) {
                            Text("EXIT WAGON", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Brake / Reverse Pedal
                    PedalButton(
                        label = "BRAKE\nREV",
                        pressed = hud.brakePressed,
                        accent = WarningRed,
                        modifier = Modifier.size(width = 76.dp, height = 96.dp).testTag("brake_pedal"),
                        onPressChange = { viewModel.setBrakePressed(it) }
                    )

                    // Gas Pedal
                    PedalButton(
                        label = "GAS",
                        pressed = hud.gasPressed,
                        accent = RadioPhosphor,
                        modifier = Modifier.size(width = 84.dp, height = 114.dp).testTag("gas_pedal"),
                        onPressChange = { viewModel.setGasPressed(it) }
                    )
                }
            } else {
                // On-foot Action Cluster
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeCharState.carryingPart != null) {
                        Surface(
                            color = RadioPhosphor,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Carrying: ${activeCharState.carryingPart.displayName} (Walk to Wagon)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NightAsphalt,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.talkToPartner() },
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = NightAsphalt.copy(alpha = 0.78f)),
                            modifier = Modifier.height(48.dp).testTag("talk_button")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Talk to partner", tint = GoldenSand, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Talk", color = WarmBone, style = MaterialTheme.typography.labelLarge)
                        }

                        if (hud.isNearVehicle) {
                            OutlinedButton(
                                onClick = { viewModel.openUnderHoodRepair() },
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = NightAsphalt.copy(alpha = 0.82f)),
                                modifier = Modifier.height(48.dp).testTag("inspect_car_button")
                            ) {
                                Icon(Icons.Default.Build, contentDescription = "Inspect hood", tint = DesertAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hood / Repair", color = WarmBone, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hud.canEnterVehicle) {
                            Button(
                                onClick = { viewModel.toggleEnterExitVehicle() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldenSand, contentColor = NightAsphalt),
                                modifier = Modifier.height(52.dp).testTag("enter_car_button")
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (activeCharState.carryingPart != null) "INSTALL PART"
                                    else if (hud.vehicle.isDrivable) "DRIVE WAGON" else "REBUILD",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        val promptLabel = when {
                            activeCharState.carryingPart != null && hud.isNearVehicle -> "Install Part"
                            hud.nearbyInteractable != null -> hud.nearbyInteractable.title
                            else -> "Interact"
                        }
                        Button(
                            onClick = { viewModel.interactWithNearest() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hud.nearbyInteractable != null) RadioPhosphor else DesertAmber,
                                contentColor = NightAsphalt
                            ),
                            modifier = Modifier.height(52.dp).testTag("interact_button")
                        ) {
                            Icon(Icons.Default.TouchApp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(promptLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 5. MODAL OVERLAYS
        when (hud.activeOverlay) {
            ActiveOverlay.UNDER_HOOD_REPAIR -> UnderHoodRepairOverlay(
                hud = hud,
                onAction = { viewModel.installFromInventoryOrRepair(it) },
                onToggleDoor = { viewModel.toggleDoor(it) },
                onOpenCustomization = { viewModel.openCustomization() },
                onClose = { viewModel.closeOverlay() }
            )
            ActiveOverlay.CUSTOMIZATION -> CustomizationOverlay(
                hud = hud,
                viewModel = viewModel,
                onClose = { viewModel.closeOverlay() }
            )
            ActiveOverlay.MAP_JOURNAL -> WorldMapAndJournalOverlay(
                hud = hud,
                onClose = { viewModel.closeOverlay() }
            )
            ActiveOverlay.ENCOUNTER_DIALOG -> hud.activeEncounter?.let { enc ->
                EncounterDialogOverlay(
                    encounter = enc,
                    onChoice = {
                        val first = enc.choices.firstOrNull()
                        if (first != null) viewModel.selectEncounterChoice(first) else viewModel.closeOverlay()
                    },
                    onClose = { viewModel.closeOverlay() }
                )
            }
            ActiveOverlay.INTERIOR_VIEW -> hud.activeInterior?.let { room ->
                InteriorRoomOverlay(
                    interior = room,
                    hud = hud,
                    viewModel = viewModel,
                    onClose = { viewModel.closeOverlay() }
                )
            }
            ActiveOverlay.INVENTORY_SURVIVAL -> SurvivalPackOverlay(
                hud = hud,
                viewModel = viewModel,
                onClose = { viewModel.closeOverlay() }
            )
            ActiveOverlay.PAUSE_MENU -> PauseMenuOverlay(
                onSave = { viewModel.saveNow() },
                onOpenSettings = { showPauseSettings = true },
                onOpenTutorials = { showPauseTutorials = true },
                onResume = { viewModel.closeOverlay() },
                onExitToTitle = { viewModel.returnToTitle() },
                onSignOut = onSignOut
            )
            ActiveOverlay.NONE, ActiveOverlay.SHOP_WORKSHOP -> {}
        }

        if (showPauseSettings) {
            SettingsOverlay(
                settings = settings,
                onUpdate = { viewModel.updateSettings(it) },
                onResetDefaults = { viewModel.resetSettings() },
                onClose = { showPauseSettings = false }
            )
        }

        if (showPauseTutorials) {
            TutorialsOverlay(onClose = { showPauseTutorials = false })
        }
    }
}

@Composable
private fun VirtualJoystick(
    label: String,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 88f

    Box(
        modifier = Modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(NightAsphalt.copy(alpha = 0.58f))
            .border(1.5.dp, DesertAmber.copy(alpha = 0.5f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val len = hypot(next.x, next.y)
                        val clamped = if (len > maxRadiusPx) next * (maxRadiusPx / len) else next
                        knobOffset = clamped
                        onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            drawCircle(color = WarmBone.copy(alpha = 0.14f), radius = size.minDimension * 0.34f, center = c)
            drawCircle(color = DesertAmber.copy(alpha = 0.90f), radius = 24.dp.toPx(), center = c + knobOffset)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NightAsphalt,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PedalButton(
    label: String,
    pressed: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onPressChange: (Boolean) -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (pressed) accent.copy(alpha = 0.85f) else NightAsphalt.copy(alpha = 0.80f))
            .border(2.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPressChange(true)
                        tryAwaitRelease()
                        onPressChange(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (pressed) NightAsphalt else WarmBone
        )
    }
}

private fun formatClock(hours: Float): String {
    val totalMins = ((hours % 24f) * 60f).toInt().coerceIn(0, 1439)
    val h = totalMins / 60
    val m = totalMins % 60
    return "%02d:%02d".format(h, m)
}
