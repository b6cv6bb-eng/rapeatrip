package com.example.data

import androidx.compose.ui.graphics.Color

enum class CharacterId(
    val displayName: String,
    val fullName: String,
    val age: Int,
    val role: String,
    val specialty: String
) {
    DANTE(
        displayName = "Dante",
        fullName = "Dante Moreira",
        age = 36,
        role = "Private Pilot & Navigator",
        specialty = "Superior driving stability, fuel conservation & compass navigation"
    ),
    ROGERIO(
        displayName = "Rogério",
        fullName = "Rogério Batista",
        age = 41,
        role = "Logistics & Mechanic",
        specialty = "2x faster car repairs, stronger part restoration & shop negotiation"
    )
}

enum class CharacterAnimation {
    IDLE,
    WALK,
    RUN,
    SIT,
    DRIVE,
    ENTER_EXIT,
    REPAIR,
    PICKUP,
    CARRY,
    TALK,
    POINT,
    SLEEP,
    EAT,
    DRINK,
    REACT
}

enum class FacialExpression {
    CALM,
    FOCUSED,
    AMUSED,
    STRESSED,
    SURPRISED
}

enum class RegionId(
    val title: String,
    val subtitle: String,
    val zStart: Float,
    val zEnd: Float,
    val mileMarker: String
) {
    HOLLOW_CREEK(
        title = "Hollow Creek Desert",
        subtitle = "Abandoned Airstrip & Crash Site",
        zStart = -260f,
        zEnd = 140f,
        mileMarker = "MI 000"
    ),
    ROUTE_66(
        title = "Route 66 Corridor",
        subtitle = "Sun-Bleached Highway & Roadside Diners",
        zStart = 140f,
        zEnd = 680f,
        mileMarker = "MI 042"
    ),
    DRY_VALLEY(
        title = "Dry Valley",
        subtitle = "Historic Mining Town & Rail Depot",
        zStart = 680f,
        zEnd = 1140f,
        mileMarker = "MI 098"
    ),
    BLACK_MOUNTAIN(
        title = "Black Mountain Pass",
        subtitle = "Switchbacks, Tunnels & Canyon Bridges",
        zStart = 1140f,
        zEnd = 1660f,
        mileMarker = "MI 147"
    ),
    REDSTONE(
        title = "Redstone",
        subtitle = "Desert Metropolis & Federal Sector",
        zStart = 1660f,
        zEnd = 2250f,
        mileMarker = "MI 210"
    );

    companion object {
        fun fromZ(z: Float): RegionId = when {
            z < ROUTE_66.zStart -> HOLLOW_CREEK
            z < DRY_VALLEY.zStart -> ROUTE_66
            z < BLACK_MOUNTAIN.zStart -> DRY_VALLEY
            z < REDSTONE.zStart -> BLACK_MOUNTAIN
            else -> REDSTONE
        }
    }
}

enum class PaintColor(val label: String, val hex: Long, val trimHex: Long) {
    FADED_OCHRE("1998 Ochre", 0xFFD08C3E, 0xFF7B4D24),
    DESERT_SAGE("Mojave Sage", 0xFF6B856E, 0xFF425243),
    MIDNIGHT_BLUE("Route Midnight", 0xFF2E496E, 0xFF1D2D44),
    RUST_CRIMSON("Canyon Rust", 0xFFA23E30, 0xFF5D231B),
    RANGER_TAN("Ranger Sand", 0xFFC5B18C, 0xFF736449),
    WOODGRAIN_CREAM("Estate Cream", 0xFFE5D8C0, 0xFF7A4B2A)
}

enum class WheelStyle(val label: String, val cost: Int) {
    STEEL_RIMS("Stock Steel", 0),
    ALLOY_SPOKES("98 Alloy Spokes", 140),
    OFFROAD_BEADLOCK("Baja Beadlock", 260)
}

enum class TireType(val label: String, val gripMultiplier: Float, val offroadBonus: Float, val cost: Int) {
    HIGHWAY_TOURING("Highway Touring", 1.0f, 0.72f, 0),
    ALL_TERRAIN("All-Terrain Radials", 1.08f, 1.05f, 180),
    HEAVY_MUD("Heavy Desert Mud", 1.02f, 1.25f, 290)
}

enum class SuspensionTier(val label: String, val rideHeight: Float, val dampingBonus: Float, val cost: Int) {
    STOCK("Stock Leaf-Spring", 0.0f, 1.0f, 0),
    LIFTED_DESERT("Lifted Desert (+8cm)", 0.14f, 1.25f, 220),
    RALLY_HEAVY("Baja Coilover Kit", 0.20f, 1.55f, 380)
}

enum class EngineTier(val label: String, val powerMultiplier: Float, val topSpeedBonus: Float, val cost: Int) {
    STOCK_V6("3.8L Stock V6", 1.0f, 0f, 0),
    TUNED_V8("4.6L Tuned V8", 1.28f, 8f, 320),
    TURBO_INTERCOOLED("Turbocharged V8", 1.55f, 15f, 540)
}

enum class DashboardDecor(val label: String, val cost: Int) {
    NONE("Empty Dash", 0),
    HULA_DANCER("Hula Dancer", 25),
    FUZZY_DICE("Amber Dice", 20),
    MINI_COMPASS("Pilot Compass", 45)
}

enum class TurnSignal {
    NONE, LEFT, RIGHT, HAZARD
}

enum class DriveGear(val label: String) {
    PARK("P"),
    REVERSE("R"),
    DRIVE("D")
}

enum class CameraMode(val label: String) {
    FIRST_PERSON("1ª Pessoa"),
    COCKPIT("Cockpit"),
    CHASE("3ª Pessoa"),
    HOOD_INSPECT("Capô")
}

enum class CarPartType(
    val displayName: String,
    val description: String
) {
    ENGINE_BLOCK("V6 Engine Core", "Primary iron-block motor found near the hangar crane."),
    CAR_BATTERY("12V Lead Battery", "Powers ignition, starter, dashboard, and headlights."),
    RADIATOR("Copper Radiator", "Prevents engine overheating on desert grades."),
    FRONT_TIRE("Radial Tire & Wheel", "Essential for steering control and traction."),
    REAR_TIRE("Rear Drive Wheel", "Transfers axle torque onto dirt and asphalt."),
    FUEL_CAN("20L Jerry Can", "High-octane unleaded fuel scavenged from storage tanks."),
    ALTERNATOR("Belted Alternator", "Recharges the battery while the engine runs."),
    REPAIR_KIT("Mechanic Tool Roll", "Restores worn brakes, suspension, and chassis.")
}

enum class ItemCategory {
    CAR_PART, FOOD, WATER, FUEL, TOOL, MYSTERY
}

data class InventoryItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val quantity: Int = 1,
    val value: Int = 15,
    val partType: CarPartType? = null
)

data class CharacterState(
    val id: CharacterId,
    val x: Float,
    val y: Float,
    val z: Float,
    val heading: Float,
    val speed: Float = 0f,
    val animation: CharacterAnimation = CharacterAnimation.IDLE,
    val animPhase: Float = 0f,
    val expression: FacialExpression = FacialExpression.CALM,
    val carryingPart: CarPartType? = null,
    val hunger: Float = 88f,     // 0..100
    val thirst: Float = 84f,     // 0..100
    val stamina: Float = 100f,   // 0..100
    val insideVehicle: Boolean = false,
    val isDriver: Boolean = false
)

data class VehicleState(
    val x: Float = -18f,
    val y: Float = 0f,
    val z: Float = -195f,
    val heading: Float = 0.25f,
    val speed: Float = 0f,
    val steerAngle: Float = 0f,
    val rpm: Float = 800f,
    val wheelSpin: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val gear: DriveGear = DriveGear.PARK,
    val engineRunning: Boolean = false,
    val headlightsOn: Boolean = false,
    val brakeLightsOn: Boolean = false,
    val turnSignal: TurnSignal = TurnSignal.NONE,
    val hoodOpen: Boolean = false,
    val trunkOpen: Boolean = false,
    val driverDoorOpen: Boolean = false,
    val passengerDoorOpen: Boolean = false,
    // Mechanical assembly & health (0f = missing/broken, 100f = pristine)
    val engineInstalled: Boolean = false,
    val engineHealth: Float = 0f,
    val batteryInstalled: Boolean = false,
    val batteryCharge: Float = 0f,
    val radiatorInstalled: Boolean = false,
    val radiatorHealth: Float = 0f,
    val alternatorInstalled: Boolean = false,
    val transmissionHealth: Float = 86f,
    val suspensionHealth: Float = 82f,
    val brakeHealth: Float = 84f,
    val headlightHealth: Float = 92f,
    val fuelLevel: Float = 18f,         // 0..100%
    val fuelLeakRate: Float = 0f,      // 0 = sealed, >0 = leaking
    val engineTemp: Float = 45f,       // C, overheats > 108C
    val tireFlHealth: Float = 0f,      // Front-left missing at start!
    val tireFrHealth: Float = 84f,
    val tireRlHealth: Float = 80f,
    val tireRrHealth: Float = 0f,      // Rear-right missing at start!
    // Visual customization
    val paintColor: PaintColor = PaintColor.FADED_OCHRE,
    val wheelStyle: WheelStyle = WheelStyle.STEEL_RIMS,
    val tireType: TireType = TireType.HIGHWAY_TOURING,
    val suspensionTier: SuspensionTier = SuspensionTier.STOCK,
    val engineTier: EngineTier = EngineTier.STOCK_V6,
    val roofRackInstalled: Boolean = false,
    val auxHeadlightsInstalled: Boolean = false,
    val storageCompartmentInstalled: Boolean = false,
    val dashboardDecor: DashboardDecor = DashboardDecor.NONE
) {
    val isDrivable: Boolean
        get() = engineInstalled &&
            engineHealth > 10f &&
            batteryInstalled &&
            batteryCharge > 5f &&
            radiatorInstalled &&
            tireFlHealth > 5f &&
            tireFrHealth > 5f &&
            tireRlHealth > 5f &&
            tireRrHealth > 5f &&
            fuelLevel > 0.5f

    val missingPartsSummary: List<String>
        get() = buildList {
            if (!engineInstalled) add("V6 Engine Core")
            if (!batteryInstalled) add("12V Battery")
            if (!radiatorInstalled) add("Copper Radiator")
            if (!alternatorInstalled) add("Alternator (Optional/Recommended)")
            if (tireFlHealth <= 5f) add("Front-Left Wheel")
            if (tireRrHealth <= 5f) add("Rear-Right Wheel")
            if (fuelLevel <= 1f) add("Unleaded Fuel")
        }

    val averageTireHealth: Float
        get() = (tireFlHealth + tireFrHealth + tireRlHealth + tireRrHealth) / 4f

    val overallCondition: Int
        get() {
            if (!isDrivable) {
                val installedCount = listOf(
                    engineInstalled,
                    batteryInstalled,
                    radiatorInstalled,
                    tireFlHealth > 5f,
                    tireRrHealth > 5f
                ).count { it }
                return (installedCount * 15).coerceAtMost(75)
            }
            return ((engineHealth + transmissionHealth + suspensionHealth + brakeHealth + averageTireHealth) / 5f).toInt()
        }
}

enum class WorldInteractableType {
    SCAVENGE_PART,
    WAGON_BODY,
    GAS_PUMP,
    DINER_DOOR,
    REPAIR_GARAGE,
    GENERAL_STORE,
    PAYPHONE,
    RADIO_TOWER,
    CAMPFIRE,
    SCENIC_VIEWPOINT,
    REDSTONE_GATE,
    NPC_TALK
}

data class WorldInteractable(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: WorldInteractableType,
    val region: RegionId,
    val x: Float,
    val z: Float,
    val radius: Float = 4.2f,
    val partType: CarPartType? = null,
    val collected: Boolean = false,
    val interiorName: String? = null
)

data class TrafficVehicle(
    val id: Int,
    var x: Float,
    var z: Float,
    var heading: Float,
    val speed: Float,
    val laneOffset: Float,
    val colorHex: Long,
    val isTruck: Boolean = false
)

data class WorldPedestrian(
    val id: Int,
    var x: Float,
    var z: Float,
    var heading: Float,
    val baseX: Float,
    val baseZ: Float,
    val patrolRadius: Float,
    val shirtColor: Long,
    val name: String,
    val dialogLine: String
)

data class DialogueLine(
    val speaker: String,
    val speakerId: CharacterId?,
    val text: String,
    val expression: FacialExpression = FacialExpression.CALM
)

data class DialogueChoice(
    val label: String,
    val bonusTag: String? = null,
    val actionId: String
)

data class ActiveEncounter(
    val id: String,
    val title: String,
    val region: RegionId,
    val lines: List<DialogueLine>,
    val choices: List<DialogueChoice> = emptyList()
)

data class RadioChannel(
    val frequency: String,
    val stationName: String,
    val signalQuality: String,
    val currentBroadcast: String
)

enum class GameScreenRoute {
    TITLE,
    INTRO_FLIGHT,
    LOADING,
    PLAYING
}

enum class ActiveOverlay {
    NONE,
    UNDER_HOOD_REPAIR,
    CUSTOMIZATION,
    MAP_JOURNAL,
    INVENTORY_SURVIVAL,
    SHOP_WORKSHOP,
    INTERIOR_VIEW,
    ENCOUNTER_DIALOG,
    PAUSE_MENU
}

data class InteriorRoomState(
    val buildingName: String,
    val region: RegionId,
    val description: String,
    val npcName: String,
    val npcGreeting: String,
    val canBuySupplies: Boolean = false,
    val canRepairOrTune: Boolean = false,
    val canRest: Boolean = false,
    val mysteryClue: String? = null
)
