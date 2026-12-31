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
import androidx.compose.ui.unit.sp
import com.example.data.ActiveEncounter
import com.example.data.AppStrings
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
    strings: AppStrings,
    hud: GameHudState,
    onAction: (String) -> Unit,
    onToggleDoor: (String) -> Unit,
    onOpenCustomization: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val isPt = strings.continueBtn == "Continuar"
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
                        Text(strings.repairBenchTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        Text(
                            text = if (isPt) {
                                if (isRogerio) "Mecânico: Rogério (Bônus 2x Reparo)" else "Mecânico: Dante (Troque p/ Rogério)"
                            } else {
                                if (isRogerio) "Mechanic: Rogério (2x Repair Bonus)" else "Mechanic: Dante (Swap for Rogério)"
                            },
                            fontSize = 10.sp,
                            color = if (isRogerio) RadioPhosphor else MutedDust
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = strings.continueBtn, tint = WarmBone)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DoorToggleChip(if (isPt) "Capô" else "Hood", v.hoodOpen) { onToggleDoor("hood") }
                    DoorToggleChip(if (isPt) "Mala" else "Trunk", v.trunkOpen) { onToggleDoor("trunk") }
                    DoorToggleChip(if (isPt) "Porta E" else "L Door", v.driverDoorOpen) { onToggleDoor("driver") }
                    DoorToggleChip(if (isPt) "Porta D" else "R Door", v.passengerDoorOpen) { onToggleDoor("passenger") }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    item {
                        ComponentStatusRow(
                            name = if (v.engineInstalled) "${if (isPt) "Motor" else "Engine"} (${v.engineTier.label})" else if (isPt) "Motor V6 (FALTANDO)" else "V6 Engine Core (MISSING)",
                            value = v.engineHealth,
                            subtitle = "Temp: ${v.engineTemp.toInt()}°C • ${if (v.engineInstalled) (if (isPt) "Instalado" else "Installed") else (if (isPt) "Busque perto do Hangar" else "Find near Hangar")}",
                            actionLabel = if (isPt) "Ajustar" else "Tune",
                            enabled = v.engineInstalled,
                            onAction = { onAction("repair_engine") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = if (v.radiatorInstalled) (if (isPt) "Radiador de Cobre" else "Copper Radiator") else (if (isPt) "Radiador (FALTANDO)" else "Radiator (MISSING)"),
                            value = v.radiatorHealth,
                            subtitle = if (isPt) "Controla o calor em subidas" else "Controls engine heat on hills",
                            actionLabel = if (isPt) "Selar" else "Flush",
                            enabled = v.radiatorInstalled,
                            onAction = { onAction("repair_radiator") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = if (v.batteryInstalled) (if (isPt) "Bateria 12V" else "12V Battery") else (if (isPt) "Bateria 12V (FALTANDO)" else "12V Battery (MISSING)"),
                            value = v.batteryCharge,
                            subtitle = if (v.alternatorInstalled) (if (isPt) "Alternador carregando" else "Alternator active") else (if (isPt) "Sem alternador" else "No alternator"),
                            actionLabel = if (isPt) "Carregar" else "Charge",
                            enabled = v.batteryInstalled,
                            onAction = { onAction("charge_battery") }
                        )
                    }
                    item {
                        val hasMissingTire = v.tireFlHealth <= 5f || v.tireRrHealth <= 5f
                        ComponentStatusRow(
                            name = if (hasMissingTire) (if (isPt) "Rodas e Pneus (FALTANDO)" else "Wheels & Tires (MISSING)") else "${if (isPt) "Pneus" else "Tires"} (${v.tireType.label})",
                            value = v.averageTireHealth,
                            subtitle = "DE:${v.tireFlHealth.toInt()}% DD:${v.tireFrHealth.toInt()}% TE:${v.tireRlHealth.toInt()}% TD:${v.tireRrHealth.toInt()}%",
                            actionLabel = if (isPt) "Calibrar" else "Patch",
                            enabled = !hasMissingTire,
                            onAction = { onAction("repair_tires") }
                        )
                    }
                    item {
                        ComponentStatusRow(
                            name = if (isPt) "Suspensão e Freios" else "Suspension & Brakes",
                            value = (v.suspensionHealth + v.brakeHealth) * 0.5f,
                            subtitle = "Susp ${v.suspensionHealth.toInt()}% • ${if (isPt) "Freio" else "Brakes"} ${v.brakeHealth.toInt()}%",
                            actionLabel = if (isPt) "Revisar" else "Service",
                            enabled = true,
                            onAction = { onAction("repair_suspension") }
                        )
                    }
                    item {
                        val hasJerryCan = hud.inventory.any { it.category == ItemCategory.FUEL && it.quantity > 0 }
                        ComponentStatusRow(
                            name = if (isPt) "Tanque de Combustível" else "Fuel Tank",
                            value = v.fuelLevel,
                            subtitle = if (hasJerryCan) (if (isPt) "Galão 20L na mochila" else "20L Jerry Can in pack") else (if (isPt) "Abasteça em postos" else "Refuel at Gas Pumps"),
                            actionLabel = if (isPt) "Abastecer" else "Pour",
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
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.customizeBtn, fontSize = 11.sp)
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (v.isDrivable) strings.readyToDrive else strings.scavengeParts, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
    strings: AppStrings,
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val isPt = strings.continueBtn == "Continuar"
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
                        Text(if (isPt) "CUSTOMIZAÇÃO DA PERUA" else "WAGON CUSTOMIZATION", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldenSand)
                        Text("${if (isPt) "Dinheiro" else "Cash"}: $${hud.cash} ${if (discount < 1f) "(Rogério -25%)" else ""}", fontSize = 10.sp, color = RadioPhosphor)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = strings.continueBtn, tint = WarmBone)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    item {
                        Text(if (isPt) "PINTURA ($40)" else "EXTERIOR PAINT ($40)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaintColor.entries.take(3).forEach { paint ->
                                OutlinedButton(
                                    onClick = { viewModel.applyCustomization(paint = paint) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(4.dp)
                                ) {
                                    Text(paint.label.split(" ").last(), fontSize = 10.sp, color = Color(paint.hex or 0xFF000000))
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
                                    Text(paint.label.split(" ").last(), fontSize = 10.sp, color = Color(paint.hex or 0xFF000000))
                                }
                            }
                        }
                    }

                    item {
                        Text(if (isPt) "RODAS" else "WHEELS & RIMS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        WheelStyle.entries.forEach { style ->
                            UpgradeChoiceButton(
                                label = style.label,
                                selected = v.wheelStyle == style,
                                cost = (style.cost * discount).toInt(),
                                isPt = isPt,
                                onClick = { viewModel.applyCustomization(wheels = style) }
                            )
                        }
                    }

                    item {
                        Text(if (isPt) "PNEUS E TRAÇÃO" else "TIRES & TRACTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        TireType.entries.forEach { tire ->
                            UpgradeChoiceButton(
                                label = tire.label,
                                selected = v.tireType == tire,
                                cost = (tire.cost * discount).toInt(),
                                isPt = isPt,
                                onClick = { viewModel.applyCustomization(tires = tire) }
                            )
                        }
                    }

                    item {
                        Text(if (isPt) "SUSPENSÃO" else "SUSPENSION KIT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        SuspensionTier.entries.forEach { susp ->
                            UpgradeChoiceButton(
                                label = susp.label,
                                selected = v.suspensionTier == susp,
                                cost = (susp.cost * discount).toInt(),
                                isPt = isPt,
                                onClick = { viewModel.applyCustomization(suspension = susp) }
                            )
                        }
                    }

                    item {
                        Text(if (isPt) "MOTOR" else "ENGINE SWAP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        EngineTier.entries.forEach { eng ->
                            UpgradeChoiceButton(
                                label = eng.label,
                                selected = v.engineTier == eng,
                                cost = (eng.cost * discount).toInt(),
                                isPt = isPt,
                                onClick = { viewModel.applyCustomization(engine = eng) }
                            )
                        }
                    }

                    item {
                        Text(if (isPt) "ACESSÓRIOS 3D" else "EXPEDITION GEAR (3D)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        UpgradeChoiceButton(if (isPt) "Bagageiro + Estepe + Galão" else "Roof Rack + Spare + Fuel", v.roofRackInstalled, (110 * discount).toInt(), isPt) {
                            viewModel.applyCustomization(roofRack = true)
                        }
                        UpgradeChoiceButton(if (isPt) "Barra de Faróis de Teto" else "Roof Rally Light Bar", v.auxHeadlightsInstalled, (95 * discount).toInt(), isPt) {
                            viewModel.applyCustomization(auxLights = true)
                        }
                        UpgradeChoiceButton(if (isPt) "Organizador Traseiro" else "Rear Cargo Organizer", v.storageCompartmentInstalled, (85 * discount).toInt(), isPt) {
                            viewModel.applyCustomization(storageBox = true)
                        }
                    }

                    item {
                        Text(if (isPt) "PAINEL" else "DASHBOARD DECOR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        DashboardDecor.entries.forEach { dec ->
                            UpgradeChoiceButton(
                                label = dec.label,
                                selected = v.dashboardDecor == dec,
                                cost = (dec.cost * discount).toInt(),
                                isPt = isPt,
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
private fun UpgradeChoiceButton(label: String, selected: Boolean, cost: Int, isPt: Boolean, onClick: () -> Unit) {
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
            Text(label, fontSize = 11.sp, color = WarmBone)
            Text(
                text = if (selected) (if (isPt) "EQUIPADO" else "EQUIPPED") else "$$cost",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) RadioPhosphor else GoldenSand
            )
        }
    }
}

@Composable
fun WorldMapAndJournalOverlay(
    strings: AppStrings,
    hud: GameHudState,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val isPt = strings.continueBtn == "Continuar"
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
                    Text(strings.mapTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                    Text("${hud.currentRegion.title} (${hud.currentRegion.mileMarker}) • ${"%.1f".format(hud.odometerKm)} km", fontSize = 10.sp, color = MutedDust)
                    Spacer(modifier = Modifier.height(8.dp))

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
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.missionLog, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmBone)
                            IconButton(onClick = onClose) {
                                Icon(Icons.Default.Close, contentDescription = strings.returnToRoad, tint = WarmBone)
                            }
                        }
                        Text(hud.objectiveText, fontSize = 12.sp, lineHeight = 15.sp, color = GoldenSand)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(strings.wagonChecklist, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        val v = hud.vehicle
                        val okStr = if (isPt) "OK" else "OK"
                        val missStr = if (isPt) "FALTANDO" else "MISSING"
                        Text(
                            text = "• ${if (isPt) "Motor" else "Engine"}: ${if (v.engineInstalled) "${v.engineHealth.toInt()}% ($okStr)" else missStr}\n" +
                                "• ${if (isPt) "Radiador" else "Radiator"}: ${if (v.radiatorInstalled) "${v.radiatorHealth.toInt()}%" else missStr}\n" +
                                "• ${if (isPt) "Bateria" else "Battery"}: ${if (v.batteryInstalled) "${v.batteryCharge.toInt()}%" else missStr}\n" +
                                "• ${if (isPt) "Pneus" else "Tires"}: DE ${v.tireFlHealth.toInt()}% / TD ${v.tireRrHealth.toInt()}%\n" +
                                "• ${if (isPt) "Combustível" else "Fuel"}: ${v.fuelLevel.toInt()}%",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = WarmBone
                        )
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(strings.returnToRoad, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EncounterDialogOverlay(
    strings: AppStrings,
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
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = CanyonSlate.copy(alpha = 0.96f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(encounter.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                    Text(encounter.region.title, fontSize = 10.sp, color = RadioPhosphor)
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
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(line.speaker.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = nameColor)
                        Text(line.text, fontSize = 12.sp, lineHeight = 16.sp, color = WarmBone)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = if (encounter.choices.isNotEmpty()) onChoice else onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(encounter.choices.firstOrNull()?.label ?: strings.continueBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InteriorRoomOverlay(
    strings: AppStrings,
    interior: InteriorRoomState,
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val isPt = strings.continueBtn == "Continuar"
    val discount = if (hud.activeCharacter == CharacterId.ROGERIO) 0.75f else 1.0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.85f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .border(1.dp, GoldenSand.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(interior.buildingName.uppercase(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldenSand)
                        Text("${interior.region.title} • $${hud.cash}", fontSize = 11.sp, color = RadioPhosphor)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = strings.stepOutside, tint = WarmBone)
                    }
                }

                Text(interior.description, fontSize = 11.sp, color = MutedDust)

                Surface(color = NightAsphalt.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text(interior.npcName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                        Text(interior.npcGreeting, fontSize = 12.sp, lineHeight = 15.sp, color = WarmBone)
                        interior.mysteryClue?.let {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text("${if (isPt) "PISTA" else "RUMOR"}: $it", fontSize = 10.sp, color = RadioPhosphor)
                        }
                    }
                }

                if (interior.canBuySupplies) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val jerkyCost = (14 * discount).toInt()
                        val waterCost = (10 * discount).toInt()
                        val kitCost = (45 * discount).toInt()
                        val fuelCost = (32 * discount).toInt()

                        Button(
                            onClick = { viewModel.buySupply("food_jerky", if (isPt) "Ração / Lanche" else "Diner Meal", ItemCategory.FOOD, 14) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("${if (isPt) "Comida" else "Meal"} $$jerkyCost", fontSize = 11.sp) }

                        Button(
                            onClick = { viewModel.buySupply("water_canteen", if (isPt) "Cantil de Água" else "Canteen", ItemCategory.WATER, 10) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("${if (isPt) "Água" else "Water"} $$waterCost", fontSize = 11.sp) }

                        Button(
                            onClick = { viewModel.buySupply("part_kit", if (isPt) "Kit Ferramentas" else "Tool Kit", ItemCategory.TOOL, 45) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("${if (isPt) "Kit" else "Tools"} $$kitCost", fontSize = 11.sp) }

                        Button(
                            onClick = { viewModel.buySupply("part_fuel", if (isPt) "Galão 20L" else "Fuel Can", ItemCategory.FUEL, 32) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("${if (isPt) "Galão" else "Fuel"} $$fuelCost", fontSize = 11.sp) }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (interior.canRepairOrTune) {
                        Button(
                            onClick = { viewModel.openCustomization() },
                            colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.openGarage, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (interior.canRest) {
                        OutlinedButton(
                            onClick = { viewModel.restAndSleep(6f) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(strings.sleep6h, fontSize = 12.sp) }
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text(strings.stepOutside, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
fun SurvivalPackOverlay(
    strings: AppStrings,
    hud: GameHudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAsphalt.copy(alpha = 0.82f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 380.dp, max = 560.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.survivalTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = strings.returnToRoad, tint = WarmBone)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.consumeItem(ItemCategory.FOOD) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.eatFood, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { viewModel.consumeItem(ItemCategory.WATER) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.drinkWater, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { viewModel.restAndSleep(6f) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(strings.sleep6h, fontSize = 11.sp)
                    }
                }

                hud.inventory.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NightAsphalt.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.name} (x${item.quantity})", fontSize = 12.sp, color = WarmBone)
                        Text(item.category.name, fontSize = 10.sp, color = GoldenSand)
                    }
                }
            }
        }
    }
}

@Composable
fun PauseMenuOverlay(
    strings: AppStrings,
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
            .background(NightAsphalt.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CanyonSlate,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 320.dp, max = 410.dp)
                .border(1.dp, DesertAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DEAD FREQUENCY — ${strings.pausedTitle}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DesertAmber)
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = DesertAmber, contentColor = NightAsphalt),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text(strings.resumeTrip, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { onSave(); onResume() },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.saveProgress, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenTutorials,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.tutorials, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settings, fontSize = 11.sp)
                    }
                }
                OutlinedButton(
                    onClick = onExitToTitle,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.mainMenuBtn, fontSize = 12.sp)
                }
                if (onSignOut != null) {
                    OutlinedButton(
                        onClick = {
                            onSave()
                            onSignOut()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.signOut, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
