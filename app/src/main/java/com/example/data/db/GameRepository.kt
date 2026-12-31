package com.example.data.db

import com.example.data.CarPartType
import com.example.data.CharacterId
import com.example.data.CharacterState
import com.example.data.DashboardDecor
import com.example.data.EngineTier
import com.example.data.InventoryItem
import com.example.data.ItemCategory
import com.example.data.PaintColor
import com.example.data.RegionId
import com.example.data.SuspensionTier
import com.example.data.TireType
import com.example.data.VehicleState
import com.example.data.WheelStyle
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class LoadedGameSnapshot(
    val activeCharacter: CharacterId,
    val dante: CharacterState,
    val rogerio: CharacterState,
    val vehicle: VehicleState,
    val inventory: List<InventoryItem>,
    val collectedIds: Set<String>,
    val triggeredEncounters: Set<String>,
    val cash: Int,
    val timeOfDayHours: Float,
    val odometerKm: Float,
    val questStage: Int
)

class GameRepository(private val saveDao: SaveDao) {

    val hasSaveFlow: Flow<SaveSlotEntity?> = saveDao.observePrimarySave()

    suspend fun loadGame(): LoadedGameSnapshot? {
        val entity = saveDao.getPrimarySave() ?: return null
        return runCatching {
            val activeChar = enumValues<CharacterId>().firstOrNull { it.name == entity.activeCharacter }
                ?: CharacterId.DANTE
            val dante = parseCharacter(JSONObject(entity.danteJson), CharacterId.DANTE)
            val rogerio = parseCharacter(JSONObject(entity.rogerioJson), CharacterId.ROGERIO)
            val vehicle = parseVehicle(JSONObject(entity.vehicleJson))
            val inventory = parseInventory(JSONArray(entity.inventoryJson))
            val collected = entity.collectedIds.split(",").filter { it.isNotBlank() }.toSet()
            val encounters = entity.triggeredEncounters.split(",").filter { it.isNotBlank() }.toSet()
            LoadedGameSnapshot(
                activeCharacter = activeChar,
                dante = dante,
                rogerio = rogerio,
                vehicle = vehicle,
                inventory = inventory,
                collectedIds = collected,
                triggeredEncounters = encounters,
                cash = entity.cash,
                timeOfDayHours = entity.timeOfDayHours,
                odometerKm = entity.odometerKm,
                questStage = entity.questStage
            )
        }.getOrNull()
    }

    suspend fun saveGame(snapshot: LoadedGameSnapshot) {
        val entity = SaveSlotEntity(
            slotId = 1,
            activeCharacter = snapshot.activeCharacter.name,
            danteJson = characterToJson(snapshot.dante).toString(),
            rogerioJson = characterToJson(snapshot.rogerio).toString(),
            vehicleJson = vehicleToJson(snapshot.vehicle).toString(),
            inventoryJson = inventoryToJson(snapshot.inventory).toString(),
            collectedIds = snapshot.collectedIds.joinToString(","),
            triggeredEncounters = snapshot.triggeredEncounters.joinToString(","),
            cash = snapshot.cash,
            timeOfDayHours = snapshot.timeOfDayHours,
            odometerKm = snapshot.odometerKm,
            questStage = snapshot.questStage,
            regionName = RegionId.fromZ(snapshot.vehicle.z).title,
            updatedAtMillis = System.currentTimeMillis()
        )
        saveDao.upsertSave(entity)
    }

    suspend fun clearAll() {
        saveDao.clearSaves()
    }

    companion object {
        fun serializeCharacter(c: CharacterState): String = characterToJson(c).toString()
        fun deserializeCharacter(json: String, id: CharacterId): CharacterState =
            runCatching { parseCharacter(JSONObject(json), id) }.getOrElse {
                CharacterState(id, -10f, 0.42f, -203f, 0.2f)
            }

        fun serializeVehicle(v: VehicleState): String = vehicleToJson(v).toString()
        fun deserializeVehicle(json: String): VehicleState =
            runCatching { parseVehicle(JSONObject(json)) }.getOrElse { VehicleState() }

        fun serializeInventory(items: List<InventoryItem>): String = inventoryToJson(items).toString()
        fun deserializeInventory(json: String): List<InventoryItem> =
            runCatching { parseInventory(JSONArray(json)) }.getOrElse { emptyList() }

        private fun characterToJson(c: CharacterState): JSONObject = JSONObject().apply {
            put("x", c.x.toDouble())
            put("y", c.y.toDouble())
            put("z", c.z.toDouble())
            put("heading", c.heading.toDouble())
            put("hunger", c.hunger.toDouble())
            put("thirst", c.thirst.toDouble())
            put("stamina", c.stamina.toDouble())
            put("insideVehicle", c.insideVehicle)
            put("isDriver", c.isDriver)
            put("carryingPart", c.carryingPart?.name ?: "")
        }

        private fun parseCharacter(obj: JSONObject, id: CharacterId): CharacterState {
            val partStr = obj.optString("carryingPart", "")
            val part = enumValues<CarPartType>().firstOrNull { it.name == partStr }
            return CharacterState(
                id = id,
                x = obj.optDouble("x", -10.0).toFloat(),
                y = obj.optDouble("y", 0.0).toFloat(),
                z = obj.optDouble("z", -202.0).toFloat(),
                heading = obj.optDouble("heading", 0.0).toFloat(),
                hunger = obj.optDouble("hunger", 88.0).toFloat(),
                thirst = obj.optDouble("thirst", 84.0).toFloat(),
                stamina = obj.optDouble("stamina", 100.0).toFloat(),
                insideVehicle = obj.optBoolean("insideVehicle", false),
                isDriver = obj.optBoolean("isDriver", false),
                carryingPart = part
            )
        }

        private fun vehicleToJson(v: VehicleState): JSONObject = JSONObject().apply {
            put("x", v.x.toDouble())
            put("y", v.y.toDouble())
            put("z", v.z.toDouble())
            put("heading", v.heading.toDouble())
            put("engineInstalled", v.engineInstalled)
            put("engineHealth", v.engineHealth.toDouble())
            put("batteryInstalled", v.batteryInstalled)
            put("batteryCharge", v.batteryCharge.toDouble())
            put("radiatorInstalled", v.radiatorInstalled)
            put("radiatorHealth", v.radiatorHealth.toDouble())
            put("alternatorInstalled", v.alternatorInstalled)
            put("transmissionHealth", v.transmissionHealth.toDouble())
            put("suspensionHealth", v.suspensionHealth.toDouble())
            put("brakeHealth", v.brakeHealth.toDouble())
            put("headlightHealth", v.headlightHealth.toDouble())
            put("fuelLevel", v.fuelLevel.toDouble())
            put("fuelLeakRate", v.fuelLeakRate.toDouble())
            put("engineTemp", v.engineTemp.toDouble())
            put("tireFlHealth", v.tireFlHealth.toDouble())
            put("tireFrHealth", v.tireFrHealth.toDouble())
            put("tireRlHealth", v.tireRlHealth.toDouble())
            put("tireRrHealth", v.tireRrHealth.toDouble())
            put("paintColor", v.paintColor.name)
            put("wheelStyle", v.wheelStyle.name)
            put("tireType", v.tireType.name)
            put("suspensionTier", v.suspensionTier.name)
            put("engineTier", v.engineTier.name)
            put("roofRackInstalled", v.roofRackInstalled)
            put("auxHeadlightsInstalled", v.auxHeadlightsInstalled)
            put("storageCompartmentInstalled", v.storageCompartmentInstalled)
            put("dashboardDecor", v.dashboardDecor.name)
        }

        private fun parseVehicle(obj: JSONObject): VehicleState = VehicleState(
            x = obj.optDouble("x", -18.0).toFloat(),
            y = obj.optDouble("y", 0.0).toFloat(),
            z = obj.optDouble("z", -195.0).toFloat(),
            heading = obj.optDouble("heading", 0.25).toFloat(),
            engineInstalled = obj.optBoolean("engineInstalled", false),
            engineHealth = obj.optDouble("engineHealth", 0.0).toFloat(),
            batteryInstalled = obj.optBoolean("batteryInstalled", false),
            batteryCharge = obj.optDouble("batteryCharge", 0.0).toFloat(),
            radiatorInstalled = obj.optBoolean("radiatorInstalled", false),
            radiatorHealth = obj.optDouble("radiatorHealth", 0.0).toFloat(),
            alternatorInstalled = obj.optBoolean("alternatorInstalled", false),
            transmissionHealth = obj.optDouble("transmissionHealth", 86.0).toFloat(),
            suspensionHealth = obj.optDouble("suspensionHealth", 82.0).toFloat(),
            brakeHealth = obj.optDouble("brakeHealth", 84.0).toFloat(),
            headlightHealth = obj.optDouble("headlightHealth", 92.0).toFloat(),
            fuelLevel = obj.optDouble("fuelLevel", 18.0).toFloat(),
            fuelLeakRate = obj.optDouble("fuelLeakRate", 0.0).toFloat(),
            engineTemp = obj.optDouble("engineTemp", 45.0).toFloat(),
            tireFlHealth = obj.optDouble("tireFlHealth", 0.0).toFloat(),
            tireFrHealth = obj.optDouble("tireFrHealth", 84.0).toFloat(),
            tireRlHealth = obj.optDouble("tireRlHealth", 80.0).toFloat(),
            tireRrHealth = obj.optDouble("tireRrHealth", 0.0).toFloat(),
            paintColor = enumValues<PaintColor>().firstOrNull { it.name == obj.optString("paintColor") } ?: PaintColor.FADED_OCHRE,
            wheelStyle = enumValues<WheelStyle>().firstOrNull { it.name == obj.optString("wheelStyle") } ?: WheelStyle.STEEL_RIMS,
            tireType = enumValues<TireType>().firstOrNull { it.name == obj.optString("tireType") } ?: TireType.HIGHWAY_TOURING,
            suspensionTier = enumValues<SuspensionTier>().firstOrNull { it.name == obj.optString("suspensionTier") } ?: SuspensionTier.STOCK,
            engineTier = enumValues<EngineTier>().firstOrNull { it.name == obj.optString("engineTier") } ?: EngineTier.STOCK_V6,
            roofRackInstalled = obj.optBoolean("roofRackInstalled", false),
            auxHeadlightsInstalled = obj.optBoolean("auxHeadlightsInstalled", false),
            storageCompartmentInstalled = obj.optBoolean("storageCompartmentInstalled", false),
            dashboardDecor = enumValues<DashboardDecor>().firstOrNull { it.name == obj.optString("dashboardDecor") } ?: DashboardDecor.NONE
        )

        private fun inventoryToJson(items: List<InventoryItem>): JSONArray = JSONArray().apply {
            items.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("category", item.category.name)
                    put("quantity", item.quantity)
                    put("value", item.value)
                    put("partType", item.partType?.name ?: "")
                })
            }
        }

        private fun parseInventory(arr: JSONArray): List<InventoryItem> = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val category = enumValues<ItemCategory>().firstOrNull { it.name == obj.optString("category") }
                    ?: ItemCategory.TOOL
                val partStr = obj.optString("partType", "")
                val part = enumValues<CarPartType>().firstOrNull { it.name == partStr }
                add(
                    InventoryItem(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        category = category,
                        quantity = obj.optInt("quantity", 1),
                        value = obj.optInt("value", 10),
                        partType = part
                    )
                )
            }
        }
    }
}
