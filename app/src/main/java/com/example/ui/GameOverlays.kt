package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActiveEncounter
import com.example.data.CharacterId
import com.example.data.DashboardDecor
import com.example.data.EngineTier
import com.example.data.InteriorRoomState
import com.example.data.ItemCategory
import com.example.data.PaintColor
import com.example.data.RegionId
import com.example.data.SuspensionTier
import com.example.data.TireType
import com.example.data.WheelStyle
import com.example.engine3d.WorldTerrain
import com.example.ui.theme.CanyonSlate
import com.example.ui.theme.CharredRust
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.GoldenSand
import com.example.ui.theme.MutedDust
import com.example.ui.theme.NightAsphalt
import com.example.ui.theme.RadioPhosphor
import com.example.ui.theme.WarningRed
import com.example.ui.theme.WarmBone

@Composable
fun UnderHoodRepairOverlay(
    hud: GameHudState,
    onAction: (String) -> Unit,
    onToggleDoor: (String) -> Unit,
    onOpenCustomization: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val v = hud.vehicle
    val isRogerio = hud.activeCharacter == CharacterId.ROGERIO

    // Positioned on right half so the live 3D open engine bay remains visible on the left!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            color = NightAsphalt.copy(alpha = 0.92f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 340.dp, max = 440.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("1998 WAGON — MECHANICAL BAY", style = MaterialTheme.typography.titleLarge, color = DesertAmber)
                        Text(
                            text = if (isRogerio) "Mechanic: Rogério (+2x Repair Bonus)" else "Mechanic: Dante (Switch to Rogério for bonus)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isRogerio) RadioPhosphor else MutedDust
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close repair bench", tint = WarmBone)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Interactive Doors / Hood / Trunk Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DoorToggleChip("Hood", v.hoodOpen) { onToggleDoor("hood") }
                    DoorToggleChip("Trunk", v.trunkOpen) { onToggleDoor("trunk") }
                    DoorToggleChip("L Door", v.driverDoorOpen) { onToggleDoor("driver") }
                    DoorToggleChip("R Door", v.passengerDoorOpen) { onToggleDoor("passenger") }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    item {
                        ComponentStatusRow(
                            name = if (v.engineInstalled) "Engine (${v.engineTier.label})" else "V6 Engine Core (MISSING)",
                            value = v.engineHealth,
                            subtitle = "Temp: ${v.engineTemp.toInt()}°C • ${if (v.engineInstalled) "Installed" else "Find near Hangar"}",
                            actionLabel = "Tune Engine",
                            enabled = v.engineInstalled,
                            onAction = { onAction("repair_engine") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = if (v.radiatorInstalled) "Copper Radiator" else "Copper Radiator (MISSING)",
                            value = v.radiatorHealth,
                            subtitle = "Controls engine heat on hills",
                            actionLabel = "Flush/Seal",
                            enabled = v.radiatorInstalled,
                            onAction = { onAction("repair_radiator") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = if (v.batteryInstalled) "12V Battery & Alternator" else "12V Battery (MISSING)",
                            value = v.batteryCharge,
                            subtitle = if (v.alternatorInstalled) "Alternator charging active" else "Alternator not installed",
                            actionLabel = "Charge",
                            enabled = v.batteryInstalled,
                            onAction = { onAction("charge_battery") }
                        )
                    }
                    item {
                        val hasMissingTire = v.tireFlHealth <= 5f || v.tireRrHealth <= 5f
                        ComponentStatusRow(
                            name = if (hasMissingTire) "Wheels & Tires (MISSING)" else "Wheels & Tires (${v.tireType.label})",
                            value = v.averageTireHealth,
                            subtitle = "FL:${v.tireFlHealth.toInt()}% FR:${v.tireFrHealth.toInt()}% RL:${v.tireRlHealth.toInt()}% RR:${v.tireRrHealth.toInt()}%",
                            actionLabel = "Patch Tires",
                            enabled = !hasMissingTire,
                            onAction = { onAction("repair_tires") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = "Suspension, Brakes & Fuel Lines",
                            value = (v.suspensionHealth + v.brakeHealth) * 0.5f,
                            subtitle = "Susp ${v.suspensionHealth.toInt()}% • Brakes ${v.brakeHealth.toInt()}% • ${if (v.fuelLeakRate > 0f) "LEAKING" else "Sealed"}",
                            actionLabel = "Service",
                            enabled = true,
                            onAction = { onAction("repair_suspension") }
                        )
                    }
                    item {
                        val hasJerryCan = hud.inventory.any { it.category == ItemCategory.FUEL && it.quantity > 0 }
                        ComponentStatusRow(
                            name = "Fuel Tank",
                            value = v.fuelLevel,
                            subtitle = if (hasJerryCan) "20L Jerry Can available in pack" else "Refuel at Gas Pumps or scavenge can",
                            actionLabel = "Pour Can",
                            enabled = hasJerryCan,
                            onAction = { onAction("refuel_can") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenCustomization,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Customize", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (v.isDrivable) "Ready to Drive" else "Scavenge Parts", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DoorToggleChip(label: String, active: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (active) DesertAmber.copy(alpha = 0.25f) else Color.Transparent,
            contentColor = if (active) DesertAmber else WarmBone
        ),
        modifier = Modifier.height(48.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ComponentStatusRow(
    name: String,
    value: Float,
    subtitle: String,
    actionLabel: String,
    enabled: Boolean,
    onAction: () -> Unit
) {
    Surface(
        color = CanyonSlate,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium, color = WarmBone)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedDust)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (value / 100f).coerceIn(0f, 1f) },
                    color = when {
                        value <= 15f -> WarningRed
                        value < 55f -> GoldenSand
                        else -> RadioPhosphor
                    },
                    trackColor = CharredRust,
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                )
            }
            Button(
                onClick = onAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun CustomizationOverlay(
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val v = hud.vehicle
    val discount = if (hud.activeCharacter == CharacterId.ROGERIO) 0.75f else 1.0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            color = NightAsphalt.copy(alpha = 0.92f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 340.dp, max = 430.dp)
                .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("WAGON CUSTOMIZATION", style = MaterialTheme.typography.titleLarge, color = GoldenSand)
                        Text("Cash: $${hud.cash} ${if (discount < 1f) "(Rogério -25%)" else ""}", style = MaterialTheme.typography.labelSmall, color = RadioPhosphor)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close customization", tint = WarmBone)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    item {
                        Text("EXTERIOR PAINT ($40)", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaintColor.entries.take(3).forEach { paint ->
                                OutlinedButton(
                                    onClick = { viewModel.applyCustomization(paint = paint) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(4.dp)
                                ) {
                                    Text(paint.label.split(" ").last(), style = MaterialTheme.typography.labelSmall, color = Color(paint.hex or 0xFF000000))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaintColor.entries.drop(3).forEach { paint ->
                                OutlinedButton(
                                    onClick = { viewModel.applyCustomization(paint = paint) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(4.dp)
                                ) {
                                    Text(paint.label.split(" ").last(), style = MaterialTheme.typography.labelSmall, color = Color(paint.hex or 0xFF000000))
                                }
                            }
                        }
                    }

                    item {
                        Text("WHEELS & RIMS", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        WheelStyle.entries.forEach { style ->
                            UpgradeChoiceButton(
                                label = style.label,
                                selected = v.wheelStyle == style,
                                cost = (style.cost * discount).toInt(),
                                onClick = { viewModel.applyCustomization(wheels = style) }
                            )
                        }
                    }

                    item {
                        Text("TIRES & TRACTION", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        TireType.entries.forEach { tire ->
                            UpgradeChoiceButton(
                                label = tire.label,
                                selected = v.tireType == tire,
                                cost = (tire.cost * discount).toInt(),
                                onClick = { viewModel.applyCustomization(tires = tire) }
                            )
                        }
                    }

                    item {
                        Text("SUSPENSION KIT", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        SuspensionTier.entries.forEach { susp ->
                            UpgradeChoiceButton(
                                label = susp.label,
                                selected = v.suspensionTier == susp,
                                cost = (susp.cost * discount).toInt(),
                                onClick = { viewModel.applyCustomization(suspension = susp) }
                            )
                        }
                    }

                    item {
                        Text("ENGINE SWAP", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        EngineTier.entries.forEach { eng ->
                            UpgradeChoiceButton(
                                label = eng.label,
                                selected = v.engineTier == eng,
                                cost = (eng.cost * discount).toInt(),
                                onClick = { viewModel.applyCustomization(engine = eng) }
                            )
                        }
                    }

                    item {
                        Text("EXPEDITION GEAR (VISIBLE 3D)", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        UpgradeChoiceButton("Expedition Roof Rack + Spare + Fuel", v.roofRackInstalled, (110 * discount).toInt()) {
                            viewModel.applyCustomization(roofRack = true)
                        }
                        UpgradeChoiceButton("Roof Rally Light Bar", v.auxHeadlightsInstalled, (95 * discount).toInt()) {
                            viewModel.applyCustomization(auxLights = true)
                        }
                        UpgradeChoiceButton("Rear Heavy Cargo Organizer", v.storageCompartmentInstalled, (85 * discount).toInt()) {
                            viewModel.applyCustomization(storageBox = true)
                        }
                    }

                    item {
                        Text("DASHBOARD DECOR", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        DashboardDecor.entries.forEach { dec ->
                            UpgradeChoiceButton(
                                label = dec.label,
                                selected = v.dashboardDecor == dec,
                                cost = (dec.cost * discount).toInt(),
                                onClick = { viewModel.applyCustomization(decor = dec) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpgradeChoiceButton(label: String, selected: Boolean, cost: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = !selected,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) RadioPhosphor.copy(alpha = 0.18f) else CanyonSlate,
            contentColor = WarmBone
        ),
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).height(48.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = WarmBone)
            Text(
                text = if (selected) "EQUIPPED" else "$$cost",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) RadioPhosphor else GoldenSand
            )
        }
    }
}

@Composable
fun WorldMapAndJournalOverlay(
    hud: GameHudState,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                // Left: Topographic 5-Region Road Map Canvas
                Column(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
                    Text("1998 MOJAVE — REDSTONE HIGHWAY MAP", style = MaterialTheme.typography.titleLarge, color = DesertAmber)
                    Text("Region: ${hud.currentRegion.title} (${hud.currentRegion.mileMarker}) • Odometer: ${"%.1f".format(hud.odometerKm)} km", style = MaterialTheme.typography.labelSmall, color = MutedDust)
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF231D19), RoundedCornerShape(12.dp))
                            .border(1.dp, GoldenSand.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val zMin = WorldTerrain.WORLD_MIN_Z
                            val zMax = WorldTerrain.WORLD_MAX_Z

                            fun mapPt(wx: Float, wz: Float): Offset {
                                val nz = ((wz - zMin) / (zMax - zMin)).coerceIn(0f, 1f)
                                val nx = ((wx + 120f) / 240f).coerceIn(0f, 1f)
                                return Offset(nz * w, (1f - nx) * h)
                            }

                            // Draw region bands
                            RegionId.entries.forEachIndexed { idx, reg ->
                                val x0 = ((reg.zStart - zMin) / (zMax - zMin)).coerceIn(0f, 1f) * w
                                val x1 = ((reg.zEnd - zMin) / (zMax - zMin)).coerceIn(0f, 1f) * w
                                drawRect(
                                    color = if (idx % 2 == 0) Color(0x14F28C28) else Color(0x1066E29D),
                                    topLeft = Offset(x0, 0f),
                                    size = androidx.compose.ui.geometry.Size(x1 - x0, h)
                                )
                            }

                            // Draw winding highway path
                            val roadPath = Path()
                            var z = zMin
                            var first = true
                            while (z <= zMax) {
                                val p = mapPt(WorldTerrain.roadCenterX(z), z)
                                if (first) { roadPath.moveTo(p.x, p.y); first = false } else roadPath.lineTo(p.x, p.y)
                                z += 25f
                            }
                            drawPath(roadPath, color = DesertAmber, style = Stroke(width = 6f))

                            // Draw Vehicle marker
                            val carPt = mapPt(hud.vehicle.x, hud.vehicle.z)
                            drawCircle(color = GoldenSand, radius = 11f, center = carPt)

                            // Draw Active Player marker
                            val active = if (hud.activeCharacter == CharacterId.DANTE) hud.dante else hud.rogerio
                            val pPt = mapPt(active.x, active.z)
                            drawCircle(color = RadioPhosphor, radius = 7f, center = pPt)
                        }

                        // Region Labels overlay along bottom
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RegionId.entries.forEach { reg ->
                                Text(
                                    text = reg.title.split(" ").take(2).joinToString(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reg == hud.currentRegion) RadioPhosphor else MutedDust
                                )
                            }
                        }
                    }
                }

                // Right: Mission Log & Radio Intelligence
                Column(modifier = Modifier.weight(0.8f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("MISSION LOG", style = MaterialTheme.typography.titleLarge, color = WarmBone)
                            IconButton(onClick = onClose) {
                                Icon(Icons.Default.Close, contentDescription = "Close map", tint = WarmBone)
                            }
                        }
                        Text(hud.objectiveText, style = MaterialTheme.typography.bodyLarge, color = GoldenSand)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("STATION WAGON CHECKLIST", style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        val v = hud.vehicle
                        Text(
                            text = "• Engine: ${if (v.engineInstalled) "${v.engineHealth.toInt()}%" else "MISSING"}\n" +
                                "• Radiator: ${if (v.radiatorInstalled) "${v.radiatorHealth.toInt()}%" else "MISSING"}\n" +
                                "• Battery: ${if (v.batteryInstalled) "${v.batteryCharge.toInt()}%" else "MISSING"}\n" +
                                "• Tires: FL ${v.tireFlHealth.toInt()}% / RR ${v.tireRrHealth.toInt()}%\n" +
                                "• Fuel: ${v.fuelLevel.toInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmBone
                        )
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Return to Road Trip", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EncounterDialogOverlay(
    encounter: ActiveEncounter,
    onChoice: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.65f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = CanyonSlate.copy(alpha = 0.96f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(encounter.title, style = MaterialTheme.typography.titleLarge, color = DesertAmber)
                    Text(encounter.region.title, style = MaterialTheme.typography.labelSmall, color = RadioPhosphor)
                }

                encounter.lines.forEach { line ->
                    val nameColor = when (line.speakerId) {
                        CharacterId.DANTE -> GoldenSand
                        CharacterId.ROGERIO -> RadioPhosphor
                        null -> Color(0xFF81D4FA)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NightAsphalt.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text("${line.speaker.uppercase()} (${line.expression.name})", style = MaterialTheme.typography.labelSmall, color = nameColor)
                        Text(line.text, style = MaterialTheme.typography.bodyLarge, color = WarmBone)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = if (encounter.choices.isNotEmpty()) onChoice else onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(encounter.choices.firstOrNull()?.label ?: "Continue", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InteriorRoomOverlay(
    interior: InteriorRoomState,
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val discount = if (hud.activeCharacter == CharacterId.ROGERIO) 0.75f else 1.0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.85f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 780.dp)
                .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(interior.buildingName.uppercase(), style = MaterialTheme.typography.headlineMedium, color = GoldenSand)
                        Text("${interior.region.title} • Cash: $${hud.cash}", style = MaterialTheme.typography.labelLarge, color = RadioPhosphor)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Exit building", tint = WarmBone)
                    }
                }

                Text(interior.description, style = MaterialTheme.typography.bodyMedium, color = MutedDust)

                Surface(color = NightAsphalt.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(interior.npcName, style = MaterialTheme.typography.labelLarge, color = DesertAmber)
                        Text(interior.npcGreeting, style = MaterialTheme.typography.bodyLarge, color = WarmBone)
                        interior.mysteryClue?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("RUMOR: $it", style = MaterialTheme.typography.labelSmall, color = RadioPhosphor)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (interior.canBuySupplies) {
                        val jerkyCost = (14 * discount).toInt()
                        val waterCost = (10 * discount).toInt()
                        val kitCost = (45 * discount).toInt()
                        val fuelCost = (32 * discount).toInt()

                        Button(
                            onClick = { viewModel.buySupply("food_jerky", "Diner Meal / Jerky", ItemCategory.FOOD, 14) },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Meal $$jerkyCost", style = MaterialTheme.typography.labelLarge) }

                        Button(
                            onClick = { viewModel.buySupply("water_canteen", "Canteen Refill", ItemCategory.WATER, 10) },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Water $$waterCost", style = MaterialTheme.typography.labelLarge) }

                        Button(
                            onClick = { viewModel.buySupply("part_kit", "Mechanic Tool Roll", ItemCategory.TOOL, 45) },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Tool Kit $$kitCost", style = MaterialTheme.typography.labelLarge) }

                        Button(
                            onClick = { viewModel.buySupply("part_fuel", "20L Jerry Can", ItemCategory.FUEL, 32) },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Fuel Can $$fuelCost", style = MaterialTheme.typography.labelLarge) }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (interior.canRepairOrTune) {
                        Button(
                            onClick = { viewModel.openCustomization() },
                            colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Garage Tuning", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (interior.canRest) {
                        OutlinedButton(
                            onClick = { viewModel.restAndSleep(6f) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Rest & Sleep (6h)") }
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Step Outside") }
                }
            }
        }
    }
}

@Composable
fun SurvivalPackOverlay(
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.8f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 380.dp, max = 560.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SURVIVAL & SUPPLIES", style = MaterialTheme.typography.titleLarge, color = DesertAmber)
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close pack", tint = WarmBone)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.consumeItem(ItemCategory.FOOD) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Eat Food")
                    }
                    Button(
                        onClick = { viewModel.consumeItem(ItemCategory.WATER) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drink Water")
                    }
                    OutlinedButton(
                        onClick = { viewModel.restAndSleep(6f) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Sleep 6h")
                    }
                }

                hud.inventory.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NightAsphalt.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.name} (x${item.quantity})", style = MaterialTheme.typography.bodyLarge, color = WarmBone)
                        Text(item.category.name, style = MaterialTheme.typography.labelSmall, color = GoldenSand)
                    }
                }
            }
        }
    }
}

@Composable
fun PauseMenuOverlay(
    onSave: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorials: () -> Unit,
    onResume: () -> Unit,
    onExitToTitle: () -> Unit,
    onSignOut: (() -> Unit)?
) {
    BackHandler(onBack = onResume)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.82f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 340.dp, max = 440.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DEAD FREQUENCY — PAUSED", style = MaterialTheme.typography.headlineMedium, color = DesertAmber)
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Resume Road Trip", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { onSave(); onResume() },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Progress")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenTutorials,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tutorials")
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Settings")
                    }
                }
                OutlinedButton(
                    onClick = onExitToTitle,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Main Menu")
                }
                if (onSignOut != null) {
                    OutlinedButton(
                        onClick = {
                            onSave()
                            onSignOut()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}
