package com.example.engine3d

import com.example.data.CarPartType
import com.example.data.RegionId
import com.example.data.TrafficVehicle
import com.example.data.WorldInteractable
import com.example.data.WorldInteractableType
import com.example.data.WorldPedestrian
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class WorldChunkProps(
    val centerZ: Float,
    val mesh: Mesh
)

data class WorldCollider(
    val x: Float,
    val z: Float,
    val halfX: Float,
    val halfZ: Float
)

object WorldBuilder {

    fun createInitialInteractables(): List<WorldInteractable> = listOf(
        // REGION 1: HOLLOW CREEK DESERT (Dismantled car parts & landmarks)
        WorldInteractable("part_engine", "V6 Engine Core", "Pick up near hangar crane", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, -24f, -214f, partType = CarPartType.ENGINE_BLOCK),
        WorldInteractable("part_battery", "12V Lead Battery", "Inside maintenance shed shelf", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, -12f, -220f, partType = CarPartType.CAR_BATTERY),
        WorldInteractable("part_radiator", "Copper Radiator", "By damaged jet cargo crates", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, 8f, -198f, partType = CarPartType.RADIATOR),
        WorldInteractable("part_tire_fl", "Front-Left Wheel", "Near abandoned fuel tank", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, -30f, -182f, partType = CarPartType.FRONT_TIRE),
        WorldInteractable("part_tire_rr", "Rear-Right Wheel", "On airstrip tarmac edge", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, 16f, -170f, partType = CarPartType.REAR_TIRE),
        WorldInteractable("part_fuel", "20L Unleaded Jerry Can", "Fuel storage depot", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, -28f, -174f, partType = CarPartType.FUEL_CAN),
        WorldInteractable("part_alt", "Belted Alternator", "Jet wreckage debris", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, 18f, -210f, partType = CarPartType.ALTERNATOR),
        WorldInteractable("part_kit", "Mechanic Tool Roll", "Maintenance hangar workbench", WorldInteractableType.SCAVENGE_PART, RegionId.HOLLOW_CREEK, -18f, -217f, partType = CarPartType.REPAIR_KIT),
        WorldInteractable("hc_tower", "Hollow Creek Relay Tower", "Inspect radio frequency anomaly", WorldInteractableType.RADIO_TOWER, RegionId.HOLLOW_CREEK, 34f, -95f, 5.5f),

        // REGION 2: ROUTE 66 CORRIDOR
        WorldInteractable("r66_gas", "Route 66 Fuel Pumps", "Refuel & buy road snacks", WorldInteractableType.GAS_PUMP, RegionId.ROUTE_66, WorldTerrain.roadCenterX(282f) - 12f, 282f, 5.0f),
        WorldInteractable("r66_diner", "Starlight Diner", "Enter diner interior, eat & talk", WorldInteractableType.DINER_DOOR, RegionId.ROUTE_66, WorldTerrain.roadCenterX(332f) + 14f, 332f, 5.0f, interiorName = "Starlight Diner"),
        WorldInteractable("r66_motel", "Coyote Crest Motel", "Rest, inspect payphone & clues", WorldInteractableType.PAYPHONE, RegionId.ROUTE_66, WorldTerrain.roadCenterX(442f) - 14f, 442f, 5.0f),
        WorldInteractable("r66_farm", "Mesa Verde Farmstand", "Trade supplies with desert farmer", WorldInteractableType.GENERAL_STORE, RegionId.ROUTE_66, WorldTerrain.roadCenterX(570f) + 15f, 570f, 5.2f, interiorName = "Mesa Farmstand"),

        // REGION 3: DRY VALLEY MINING TOWN
        WorldInteractable("dv_garage", "Dry Valley Auto Works", "Full mechanical repair & upgrades", WorldInteractableType.REPAIR_GARAGE, RegionId.DRY_VALLEY, WorldTerrain.roadCenterX(825f) - 15f, 825f, 5.5f, interiorName = "Dry Valley Auto Works"),
        WorldInteractable("dv_store", "Copper Creek General Store", "Enter store interior & stock up", WorldInteractableType.GENERAL_STORE, RegionId.DRY_VALLEY, WorldTerrain.roadCenterX(880f) + 14f, 880f, 5.0f, interiorName = "Copper Creek General Store"),
        WorldInteractable("dv_saloon", "The Last Shaft Bar", "Enter saloon & question locals", WorldInteractableType.DINER_DOOR, RegionId.DRY_VALLEY, WorldTerrain.roadCenterX(925f) - 14f, 925f, 5.0f, interiorName = "The Last Shaft Bar"),
        WorldInteractable("dv_rail", "Dry Valley Rail Depot", "Inspect military freight manifest", WorldInteractableType.RADIO_TOWER, RegionId.DRY_VALLEY, WorldTerrain.roadCenterX(748f) + 16f, 748f, 5.2f),

        // REGION 4: BLACK MOUNTAIN PASS
        WorldInteractable("bm_cabin", "Ranger Lookout Cabin", "Warm up, rest & check maps", WorldInteractableType.CAMPFIRE, RegionId.BLACK_MOUNTAIN, WorldTerrain.roadCenterX(1235f) - 14f, 1235f, 5.0f),
        WorldInteractable("bm_view", "Eagle Ridge Overlook", "Survey Redstone valley & radio signal", WorldInteractableType.SCENIC_VIEWPOINT, RegionId.BLACK_MOUNTAIN, WorldTerrain.roadCenterX(1418f) + 13f, 1418f, 5.5f),
        WorldInteractable("bm_camp", "Abandoned Survey Camp", "Salvage fuel & classified notes", WorldInteractableType.CAMPFIRE, RegionId.BLACK_MOUNTAIN, WorldTerrain.roadCenterX(1585f) - 14f, 1585f, 5.0f),

        // REGION 5: REDSTONE CITY
        WorldInteractable("rs_workshop", "Redstone Custom Garage", "Pro tuning, paint & repairs", WorldInteractableType.REPAIR_GARAGE, RegionId.REDSTONE, -16f, 1815f, 5.5f, interiorName = "Redstone Custom Garage"),
        WorldInteractable("rs_hotel", "Redstone Plaza Hotel", "Check in, rest & city news", WorldInteractableType.DINER_DOOR, RegionId.REDSTONE, 18f, 1895f, 5.2f, interiorName = "Redstone Plaza Hotel"),
        WorldInteractable("rs_gas", "Redstone Metro Gas", "24h city fuel & convenience", WorldInteractableType.GAS_PUMP, RegionId.REDSTONE, -16f, 1975f, 5.0f),
        WorldInteractable("rs_federal", "Sector-7 Federal Gate", "Trace the 104.7 MHz Dead Frequency", WorldInteractableType.REDSTONE_GATE, RegionId.REDSTONE, 0f, 2110f, 6.5f)
    )

    fun createInitialTraffic(): List<TrafficVehicle> = listOf(
        TrafficVehicle(1, WorldTerrain.roadCenterX(210f) + 2.2f, 210f, 0f, 12f, 2.2f, 0xFF3E6482, false),
        TrafficVehicle(2, WorldTerrain.roadCenterX(490f) - 2.2f, 490f, Math.PI.toFloat(), 14f, -2.2f, 0xFFB84C35, true),
        TrafficVehicle(3, WorldTerrain.roadCenterX(620f) + 2.2f, 620f, 0f, 11f, 2.2f, 0xFF6B705C, false),
        TrafficVehicle(4, WorldTerrain.roadCenterX(960f) - 2.2f, 960f, Math.PI.toFloat(), 10f, -2.2f, 0xFFD9A441, false),
        TrafficVehicle(5, WorldTerrain.roadCenterX(1780f) + 2.4f, 1780f, 0f, 13f, 2.4f, 0xFF2E3440, false),
        TrafficVehicle(6, WorldTerrain.roadCenterX(1940f) - 2.4f, 1940f, Math.PI.toFloat(), 13f, -2.4f, 0xFF8C3B32, true),
        TrafficVehicle(7, WorldTerrain.roadCenterX(2020f) + 2.4f, 2020f, 0f, 11f, 2.4f, 0xFF4F6D7A, false)
    )

    fun createInitialPedestrians(): List<WorldPedestrian> = listOf(
        WorldPedestrian(1, WorldTerrain.roadCenterX(332f) + 9f, 326f, 1.5f, WorldTerrain.roadCenterX(332f) + 9f, 326f, 4f, 0xFFC85A32, "Mabel", "Storm rolled through last week—radio's been spitting numbers ever since."),
        WorldPedestrian(2, WorldTerrain.roadCenterX(840f) + 8f, 840f, 0f, WorldTerrain.roadCenterX(840f) + 8f, 840f, 7f, 0xFF3E6B89, "Hank", "Dry Valley used to boom with copper. Now only military trucks pass at night."),
        WorldPedestrian(3, WorldTerrain.roadCenterX(895f) - 9f, 895f, 3.1f, WorldTerrain.roadCenterX(895f) - 9f, 895f, 6f, 0xFF6B8E4E, "Clara", "If you're climbing Black Mountain, check your radiator and brakes first!"),
        WorldPedestrian(4, -10f, 1835f, 0.4f, -10f, 1835f, 9f, 0xFF8F4A3D, "Detective Vance", "Redstone looks calm, but Sector-7 has been jamming civilian bands since Tuesday."),
        WorldPedestrian(5, 11f, 1920f, 2.5f, 11f, 1920f, 10f, 0xFF4B647D, "Elena", "Welcome to Redstone! Keep off the federal perimeter after sundown."),
        WorldPedestrian(6, -11f, 2005f, 1.1f, -11f, 2005f, 8f, 0xFFB08A4F, "Marcus", "Saw a black sedan heading into Sector-7 with cargo matching a jet manifest.")
    )

    fun buildStaticWorldChunks(): Pair<List<WorldChunkProps>, List<WorldCollider>> {
        val colliders = mutableListOf<WorldCollider>()
        val chunks = mutableListOf<WorldChunkProps>()

        // 1. Hollow Creek Desert (-260..140)
        chunks.add(WorldChunkProps(-60f, buildHollowCreekProps(colliders)))
        // 2. Route 66 (140..680)
        chunks.add(WorldChunkProps(410f, buildRoute66Props(colliders)))
        // 3. Dry Valley (680..1140)
        chunks.add(WorldChunkProps(910f, buildDryValleyProps(colliders)))
        // 4. Black Mountain (1140..1660)
        chunks.add(WorldChunkProps(1400f, buildBlackMountainProps(colliders)))
        // 5. Redstone (1660..2240)
        chunks.add(WorldChunkProps(1950f, buildRedstoneProps(colliders)))

        return Pair(chunks, colliders)
    }

    private fun buildHollowCreekProps(colliders: MutableList<WorldCollider>): Mesh {
        val mb = MeshBuilder(3200)

        // Damaged Private Jet on runway edge (x=14, z=-205)
        val jy = WorldTerrain.terrainHeight(14f, -205f)
        mb.addBox(14f, jy + 1.35f, -205f, 2.2f, 2.0f, 12.5f, 0xFFD9DEE4, 0.72f) // Fuselage
        mb.addBox(14f, jy + 1.25f, -197.8f, 1.6f, 1.4f, 2.4f, 0xFFD9DEE4, 0.72f) // Nose cone
        mb.addBox(14f, jy + 1.65f, -200.5f, 1.7f, 0.65f, 1.4f, 0xFF1F2A34, 0.62f) // Cockpit glass
        mb.addBox(14f, jy + 1.75f, -205f, 2.25f, 0.18f, 11.8f, 0xFFB83A2D, 0.80f) // Red government stripe
        mb.addBox(8.5f, jy + 0.85f, -204.5f, 9.2f, 0.25f, 2.4f, 0xFFC5CCD4, 0.72f) // Bent left wing
        mb.addBox(19.5f, jy + 1.05f, -205.5f, 7.6f, 0.25f, 2.2f, 0xFFC5CCD4, 0.72f) // Broken right wing
        mb.addBox(14f, jy + 3.0f, -210.5f, 0.28f, 2.4f, 1.9f, 0xFF282D35, 0.75f) // Tail fin
        mb.addBox(17.5f, jy + 0.45f, -210f, 1.2f, 0.9f, 1.2f, 0xFF4F5D48, 0.9f) // Military cargo crate
        mb.addBox(9.2f, jy + 0.45f, -199f, 1.4f, 0.9f, 1.1f, 0xFF4F5D48, 0.9f)
        colliders.add(WorldCollider(14f, -205f, 4.5f, 6.5f))

        // Abandoned Maintenance Hangar (x=-18, z=-222)
        val hy = WorldTerrain.terrainHeight(-18f, -222f)
        mb.addBox(-24.5f, hy + 2.8f, -222f, 0.6f, 5.6f, 11.5f, 0xFF7A6A5C, 0.9f) // Left wall
        mb.addBox(-11.5f, hy + 2.8f, -222f, 0.6f, 5.6f, 11.5f, 0xFF7A6A5C, 0.9f) // Right wall
        mb.addBox(-18f, hy + 2.8f, -227.5f, 13.5f, 5.6f, 0.6f, 0xFF6B5C4E, 0.9f) // Back wall
        mb.addBox(-18f, hy + 5.7f, -222f, 14.2f, 0.45f, 12.2f, 0xFF5A4C42, 0.85f) // Corrugated roof
        mb.addBox(-18f, hy + 0.55f, -217.5f, 3.2f, 1.0f, 1.0f, 0xFF8C4C2F, 0.9f) // Workbench
        colliders.add(WorldCollider(-24.5f, -222f, 0.8f, 6.0f))
        colliders.add(WorldCollider(-11.5f, -222f, 0.8f, 6.0f))
        colliders.add(WorldCollider(-18f, -227.5f, 7.0f, 0.8f))

        // Abandoned Fuel Storage Tanks (x=-30, z=-174)
        val fy = WorldTerrain.terrainHeight(-30f, -174f)
        mb.addCylinderY(-30f, fy + 1.8f, -174f, 1.9f, 1.9f, 3.6f, 12, 0xFFB8B0A2, 0.78f)
        mb.addCylinderY(-30f, fy + 1.8f, -169f, 1.9f, 1.9f, 3.6f, 12, 0xFF9E513A, 0.82f)
        colliders.add(WorldCollider(-30f, -171.5f, 2.5f, 5.0f))

        // Radio Tower with blinking red beacon (x=34, z=-95)
        val ty = WorldTerrain.terrainHeight(34f, -95f)
        mb.addBox(34f, ty + 11f, -95f, 1.4f, 22f, 1.4f, 0xFF8C9298, 0.75f)
        mb.addBox(34f, ty + 17f, -95f, 4.2f, 0.35f, 0.35f, 0xFFC2402A, 0.8f)
        mb.addSphere(34f, ty + 22.3f, -95f, 0.38f, 0.38f, 0.38f, 6, 8, 0xFFFF382B, 0.35f)
        mb.addBox(31f, ty + 1.3f, -95f, 3.2f, 2.6f, 3.2f, 0xFF8A7E72, 0.9f) // Radio shack
        colliders.add(WorldCollider(32.5f, -95f, 3.2f, 2.5f))

        // Desert Vegetation, Saguaros & Telephone Poles
        scatterDesertProps(mb, -245f, 140f, 16f)
        return mb.build()
    }

    private fun buildRoute66Props(colliders: MutableList<WorldCollider>): Mesh {
        val mb = MeshBuilder(3600)

        // Gas Station (z=282, left of highway)
        val gx = WorldTerrain.roadCenterX(282f) - 15f
        val gy = WorldTerrain.terrainHeight(gx, 282f)
        mb.addBox(gx - 3.5f, gy + 2.0f, 282f, 6.5f, 4.0f, 9.5f, 0xFFD9C7AE, 0.92f) // Store
        mb.addBox(gx + 3.0f, gy + 3.6f, 282f, 7.5f, 0.45f, 10.5f, 0xFFC84B31, 0.82f) // Pump canopy
        mb.addBox(gx + 5.8f, gy + 1.8f, 278.5f, 0.45f, 3.6f, 0.45f, 0xFFEBE2D3, 0.85f)
        mb.addBox(gx + 5.8f, gy + 1.8f, 285.5f, 0.45f, 3.6f, 0.45f, 0xFFEBE2D3, 0.85f)
        mb.addBox(gx + 2.8f, gy + 0.95f, 280.2f, 0.8f, 1.9f, 0.65f, 0xFFD13426, 0.78f) // Red gas pump 1
        mb.addBox(gx + 2.8f, gy + 0.95f, 283.8f, 0.8f, 1.9f, 0.65f, 0xFFD13426, 0.78f) // Red gas pump 2
        mb.addBox(gx - 0.1f, gy + 2.0f, 282f, 0.15f, 1.5f, 3.4f, 0xFFFFC15E, 0.42f) // Warm glowing window
        colliders.add(WorldCollider(gx - 3.5f, 282f, 3.5f, 5.0f))

        // Starlight Diner (z=332, right of highway)
        val dx = WorldTerrain.roadCenterX(332f) + 17f
        val dy = WorldTerrain.terrainHeight(dx, 332f)
        mb.addBox(dx, dy + 2.1f, 332f, 10.5f, 4.2f, 13.0f, 0xFFC4CCD4, 0.72f) // Chrome diner
        mb.addBox(dx, dy + 3.9f, 332f, 11.0f, 0.55f, 13.5f, 0xFF3498B8, 0.78f) // Turquoise trim
        mb.addBox(dx - 5.3f, dy + 2.0f, 332f, 0.15f, 1.6f, 8.0f, 0xFFFFC966, 0.42f) // Glowing windows
        mb.addBox(dx - 6.2f, dy + 4.8f, 332f, 0.4f, 1.3f, 6.2f, 0xFFE84A5F, 0.42f) // Neon DINER sign
        colliders.add(WorldCollider(dx, 332f, 5.5f, 6.8f))

        // Coyote Crest Motel & Telephone Booth (z=442, left)
        val mx = WorldTerrain.roadCenterX(442f) - 18f
        val my = WorldTerrain.terrainHeight(mx, 442f)
        mb.addBox(mx, my + 2.0f, 442f, 8.0f, 4.0f, 20.0f, 0xFFE2C39B, 0.92f)
        mb.addBox(mx, my + 4.2f, 442f, 9.2f, 0.45f, 21.0f, 0xFF8B3E2F, 0.88f)
        mb.addBox(mx + 6.5f, my + 1.25f, 442f, 1.1f, 2.5f, 1.1f, 0xFF2E6B9E, 0.75f) // Phone booth
        mb.addBox(mx + 6.5f, my + 2.2f, 442f, 1.15f, 0.35f, 1.15f, 0xFFFFD166, 0.42f)
        colliders.add(WorldCollider(mx, 442f, 4.5f, 10.5f))

        // Desert Farm & Windmill (z=570, right)
        val fx = WorldTerrain.roadCenterX(570f) + 18f
        val fy = WorldTerrain.terrainHeight(fx, 570f)
        mb.addBox(fx, fy + 2.6f, 570f, 9.0f, 5.2f, 11.0f, 0xFF9C382A, 0.92f) // Red barn
        mb.addBox(fx - 5.5f, fy + 5.5f, 579f, 1.6f, 11.0f, 1.6f, 0xFF7D8287, 0.75f) // Windmill tower
        mb.addBox(fx - 5.5f, fy + 10.8f, 579f, 3.6f, 3.6f, 0.25f, 0xFFB5BAC0, 0.72f)
        colliders.add(WorldCollider(fx, 570f, 5.0f, 6.0f))

        // Route 66 Highway Billboards & Guardrails
        val bx = WorldTerrain.roadCenterX(210f) + 11f
        val by = WorldTerrain.terrainHeight(bx, 210f)
        mb.addBox(bx, by + 3.2f, 210f, 0.35f, 6.4f, 0.35f, 0xFF5C4332, 0.9f)
        mb.addBox(bx, by + 5.2f, 210f, 6.8f, 3.0f, 0.3f, 0xFFE6C88A, 0.9f)

        scatterDesertProps(mb, 140f, 680f, 18f)
        return mb.build()
    }

    private fun buildDryValleyProps(colliders: MutableList<WorldCollider>): Mesh {
        val mb = MeshBuilder(3600)

        // Railway Depot & Freight Locomotive (z=748)
        val rx = WorldTerrain.roadCenterX(748f)
        val ry = WorldTerrain.terrainHeight(rx, 748f)
        // Railway tracks crossing road
        mb.addBox(rx, ry + 0.06f, 756f, 120f, 0.12f, 1.8f, 0xFF4A423C, 0.9f)
        mb.addBox(rx + 22f, ry + 1.8f, 756f, 13.0f, 3.4f, 3.0f, 0xFF2B2D30, 0.75f) // Locomotive
        mb.addBox(rx + 18f, ry + 2.2f, 746f, 10.0f, 4.4f, 8.0f, 0xFFA66E44, 0.92f) // Depot building
        colliders.add(WorldCollider(rx + 18f, 746f, 5.5f, 4.5f))

        // Dry Valley Auto Repair Garage (z=825, left)
        val gx = WorldTerrain.roadCenterX(825f) - 17f
        val gy = WorldTerrain.terrainHeight(gx, 825f)
        mb.addBox(gx, gy + 2.6f, 825f, 11.0f, 5.2f, 14.0f, 0xFF7D7B75, 0.90f)
        mb.addBox(gx + 5.6f, gy + 3.8f, 825f, 0.25f, 1.4f, 9.0f, 0xFFF28C28, 0.85f) // Garage fascia
        colliders.add(WorldCollider(gx, 825f, 6.0f, 7.5f))

        // Copper Creek General Store (z=880, right) & The Last Shaft Bar (z=925, left)
        val sx = WorldTerrain.roadCenterX(880f) + 16f
        val sy = WorldTerrain.terrainHeight(sx, 880f)
        mb.addBox(sx, sy + 2.4f, 880f, 9.5f, 4.8f, 11.5f, 0xFFB88858, 0.92f)
        mb.addBox(sx - 4.8f, sy + 4.9f, 880f, 0.4f, 1.5f, 11.5f, 0xFF8C5332, 0.90f) // Western false front
        colliders.add(WorldCollider(sx, 880f, 5.2f, 6.2f))

        val bx = WorldTerrain.roadCenterX(925f) - 16f
        val by = WorldTerrain.terrainHeight(bx, 925f)
        mb.addBox(bx, by + 2.5f, 925f, 10.0f, 5.0f, 12.0f, 0xFF6B3D32, 0.92f)
        mb.addBox(bx + 5.1f, by + 3.5f, 925f, 0.25f, 1.0f, 5.0f, 0xFFFFB74D, 0.42f) // Bar neon
        colliders.add(WorldCollider(bx, 925f, 5.5f, 6.5f))

        // Mining Headframe & Residential Houses (z=985..1060)
        val mx = WorldTerrain.roadCenterX(995f) + 22f
        val my = WorldTerrain.terrainHeight(mx, 995f)
        mb.addBox(mx, my + 7.5f, 995f, 4.5f, 15.0f, 4.5f, 0xFF5D534B, 0.85f)
        mb.addBox(mx + 6f, my + 4.0f, 1002f, 5.0f, 8.0f, 5.0f, 0xFF7D746B, 0.85f)
        colliders.add(WorldCollider(mx, 995f, 3.0f, 3.0f))

        for (hz in listOf(975f, 1025f, 1065f)) {
            val hrx = WorldTerrain.roadCenterX(hz) - 18f
            val hry = WorldTerrain.terrainHeight(hrx, hz)
            mb.addBox(hrx, hry + 1.8f, hz, 7.5f, 3.6f, 8.5f, 0xFFC5B49A, 0.92f)
            mb.addBox(hrx, hry + 3.9f, hz, 8.2f, 0.8f, 9.2f, 0xFF6A4132, 0.90f)
            colliders.add(WorldCollider(hrx, hz, 4.2f, 4.6f))
        }

        scatterDesertProps(mb, 680f, 1140f, 22f)
        return mb.build()
    }

    private fun buildBlackMountainProps(colliders: MutableList<WorldCollider>): Mesh {
        val mb = MeshBuilder(3800)

        // Mountain Bridge Steel Truss & Piers (z=1308..1362)
        for (bz in 1312..1358 step 11) {
            val z = bz.toFloat()
            val rx = WorldTerrain.roadCenterX(z)
            val ry = WorldTerrain.roadElevation(z)
            mb.addBox(rx - 5.2f, ry + 0.9f, z, 0.35f, 1.8f, 10.5f, 0xFF6B737D, 0.78f)
            mb.addBox(rx + 5.2f, ry + 0.9f, z, 0.35f, 1.8f, 10.5f, 0xFF6B737D, 0.78f)
            mb.addBox(rx - 4.0f, ry - 8.5f, z, 1.4f, 17.0f, 1.4f, 0xFF7D7872, 0.9f) // Gorge pier L
            mb.addBox(rx + 4.0f, ry - 8.5f, z, 1.4f, 17.0f, 1.4f, 0xFF7D7872, 0.9f) // Gorge pier R
        }

        // Passable 3D Mountain Tunnel (z=1465..1535)
        for (tz in 1468..1532 step 8) {
            val z = tz.toFloat()
            val rx = WorldTerrain.roadCenterX(z)
            val ry = WorldTerrain.roadElevation(z)
            mb.addBox(rx - 6.5f, ry + 3.2f, z, 2.2f, 6.4f, 8.2f, 0xFF454240, 0.94f) // Left rock wall
            mb.addBox(rx + 6.5f, ry + 3.2f, z, 2.2f, 6.4f, 8.2f, 0xFF454240, 0.94f) // Right rock wall
            mb.addBox(rx, ry + 6.8f, z, 15.0f, 2.4f, 8.4f, 0xFF3E3B39, 0.94f)        // Tunnel arch roof
            mb.addBox(rx, ry + 5.45f, z, 1.8f, 0.25f, 1.2f, 0xFFFFBA49, 0.38f)        // Amber overhead lamp
        }

        // Ranger Lookout Cabin (z=1235) & Abandoned Survey Camp (z=1585)
        val cx = WorldTerrain.roadCenterX(1235f) - 15f
        val cy = WorldTerrain.terrainHeight(cx, 1235f)
        mb.addBox(cx, cy + 1.9f, 1235f, 7.5f, 3.8f, 8.5f, 0xFF6B4830, 0.92f)
        mb.addBox(cx, cy + 4.2f, 1235f, 8.4f, 1.0f, 9.2f, 0xFF3D3229, 0.90f)
        mb.addBox(cx + 5.5f, cy + 0.35f, 1235f, 1.2f, 0.5f, 1.2f, 0xFFFF7B29, 0.38f) // Campfire glow
        colliders.add(WorldCollider(cx, 1235f, 4.2f, 4.6f))

        val sx = WorldTerrain.roadCenterX(1585f) - 15f
        val sy = WorldTerrain.terrainHeight(sx, 1585f)
        mb.addBox(sx, sy + 1.1f, 1585f, 4.2f, 2.2f, 4.8f, 0xFF667054, 0.92f) // Army tent
        mb.addBox(sx + 4.2f, sy + 0.35f, 1585f, 1.2f, 0.5f, 1.2f, 0xFFFF7B29, 0.38f)
        colliders.add(WorldCollider(sx, 1585f, 2.5f, 2.8f))

        // Mountain Pines & Boulders
        for (pz in 1150..1650 step 22) {
            val z = pz.toFloat()
            if (WorldTerrain.isBridgeSpan(z) || WorldTerrain.isTunnelSpan(z)) continue
            val rx = WorldTerrain.roadCenterX(z)
            for (side in floatArrayOf(-1f, 1f)) {
                val px = rx + side * (16f + ((pz * 17) % 24))
                val py = WorldTerrain.terrainHeight(px, z)
                mb.addCylinderY(px, py + 1.6f, z, 0.35f, 0.25f, 3.2f, 6, 0xFF4A3425, 0.94f)
                mb.addCylinderY(px, py + 4.4f, z, 2.1f, 0.2f, 4.5f, 7, 0xFF28472E, 0.94f)
            }
        }
        return mb.build()
    }

    private fun buildRedstoneProps(colliders: MutableList<WorldCollider>): Mesh {
        val mb = MeshBuilder(4200)

        // Redstone Welcome Arch (z=1695)
        val ay = WorldTerrain.terrainHeight(0f, 1695f)
        mb.addBox(-7.5f, ay + 3.5f, 1695f, 0.9f, 7.0f, 0.9f, 0xFF9C4D35, 0.85f)
        mb.addBox(7.5f, ay + 3.5f, 1695f, 0.9f, 7.0f, 0.9f, 0xFF9C4D35, 0.85f)
        mb.addBox(0f, ay + 6.5f, 1695f, 16.0f, 1.4f, 1.0f, 0xFFF28C28, 0.82f)

        // City Grid Blocks: Residential, Hotels, Auto Workshop, Downtown High-Rises
        val blockSpecs = listOf(
            // (x, z, w, h, d, color)
            listOf(-22f, 1755f, 10f, 5.5f, 11f, 0xFFC9B496),
            listOf(22f, 1755f, 10f, 5.0f, 11f, 0xFFB89E82),
            listOf(-22f, 1815f, 12f, 6.2f, 14f, 0xFF6B7278), // Redstone Custom Garage
            listOf(24f, 1820f, 13f, 11.0f, 14f, 0xFF8C705C),
            listOf(-25f, 1895f, 14f, 16.0f, 16f, 0xFF4F5D6B), // Downtown Office
            listOf(24f, 1895f, 13f, 18.0f, 16f, 0xFFD9B68C), // Redstone Plaza Hotel
            listOf(-22f, 1975f, 10f, 4.5f, 12f, 0xFFD14635), // Metro Gas
            listOf(25f, 1975f, 15f, 22.0f, 16f, 0xFF3A4452), // Downtown Tower
            listOf(-46f, 1860f, 12f, 5.0f, 12f, 0xFFC2AA8E), // Outer residential
            listOf(46f, 1860f, 12f, 5.0f, 12f, 0xFFB48C72)
        )
        for (spec in blockSpecs) {
            val x = spec[0] as Float
            val z = spec[1] as Float
            val w = spec[2] as Float
            val h = spec[3] as Float
            val d = spec[4] as Float
            val c = (spec[5] as Number).toLong()
            val y = WorldTerrain.terrainHeight(x, z)
            mb.addBox(x, y + h * 0.5f, z, w, h, d, c, 0.88f)
            // Illuminated night window band
            mb.addBox(x, y + h * 0.65f, z, w + 0.12f, h * 0.18f, d + 0.12f, 0xFFFFD27D, 0.44f)
            colliders.add(WorldCollider(x, z, w * 0.52f, d * 0.52f))
        }

        // Streetlights along Redstone Boulevard
        for (sz in 1730..2080 step 42) {
            val z = sz.toFloat()
            val sy = WorldTerrain.terrainHeight(0f, z)
            mb.addBox(-8.2f, sy + 3.4f, z, 0.25f, 6.8f, 0.25f, 0xFF424852, 0.75f)
            mb.addBox(-7.4f, sy + 6.7f, z, 1.8f, 0.25f, 0.45f, 0xFFFFDF9E, 0.40f)
            mb.addBox(8.2f, sy + 3.4f, z, 0.25f, 6.8f, 0.25f, 0xFF424852, 0.75f)
            mb.addBox(7.4f, sy + 6.7f, z, 1.8f, 0.25f, 0.45f, 0xFFFFDF9E, 0.40f)
        }

        // Sector-7 Federal / Dead Frequency Government Complex (z=2120..2175)
        val fy = WorldTerrain.terrainHeight(0f, 2135f)
        mb.addBox(0f, fy + 6.5f, 2145f, 36.0f, 13.0f, 22.0f, 0xFF3E424A, 0.84f)
        mb.addBox(-16f, fy + 1.8f, 2116f, 22.0f, 3.6f, 1.4f, 0xFF54585E, 0.90f) // Perimeter wall L
        mb.addBox(16f, fy + 1.8f, 2116f, 22.0f, 3.6f, 1.4f, 0xFF54585E, 0.90f)  // Perimeter wall R
        mb.addBox(0f, fy + 16.5f, 2145f, 2.2f, 10.0f, 2.2f, 0xFF8C929C, 0.75f)  // Signal mast
        mb.addSphere(0f, fy + 22.0f, 2145f, 0.8f, 0.8f, 0.8f, 8, 10, 0xFF66E29D, 0.35f) // Green Dead Frequency emitter
        colliders.add(WorldCollider(0f, 2145f, 18.5f, 11.5f))
        colliders.add(WorldCollider(-16f, 2116f, 11.5f, 1.2f))
        colliders.add(WorldCollider(16f, 2116f, 11.5f, 1.2f))

        return mb.build()
    }

    private fun scatterDesertProps(mb: MeshBuilder, zStart: Float, zEnd: Float, minRoadClearance: Float) {
        var z = zStart + 14f
        var idx = 0
        while (z < zEnd) {
            val rx = WorldTerrain.roadCenterX(z)
            // Telephone poles along right shoulder
            val px = rx + 9.5f
            val py = WorldTerrain.terrainHeight(px, z)
            mb.addBox(px, py + 3.8f, z, 0.24f, 7.6f, 0.24f, 0xFF5A402E, 0.92f)
            mb.addBox(px, py + 7.1f, z, 1.9f, 0.18f, 0.18f, 0xFF5A402E, 0.92f)

            // Cacti & Desert Rocks
            for (side in floatArrayOf(-1f, 1f)) {
                val dist = minRoadClearance + 6f + ((idx * 13) % 28)
                val cx = rx + side * dist
                if (z in -250f..-110f && cx in -32f..40f) continue
                val cy = WorldTerrain.terrainHeight(cx, z)
                if (idx % 3 == 0) {
                    // Saguaro cactus
                    mb.addCylinderY(cx, cy + 1.8f, z, 0.32f, 0.28f, 3.6f, 7, 0xFF3E6B42, 0.94f)
                    mb.addBox(cx + 0.45f, cy + 2.1f, z, 0.8f, 0.26f, 0.26f, 0xFF3E6B42, 0.94f)
                    mb.addBox(cx + 0.72f, cy + 2.65f, z, 0.26f, 1.1f, 0.26f, 0xFF3E6B42, 0.94f)
                } else {
                    // Red desert rock / scrub
                    val rSize = 0.9f + (idx % 4) * 0.45f
                    mb.addBox(cx, cy + rSize * 0.4f, z, rSize * 1.4f, rSize * 0.9f, rSize * 1.2f, 0xFF8C5438, 0.95f)
                }
            }
            z += 28f
            idx++
        }
    }
}
