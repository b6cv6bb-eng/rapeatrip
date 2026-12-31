package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveEncounter
import com.example.data.ActiveOverlay
import com.example.data.CameraMode
import com.example.data.CarPartType
import com.example.data.CharacterAnimation
import com.example.data.CharacterId
import com.example.data.CharacterState
import com.example.data.DashboardDecor
import com.example.data.DialogueChoice
import com.example.data.DialogueLine
import com.example.data.DriveGear
import com.example.data.EngineTier
import com.example.data.FacialExpression
import com.example.data.GameLanguage
import com.example.data.GameScreenRoute
import com.example.data.GameSettings
import com.example.data.GameSettingsStore
import com.example.data.stringsFor
import com.example.data.InteriorRoomState
import com.example.data.InventoryItem
import com.example.data.ItemCategory
import com.example.data.PaintColor
import com.example.data.RadioChannel
import com.example.data.RegionId
import com.example.data.SuspensionTier
import com.example.data.TireType
import com.example.data.TrafficVehicle
import com.example.data.TurnSignal
import com.example.data.VehicleState
import com.example.data.WheelStyle
import com.example.data.WorldInteractable
import com.example.data.WorldInteractableType
import com.example.data.WorldPedestrian
import com.example.data.cloud.CloudRoadTripSave
import com.example.data.cloud.CloudSaveRepository
import com.example.data.db.GameRepository
import com.example.data.db.LoadedGameSnapshot
import com.example.engine3d.RenderSceneSnapshot
import com.example.engine3d.WorldBuilder
import com.example.engine3d.WorldCollider
import com.example.engine3d.WorldTerrain
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

data class GameHudState(
    val route: GameScreenRoute = GameScreenRoute.TITLE,
    val loadingProgress: Float = 0f,
    val loadingTip: String = "Calibrando setores topográficos...",
    val hasSavedJourney: Boolean = false,
    val savedRegionSummary: String? = null,
    val activeCharacter: CharacterId = CharacterId.DANTE,
    val dante: CharacterState = CharacterState(CharacterId.DANTE, -10f, 0.42f, -203f, 0.2f),
    val rogerio: CharacterState = CharacterState(CharacterId.ROGERIO, -13f, 0.42f, -201f, 0.6f),
    val vehicle: VehicleState = VehicleState(),
    val currentRegion: RegionId = RegionId.HOLLOW_CREEK,
    val cameraMode: CameraMode = CameraMode.FIRST_PERSON,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val cash: Int = 185,
    val timeOfDayHours: Float = 17.8f,
    val odometerKm: Float = 0f,
    val questStage: Int = 0,
    val objectiveText: String = "Explore a Ilha Hollow Creek e recupere peças para montar a Perua 1998",
    val nearbyInteractable: WorldInteractable? = null,
    val isNearVehicle: Boolean = false,
    val canEnterVehicle: Boolean = false,
    val inventory: List<InventoryItem> = defaultStartingInventory(GameLanguage.PT),
    val radioChannels: List<RadioChannel> = defaultRadioChannels(RegionId.HOLLOW_CREEK, GameLanguage.PT),
    val activeRadioIndex: Int = 2,
    val radioOn: Boolean = true,
    val activeEncounter: ActiveEncounter? = null,
    val activeInterior: InteriorRoomState? = null,
    val statusToast: String? = null,
    val isSprinting: Boolean = false,
    val gasPressed: Boolean = false,
    val brakePressed: Boolean = false
)

fun defaultStartingInventory(lang: GameLanguage = GameLanguage.PT): List<InventoryItem> =
    if (lang == GameLanguage.PT) listOf(
        InventoryItem("food_jerky", "Ração de Carne Seca", ItemCategory.FOOD, 2, 12),
        InventoryItem("water_canteen", "Cantil do Deserto", ItemCategory.WATER, 3, 8),
        InventoryItem("tool_wrench", "Chave Soquete 1998", ItemCategory.TOOL, 1, 35),
        InventoryItem("doc_manifest", "Manifesto Clandestino", ItemCategory.MYSTERY, 1, 0)
    ) else listOf(
        InventoryItem("food_jerky", "Beef Jerky Pack", ItemCategory.FOOD, 2, 12),
        InventoryItem("water_canteen", "Desert Canteen", ItemCategory.WATER, 3, 8),
        InventoryItem("tool_wrench", "1998 Socket Wrench", ItemCategory.TOOL, 1, 35),
        InventoryItem("doc_manifest", "Classified Jet Manifest", ItemCategory.MYSTERY, 1, 0)
    )

fun defaultRadioChannels(region: RegionId, lang: GameLanguage = GameLanguage.PT): List<RadioChannel> =
    if (lang == GameLanguage.PT) listOf(
        RadioChannel(
            "98.3 FM",
            "Mojave Classic Rock",
            if (region == RegionId.BLACK_MOUNTAIN) "FRACO" else "LIMPO",
            "\"...cruzando a Rota 66 em 1998 — mantenha o radiador cheio no deserto...\""
        ),
        RadioChannel(
            "101.1 AM",
            "Boletim Rodoviário",
            "MÉDIO",
            "\"Aviso: travessia férrea de Dry Valley ativa; atenção a pedras em Black Mountain.\""
        ),
        RadioChannel(
            "104.7 MHz",
            "FREQUÊNCIA MORTA",
            if (region == RegionId.REDSTONE) "FORTE" else "ESTÁTICA",
            when (region) {
                RegionId.HOLLOW_CREEK -> "\"...ksshh... Voo 74-B abatido na Ilha Hollow Creek... sinal da carga ativo...\""
                RegionId.ROUTE_66 -> "\"...04-19-98... Setor-7 Redstone repetindo portadora... não se aproxime...\""
                RegionId.DRY_VALLEY -> "\"...Dante? ...Rogério? Sinal rebatendo nas minas de Dry Valley...\""
                RegionId.BLACK_MOUNTAIN -> "\"...repetidora travada na bacia de Redstone... interferência em 104.7...\""
                RegionId.REDSTONE -> "\"...ORIGEM DA PORTADORA: SUBSOLO SETOR-7. AUTORIZAÇÃO EXIGIDA...\""
            }
        )
    ) else listOf(
        RadioChannel(
            "98.3 FM",
            "Mojave Classic Rock",
            if (region == RegionId.BLACK_MOUNTAIN) "WEAK" else "CLEAR",
            "\"...cruising through 1998 on Highway 66—keep your coolant topped off out there...\""
        ),
        RadioChannel(
            "101.1 AM",
            "Highway Dispatch",
            "MODERATE",
            "\"Traffic advisory: Dry Valley rail crossing active; rockfall caution near Black Mountain Tunnel.\""
        ),
        RadioChannel(
            "104.7 MHz",
            "DEAD FREQUENCY",
            if (region == RegionId.REDSTONE) "STRONG" else "STATIC",
            when (region) {
                RegionId.HOLLOW_CREEK -> "\"...ksshh... Flight 74-B down on Hollow Creek Island... cargo beacon active...\""
                RegionId.ROUTE_66 -> "\"...04-19-98... Redstone Sector-7 repeating carrier wave... do not approach...\""
                RegionId.DRY_VALLEY -> "\"...Dante? ...Rogério? Signal bouncing off Dry Valley copper shafts...\""
                RegionId.BLACK_MOUNTAIN -> "\"...relay locked on Redstone Federal Basin... frequency bleed at 104.7...\""
                RegionId.REDSTONE -> "\"...CARRIER ORIGIN: SECTOR-7 SUBLEVEL. AUTHORIZATION REQUIRED...\""
            }
        )
    )

class GameViewModel(
    private val repository: GameRepository,
    private val cloudRepository: CloudSaveRepository?,
    private val currentUserId: String,
    private val settingsStore: GameSettingsStore
) : ViewModel() {

    private val _hudState = MutableStateFlow(GameHudState())
    val hudState: StateFlow<GameHudState> = _hudState.asStateFlow()

    val settingsState: StateFlow<GameSettings> = settingsStore.settings

    val cloudSaveState: StateFlow<CloudUiState<CloudRoadTripSave?>> =
        if (cloudRepository == null) {
            MutableStateFlow(CloudUiState.Success(null))
        } else {
            cloudRepository.observePrimarySave(currentUserId)
                .map<CloudRoadTripSave?, CloudUiState<CloudRoadTripSave?>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w("GameVM", "Error observing cloud road trip save", rootError)
                    emit(CloudUiState.Error(rootError.message ?: "Cloud save unavailable"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    @Volatile var joyX: Float = 0f
    @Volatile var joyY: Float = 0f
    @Volatile var cameraOrbitYaw: Float = 0f
    @Volatile var cameraPitch: Float = 0f
    @Volatile private var gasInput: Boolean = false
    @Volatile private var brakeInput: Boolean = false
    @Volatile private var sprintInput: Boolean = false

    private val isPt: Boolean get() = settingsState.value.language == GameLanguage.PT

    private val simLock = Any()
    private var dante = CharacterState(CharacterId.DANTE, -10f, WorldTerrain.terrainHeight(-10f, -203f), -203f, 0.2f)
    private var rogerio = CharacterState(CharacterId.ROGERIO, -13f, WorldTerrain.terrainHeight(-13f, -201f), -201f, 0.5f)
    private var activeChar = CharacterId.DANTE
    private var vehicle = VehicleState(
        x = -18f,
        y = WorldTerrain.terrainHeight(-18f, -195f),
        z = -195f,
        heading = 0.25f
    )
    private var interactables = WorldBuilder.createInitialInteractables().toMutableList()
    private var traffic = WorldBuilder.createInitialTraffic().toMutableList()
    private var pedestrians = WorldBuilder.createInitialPedestrians().toMutableList()
    private val colliders: List<WorldCollider> = WorldBuilder.buildStaticWorldChunks().second
    private val triggeredEncounters = mutableSetOf<String>()

    private var cash = 185
    private var timeOfDay = 17.8f
    private var odometerKm = 0f
    private var questStage = 0
    private var inventory = defaultStartingInventory(settingsStore.settings.value.language).toMutableList()
    private var cameraMode = CameraMode.FIRST_PERSON
    private var activeOverlay = ActiveOverlay.NONE
    private var timedAnimRemaining = 0f
    private var hudSyncAccum = 0f
    private var autoSaveAccum = 0f

    init {
        viewModelScope.launch {
            repository.hasSaveFlow.collect { localSave ->
                val cloudData = (cloudSaveState.value as? CloudUiState.Success)?.data
                val summary = when {
                    cloudData != null -> "${cloudData.regionName} • ${"%.1f".format(cloudData.odometerKm)} km"
                    localSave != null -> "${"%.1f".format(localSave.odometerKm)} km saved"
                    else -> null
                }
                _hudState.update {
                    it.copy(
                        hasSavedJourney = localSave != null || cloudData != null,
                        savedRegionSummary = summary
                    )
                }
            }
        }
        viewModelScope.launch {
            cloudSaveState.collect { state ->
                val cloudData = (state as? CloudUiState.Success)?.data
                if (cloudData != null) {
                    _hudState.update {
                        it.copy(
                            hasSavedJourney = true,
                            savedRegionSummary = "${cloudData.regionName} • ${"%.1f".format(cloudData.odometerKm)} km"
                        )
                    }
                }
            }
        }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsStore.update(transform)
        synchronized(simLock) {
            val active = if (activeChar == CharacterId.DANTE) dante else rogerio
            if (active.insideVehicle) {
                cameraMode = if (settingsState.value.firstPersonDriving) CameraMode.FIRST_PERSON else CameraMode.CHASE
            }
        }
        syncHudNow()
    }

    fun resetSettings() {
        settingsStore.resetDefaults()
        syncHudNow()
    }

    fun startNewJourney() {
        viewModelScope.launch {
            repository.clearAll()
            cloudRepository?.deleteRoadTrip(currentUserId)
            resetWorldState()
            syncHudNow()
            _hudState.update { it.copy(route = GameScreenRoute.INTRO_FLIGHT) }
        }
    }

    fun finishPlaneIntro() {
        viewModelScope.launch {
            val msg = if (isPt) {
                "Reconstruindo telemetria da queda na Ilha de Hollow Creek..."
            } else {
                "Reconstructing flight telemetry from Hollow Creek Island crash site..."
            }
            runLoadingSequence(msg)
        }
    }

    fun continueJourney() {
        viewModelScope.launch {
            val cloud = cloudRepository?.getPrimarySaveOnce(currentUserId)?.getOrNull()
                ?.let { CloudSaveRepository.toLoadedSnapshot(it) }
            val saved = cloud ?: repository.loadGame()
            if (saved != null) {
                synchronized(simLock) {
                    activeChar = saved.activeCharacter
                    dante = saved.dante.copy(y = WorldTerrain.terrainHeight(saved.dante.x, saved.dante.z))
                    rogerio = saved.rogerio.copy(y = WorldTerrain.terrainHeight(saved.rogerio.x, saved.rogerio.z))
                    vehicle = saved.vehicle.copy(y = WorldTerrain.terrainHeight(saved.vehicle.x, saved.vehicle.z))
                    inventory = saved.inventory.toMutableList()
                    interactables = WorldBuilder.createInitialInteractables().map { item ->
                        if (saved.collectedIds.contains(item.id)) item.copy(collected = true) else item
                    }.toMutableList()
                    triggeredEncounters.clear()
                    triggeredEncounters.addAll(saved.triggeredEncounters)
                    cash = saved.cash
                    timeOfDay = saved.timeOfDayHours
                    odometerKm = saved.odometerKm
                    questStage = saved.questStage
                    activeOverlay = ActiveOverlay.NONE
                    val active = if (activeChar == CharacterId.DANTE) dante else rogerio
                    cameraMode = if (active.insideVehicle && !settingsState.value.firstPersonDriving) {
                        CameraMode.CHASE
                    } else {
                        CameraMode.FIRST_PERSON
                    }
                    cameraOrbitYaw = 0f
                    cameraPitch = 0f
                }
                syncHudNow()
                val tip = if (isPt) {
                    "Restaurando diário de 1998 — ${RegionId.fromZ(vehicle.z).title}..."
                } else {
                    "Restoring 1998 road log — ${RegionId.fromZ(vehicle.z).title}..."
                }
                runLoadingSequence(tip)
            } else {
                startNewJourney()
            }
        }
    }

    private suspend fun runLoadingSequence(tip: String) {
        val localizedTips = stringsFor(settingsState.value.language).worldLoadTips
        val tips = listOf(tip) + localizedTips
        _hudState.update { it.copy(route = GameScreenRoute.LOADING, loadingProgress = 0.05f, loadingTip = tips[0]) }
        for (i in 1..20) {
            delay(60L)
            val p = i / 20f
            val tipIdx = (i / 6).coerceAtMost(tips.lastIndex)
            _hudState.update { it.copy(loadingProgress = p, loadingTip = tips[tipIdx]) }
        }
        _hudState.update { it.copy(route = GameScreenRoute.PLAYING) }
        if (!triggeredEncounters.contains("intro_crash")) {
            triggeredEncounters.add("intro_crash")
            val enc = if (isPt) {
                ActiveEncounter(
                    id = "intro_crash",
                    title = "DESTROÇOS NA ILHA HOLLOW CREEK — 1998",
                    region = RegionId.HOLLOW_CREEK,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "Conseguimos pousar na ilha antes da turbina explodir. A carga clandestina continua trancada nos destroços, mas o jato morreu.", FacialExpression.STRESSED),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Olha o lado bom, piloto: estamos vivos e ali no hangar tem uma perua 1998 desmontada!", FacialExpression.AMUSED),
                        DialogueLine("Dante", CharacterId.DANTE, "Se acharmos o motor, radiador, bateria e duas rodas em volta da pista, montamos ela e seguimos até Redstone.", FacialExpression.FOCUSED)
                    ),
                    choices = listOf(
                        DialogueChoice("Procurar peças da perua", "1ª Pessoa Ativa", "close")
                    )
                )
            } else {
                ActiveEncounter(
                    id = "intro_crash",
                    title = "HOLLOW CREEK ISLAND CRASH SITE — 1998",
                    region = RegionId.HOLLOW_CREEK,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "We put the jet down on the island before the turbine blew. The clandestine cargo is still locked, but the plane is done.", FacialExpression.STRESSED),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Look on the bright side, captain—we're breathing, and there's a stripped '98 station wagon by that hangar!", FacialExpression.AMUSED),
                        DialogueLine("Dante", CharacterId.DANTE, "If we scavenge the engine, radiator, battery, and two wheels around the airstrip, we can rebuild it and drive to Redstone.", FacialExpression.FOCUSED)
                    ),
                    choices = listOf(
                        DialogueChoice("Scavenge wagon parts", "First-Person Ready", "close")
                    )
                )
            }
            showEncounter(enc)
        }
    }

    private fun resetWorldState() {
        synchronized(simLock) {
            activeChar = CharacterId.DANTE
            dante = CharacterState(CharacterId.DANTE, -10f, WorldTerrain.terrainHeight(-10f, -203f), -203f, 0.2f)
            rogerio = CharacterState(CharacterId.ROGERIO, -13f, WorldTerrain.terrainHeight(-13f, -201f), -201f, 0.5f)
            vehicle = VehicleState(
                x = -18f,
                y = WorldTerrain.terrainHeight(-18f, -195f),
                z = -195f,
                heading = 0.25f
            )
            interactables = WorldBuilder.createInitialInteractables().toMutableList()
            traffic = WorldBuilder.createInitialTraffic().toMutableList()
            pedestrians = WorldBuilder.createInitialPedestrians().toMutableList()
            triggeredEncounters.clear()
            inventory = defaultStartingInventory(settingsState.value.language).toMutableList()
            cash = 185
            timeOfDay = 17.8f
            odometerKm = 0f
            questStage = 0
            cameraMode = CameraMode.FIRST_PERSON
            cameraOrbitYaw = 0f
            cameraPitch = 0f
            activeOverlay = ActiveOverlay.NONE
        }
    }

    fun getRenderSnapshot(): RenderSceneSnapshot = synchronized(simLock) {
        RenderSceneSnapshot(
            dante = dante,
            rogerio = rogerio,
            activeCharacter = activeChar,
            vehicle = vehicle,
            interactables = interactables.toList(),
            traffic = traffic.toList(),
            pedestrians = pedestrians.toList(),
            cameraMode = cameraMode,
            activeOverlay = activeOverlay,
            timeOfDayHours = timeOfDay,
            cameraOrbitYaw = cameraOrbitYaw,
            cameraPitch = cameraPitch,
            drawDistanceZ = settingsState.value.graphicsQuality.drawDistanceZ
        )
    }

    fun setJoystick(x: Float, y: Float) {
        joyX = x.coerceIn(-1f, 1f)
        joyY = y.coerceIn(-1f, 1f)
    }

    fun setGasPressed(pressed: Boolean) {
        gasInput = pressed
        _hudState.update { it.copy(gasPressed = pressed) }
    }

    fun setBrakePressed(pressed: Boolean) {
        brakeInput = pressed
        _hudState.update { it.copy(brakePressed = pressed) }
    }

    fun toggleSprint() {
        sprintInput = !sprintInput
        _hudState.update { it.copy(isSprinting = sprintInput) }
    }

    fun addCameraLook(deltaYaw: Float, deltaPitch: Float) {
        synchronized(simLock) {
            val active = if (activeChar == CharacterId.DANTE) dante else rogerio
            if (!active.insideVehicle && cameraMode == CameraMode.FIRST_PERSON) {
                val updated = active.copy(heading = active.heading + deltaYaw)
                if (activeChar == CharacterId.DANTE) dante = updated else rogerio = updated
                cameraPitch = (cameraPitch + deltaPitch).coerceIn(-0.68f, 0.72f)
            } else {
                cameraOrbitYaw = (cameraOrbitYaw + deltaYaw).coerceIn(-1.9f, 1.9f)
                cameraPitch = (cameraPitch + deltaPitch).coerceIn(-0.42f, 0.55f)
            }
        }
    }

    fun addCameraOrbit(deltaYaw: Float) {
        addCameraLook(deltaYaw, 0f)
    }

    fun resetCameraOrbit() {
        cameraOrbitYaw = 0f
        cameraPitch = 0f
    }

    fun stepSimulation(dt: Float) {
        var shouldSync = false
        var shouldAutoSave = false
        var encounterToOpen: ActiveEncounter? = null

        synchronized(simLock) {
            if (activeOverlay != ActiveOverlay.NONE &&
                activeOverlay != ActiveOverlay.UNDER_HOOD_REPAIR &&
                activeOverlay != ActiveOverlay.CUSTOMIZATION
            ) {
                return
            }

            // Advance world clock (respects TimeCycleSpeed setting)
            val timeMult = settingsState.value.timeCycleSpeed.multiplier
            timeOfDay = (timeOfDay + dt * 0.0045f * timeMult) % 24f

            if (timedAnimRemaining > 0f) {
                timedAnimRemaining = (timedAnimRemaining - dt).coerceAtLeast(0f)
            }

            val controlled = if (activeChar == CharacterId.DANTE) dante else rogerio

            if (controlled.insideVehicle) {
                stepVehiclePhysics(dt)
                syncCharactersInVehicle(dt)
            } else {
                stepOnFootMovement(dt)
                stepCompanionFollow(dt)
            }

            stepTraffic(dt)
            stepPedestrians(dt)

            // Check regional story triggers
            val reg = RegionId.fromZ(vehicle.z)
            if (reg == RegionId.ROUTE_66 && !triggeredEncounters.contains("enter_r66")) {
                triggeredEncounters.add("enter_r66")
                questStage = maxOf(questStage, 2)
                encounterToOpen = if (isPt) ActiveEncounter(
                    id = "enter_r66",
                    title = "ESTRADA PARA O NADA — ROTA 66",
                    region = RegionId.ROUTE_66,
                    lines = listOf(
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Ouve esse motor roncar! Falei que meu conserto era nível oficina de luxo. Próxima parada: Starlight Diner.", FacialExpression.AMUSED),
                        DialogueLine("Dante", CharacterId.DANTE, "De olho na temperatura e no combustível. A queda do avião não foi acidente — alguém derrubou nosso transponder de Redstone.", FacialExpression.FOCUSED)
                    )
                ) else ActiveEncounter(
                    id = "enter_r66",
                    title = "HIGHWAY TO NOWHERE — ROUTE 66",
                    region = RegionId.ROUTE_66,
                    lines = listOf(
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Hear that engine purr! Told you my wrench work was museum-grade. Next stop: Starlight Diner for cherry pie.", FacialExpression.AMUSED),
                        DialogueLine("Dante", CharacterId.DANTE, "Keep your eyes on the temperature gauge and fuel. Someone jammed our transponder from Redstone.", FacialExpression.FOCUSED)
                    )
                )
            } else if (reg == RegionId.DRY_VALLEY && !triggeredEncounters.contains("enter_dv")) {
                triggeredEncounters.add("enter_dv")
                questStage = maxOf(questStage, 3)
                encounterToOpen = if (isPt) ActiveEncounter(
                    id = "enter_dv",
                    title = "CIDADE MINERADORA DE DRY VALLEY",
                    region = RegionId.DRY_VALLEY,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "Dry Valley. Antes de subir Black Mountain Pass, melhor revisar a suspensão e os freios na oficina.", FacialExpression.CALM),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Deixa o mecânico comigo. Garanto desconto nas peças e ainda descubro sobre a carga secreta.", FacialExpression.AMUSED)
                    )
                ) else ActiveEncounter(
                    id = "enter_dv",
                    title = "DRY VALLEY MINING TOWN",
                    region = RegionId.DRY_VALLEY,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "Dry Valley. Before we climb Black Mountain Pass, let's tune the suspension and brakes at the garage.", FacialExpression.CALM),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Leave the mechanic to me. I'll get a fair discount and ask around about the convoy.", FacialExpression.AMUSED)
                    )
                )
            } else if (reg == RegionId.BLACK_MOUNTAIN && !triggeredEncounters.contains("enter_bm")) {
                triggeredEncounters.add("enter_bm")
                questStage = maxOf(questStage, 4)
                encounterToOpen = if (isPt) ActiveEncounter(
                    id = "enter_bm",
                    title = "BLACK MOUNTAIN PASS",
                    region = RegionId.BLACK_MOUNTAIN,
                    lines = listOf(
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Olha esse desfiladeiro! Se o radiador ferver nessas curvas, vamos ter que empurrar a perua.", FacialExpression.SURPRISED),
                        DialogueLine("Dante", CharacterId.DANTE, "Mão firme no volante pela ponte e pelo túnel. Redstone fica logo após a descida.", FacialExpression.FOCUSED)
                    )
                ) else ActiveEncounter(
                    id = "enter_bm",
                    title = "BLACK MOUNTAIN PASS",
                    region = RegionId.BLACK_MOUNTAIN,
                    lines = listOf(
                        DialogueLine("Rogério", CharacterId.ROGERIO, "Whoa—look at that canyon drop! If our radiator boils over on these switchbacks, we're walking.", FacialExpression.SURPRISED),
                        DialogueLine("Dante", CharacterId.DANTE, "Stay smooth through the bridge and ridge tunnel. Redstone Basin lies right beyond the summit.", FacialExpression.FOCUSED)
                    )
                )
            } else if (reg == RegionId.REDSTONE && !triggeredEncounters.contains("enter_rs")) {
                triggeredEncounters.add("enter_rs")
                questStage = maxOf(questStage, 5)
                encounterToOpen = if (isPt) ActiveEncounter(
                    id = "enter_rs",
                    title = "METRÓPOLE DE REDSTONE",
                    region = RegionId.REDSTONE,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "Chegamos em Redstone. A torre verde no fim da avenida — Complexo Setor-7 — é a origem dos 104.7 MHz.", FacialExpression.FOCUSED),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "De um avião em chamas na ilha até uma base secreta numa perua 1998. Vamos até o portão do Setor-7.", FacialExpression.AMUSED)
                    )
                ) else ActiveEncounter(
                    id = "enter_rs",
                    title = "REDSTONE METROPOLIS",
                    region = RegionId.REDSTONE,
                    lines = listOf(
                        DialogueLine("Dante", CharacterId.DANTE, "We made it to Redstone. That green tower at the south end — Sector-7 Complex — is broadcasting 104.7 MHz.", FacialExpression.FOCUSED),
                        DialogueLine("Rogério", CharacterId.ROGERIO, "From a burning jet on an island to a black-site in a '98 station wagon. Let's roll up to the Sector-7 Gate.", FacialExpression.AMUSED)
                    )
                )
            }

            hudSyncAccum += dt
            if (hudSyncAccum >= 0.08f) {
                hudSyncAccum = 0f
                shouldSync = true
            }

            autoSaveAccum += dt
            if (autoSaveAccum >= 18f) {
                autoSaveAccum = 0f
                shouldAutoSave = true
            }
        }

        if (shouldSync) syncHudNow()
        if (shouldAutoSave) saveGameAsync()
        encounterToOpen?.let { showEncounter(it) }
    }

    private fun stepOnFootMovement(dt: Float) {
        var c = if (activeChar == CharacterId.DANTE) dante else rogerio
        val mag = hypot(joyX, joyY)

        if (mag > 0.12f) {
            val sprinting = sprintInput && c.stamina > 8f && c.carryingPart == null
            val moveSpeed = when {
                c.carryingPart != null -> 3.0f
                sprinting -> 6.8f
                else -> 4.1f
            }
            val forward = -joyY
            val strafe = joyX

            val isFp = cameraMode == CameraMode.FIRST_PERSON
            val camDir = if (isFp) c.heading else (c.heading + cameraOrbitYaw)
            val worldMoveX = (sin(camDir) * forward + cos(camDir) * strafe) * moveSpeed * dt
            val worldMoveZ = (cos(camDir) * forward - sin(camDir) * strafe) * moveSpeed * dt

            var nx = (c.x + worldMoveX).coerceIn(-WorldTerrain.WORLD_HALF_X + 6f, WorldTerrain.WORLD_HALF_X - 6f)
            var nz = (c.z + worldMoveZ).coerceIn(WorldTerrain.WORLD_MIN_Z + 8f, WorldTerrain.WORLD_MAX_Z - 12f)

            // Resolve collisions against buildings and vehicle
            val (rx, rz) = resolveCollisions(nx, nz, 0.55f, includeVehicle = true)
            nx = rx; nz = rz

            val ny = WorldTerrain.terrainHeight(nx, nz)
            val anim = when {
                c.carryingPart != null -> CharacterAnimation.CARRY
                sprinting -> CharacterAnimation.RUN
                else -> CharacterAnimation.WALK
            }
            val newStamina = if (sprinting) (c.stamina - dt * 11f).coerceAtLeast(0f) else (c.stamina + dt * 6f).coerceAtMost(100f)
            val updatedHeading = if (isFp) {
                c.heading
            } else {
                val newHeading = atan2(worldMoveX, worldMoveZ)
                lerpAngle(c.heading, newHeading, (dt * 10f).coerceIn(0f, 1f))
            }
            c = c.copy(
                x = nx, y = ny, z = nz,
                heading = updatedHeading,
                speed = moveSpeed * mag,
                animation = anim,
                animPhase = c.animPhase + dt,
                stamina = newStamina
            )
            if (!isFp) {
                cameraOrbitYaw *= (1f - dt * 1.4f).coerceIn(0f, 1f)
            }
        } else {
            val anim = when {
                timedAnimRemaining > 0f -> c.animation
                c.carryingPart != null -> CharacterAnimation.CARRY
                else -> CharacterAnimation.IDLE
            }
            c = c.copy(
                speed = 0f,
                animation = anim,
                animPhase = c.animPhase + dt,
                stamina = (c.stamina + dt * 12f).coerceAtMost(100f)
            )
        }

        // Gradual hunger/thirst survival tick
        c = c.copy(
            hunger = (c.hunger - dt * 0.045f).coerceAtLeast(0f),
            thirst = (c.thirst - dt * 0.06f).coerceAtLeast(0f)
        )

        if (activeChar == CharacterId.DANTE) dante = c else rogerio = c
    }

    private fun stepCompanionFollow(dt: Float) {
        val leader = if (activeChar == CharacterId.DANTE) dante else rogerio
        var partner = if (activeChar == CharacterId.DANTE) rogerio else dante

        if (partner.insideVehicle) return

        val dx = leader.x - partner.x
        val dz = leader.z - partner.z
        val dist = hypot(dx, dz)
        if (dist > 3.2f) {
            val followSpeed = if (dist > 8f) 5.5f else 3.6f
            val nx = partner.x + (dx / dist) * followSpeed * dt
            val nz = partner.z + (dz / dist) * followSpeed * dt
            val ny = WorldTerrain.terrainHeight(nx, nz)
            val heading = atan2(dx, dz)
            partner = partner.copy(
                x = nx, y = ny, z = nz,
                heading = lerpAngle(partner.heading, heading, (dt * 8f).coerceIn(0f, 1f)),
                speed = followSpeed,
                animation = if (followSpeed > 4.8f) CharacterAnimation.RUN else CharacterAnimation.WALK,
                animPhase = partner.animPhase + dt
            )
        } else {
            partner = partner.copy(
                speed = 0f,
                animation = if (timedAnimRemaining > 0f && partner.animation == CharacterAnimation.TALK) CharacterAnimation.TALK else CharacterAnimation.IDLE,
                animPhase = partner.animPhase + dt
            )
        }

        if (activeChar == CharacterId.DANTE) rogerio = partner else dante = partner
    }

    private fun stepVehiclePhysics(dt: Float) {
        var v = vehicle
        val driverBonus = if (activeChar == CharacterId.DANTE) 1.0f else 0.92f
        val fuelEco = if (activeChar == CharacterId.DANTE) 0.80f else 1.0f

        // Check drivability & fuel/battery/overheat
        if (!v.isDrivable || v.engineTemp > 112f) {
            v = v.copy(
                engineRunning = false,
                speed = v.speed * (1f - dt * 2.5f).coerceAtLeast(0f),
                engineTemp = (v.engineTemp - dt * 3.5f).coerceAtLeast(45f)
            )
            vehicle = v
            return
        }

        val steerScale = settingsState.value.steeringSensitivity
        val targetSteer = (-joyX * 0.44f * steerScale).coerceIn(-0.55f, 0.55f)
        val steer = v.steerAngle + (targetSteer - v.steerAngle) * (dt * 8f).coerceIn(0f, 1f)

        val onRoad = WorldTerrain.isOnRoad(v.x, v.z)
        val surfaceGrip = if (onRoad) {
            v.tireType.gripMultiplier * (0.65f + 0.35f * (v.averageTireHealth / 100f))
        } else {
            v.tireType.offroadBonus * (0.60f + 0.40f * (v.averageTireHealth / 100f))
        }

        val maxSpeed = (29f + v.engineTier.topSpeedBonus) * (0.65f + 0.35f * (v.engineHealth / 100f)) *
            (if (onRoad) 1.0f else 0.72f * v.tireType.offroadBonus)

        val hSin = sin(v.heading)
        val hCos = cos(v.heading)
        // Slope grade along heading
        val aheadY = WorldTerrain.terrainHeight(v.x + hSin * 2.0f, v.z + hCos * 2.0f)
        val behindY = WorldTerrain.terrainHeight(v.x - hSin * 2.0f, v.z - hCos * 2.0f)
        val slopeSin = ((aheadY - behindY) / 4.0f).coerceIn(-0.45f, 0.45f)

        var accel = 0f
        var braking = false
        var gear = v.gear

        if (gasInput) {
            gear = DriveGear.DRIVE
            val power = 11.5f * v.engineTier.powerMultiplier * (0.55f + 0.45f * (v.engineHealth / 100f)) * (0.7f + 0.3f * (v.transmissionHealth / 100f))
            accel += power * surfaceGrip.coerceAtMost(1.25f)
        }
        if (brakeInput) {
            braking = true
            if (v.speed > 0.8f) {
                accel -= (18f * (0.5f + 0.5f * (v.brakeHealth / 100f)))
            } else {
                gear = DriveGear.REVERSE
                accel -= 6.5f
            }
        }
        if (!gasInput && !brakeInput) {
            // Rolling drag + engine braking
            accel -= v.speed * (if (onRoad) 0.38f else 0.85f)
        }

        // Gravity on mountain slopes
        accel -= slopeSin * 9.8f

        var newSpeed = (v.speed + accel * dt).coerceIn(-11f, maxSpeed)
        if (!gasInput && !brakeInput && abs(newSpeed) < 0.15f) {
            newSpeed = 0f
            gear = DriveGear.PARK
        }

        // Steering kinematics (bicycle model)
        val turnFactor = (newSpeed / 3.2f).coerceIn(-1.2f, 1.2f) * driverBonus
        val newHeading = v.heading + steer * turnFactor * dt * 1.45f

        val nxSin = sin(newHeading)
        val nxCos = cos(newHeading)
        var nx = (v.x + nxSin * newSpeed * dt).coerceIn(-WorldTerrain.WORLD_HALF_X + 8f, WorldTerrain.WORLD_HALF_X - 8f)
        var nz = (v.z + nxCos * newSpeed * dt).coerceIn(WorldTerrain.WORLD_MIN_Z + 10f, WorldTerrain.WORLD_MAX_Z - 14f)

        val (resolvedX, resolvedZ) = resolveCollisions(nx, nz, 1.85f, includeVehicle = false)
        if (abs(resolvedX - nx) > 0.05f || abs(resolvedZ - nz) > 0.05f) {
            // Impact damage on collision!
            if (abs(newSpeed) > 6f) {
                v = v.copy(
                    radiatorHealth = (v.radiatorHealth - 6f).coerceAtLeast(15f),
                    headlightHealth = (v.headlightHealth - 8f).coerceAtLeast(20f),
                    suspensionHealth = (v.suspensionHealth - 4f).coerceAtLeast(20f)
                )
            }
            newSpeed *= -0.25f
        }
        nx = resolvedX; nz = resolvedZ

        val ny = WorldTerrain.terrainHeight(nx, nz)
        // Body pitch (slope + accel squat) & roll (cornering)
        val targetPitch = -Math.toDegrees(slopeSin.toDouble()).toFloat() - accel * 0.18f
        val targetRoll = -steer * newSpeed * 0.24f / v.suspensionTier.dampingBonus

        // Fuel, Battery, Temperature, Wear
        val fuelBurn = (0.015f + abs(newSpeed) * 0.0085f + v.fuelLeakRate) * fuelEco * dt
        val newFuel = (v.fuelLevel - fuelBurn).coerceAtLeast(0f)

        val batteryDelta = if (v.alternatorInstalled && v.engineRunning) {
            if (v.headlightsOn) 0.15f * dt else 0.45f * dt
        } else {
            -(if (v.headlightsOn) 0.38f else 0.12f) * dt
        }
        val newBattery = (v.batteryCharge + batteryDelta).coerceIn(0f, 100f)

        val heatGen = (abs(newSpeed) * 0.14f + maxOf(0f, slopeSin) * 18f) * (1.45f - 0.65f * (v.radiatorHealth / 100f))
        val targetTemp = 72f + heatGen
        val newTemp = v.engineTemp + (targetTemp - v.engineTemp) * dt * 0.15f

        val wearScale = if (onRoad) 0.004f else 0.018f
        val distMeters = abs(newSpeed) * dt
        odometerKm += distMeters / 1000f

        vehicle = v.copy(
            x = nx,
            y = ny,
            z = nz,
            heading = newHeading,
            speed = newSpeed,
            steerAngle = steer,
            rpm = 850f + abs(newSpeed) * 145f,
            wheelSpin = v.wheelSpin + (newSpeed * dt) / 0.36f,
            pitch = v.pitch + (targetPitch - v.pitch) * (dt * 7f).coerceIn(0f, 1f),
            roll = v.roll + (targetRoll - v.roll) * (dt * 7f).coerceIn(0f, 1f),
            gear = gear,
            engineRunning = true,
            brakeLightsOn = braking,
            fuelLevel = newFuel,
            batteryCharge = newBattery,
            engineTemp = newTemp,
            tireFlHealth = (v.tireFlHealth - distMeters * wearScale * 0.12f).coerceAtLeast(8f),
            tireFrHealth = (v.tireFrHealth - distMeters * wearScale * 0.12f).coerceAtLeast(8f),
            tireRlHealth = (v.tireRlHealth - distMeters * wearScale * 0.12f).coerceAtLeast(8f),
            tireRrHealth = (v.tireRrHealth - distMeters * wearScale * 0.12f).coerceAtLeast(8f),
            suspensionHealth = (v.suspensionHealth - distMeters * wearScale * 0.08f).coerceAtLeast(15f)
        )
    }

    private fun syncCharactersInVehicle(dt: Float) {
        val v = vehicle
        val hSin = sin(v.heading)
        val hCos = cos(v.heading)
        val seatY = v.y + v.suspensionTier.rideHeight + 0.16f

        val driverPos = Pair(v.x - hCos * 0.42f + hSin * 0.16f, v.z + hSin * 0.42f + hCos * 0.16f)
        val passPos = Pair(v.x + hCos * 0.42f + hSin * 0.16f, v.z - hSin * 0.42f + hCos * 0.16f)

        val danteIsDriver = activeChar == CharacterId.DANTE
        val dPos = if (danteIsDriver) driverPos else passPos
        val rPos = if (!danteIsDriver) driverPos else passPos

        dante = dante.copy(
            x = dPos.first, y = seatY, z = dPos.second, heading = v.heading,
            insideVehicle = true, isDriver = danteIsDriver,
            animation = if (danteIsDriver) CharacterAnimation.DRIVE else CharacterAnimation.SIT,
            animPhase = dante.animPhase + dt,
            hunger = (dante.hunger - dt * 0.03f).coerceAtLeast(0f),
            thirst = (dante.thirst - dt * 0.04f).coerceAtLeast(0f)
        )
        rogerio = rogerio.copy(
            x = rPos.first, y = seatY, z = rPos.second, heading = v.heading,
            insideVehicle = true, isDriver = !danteIsDriver,
            animation = if (!danteIsDriver) CharacterAnimation.DRIVE else CharacterAnimation.SIT,
            animPhase = rogerio.animPhase + dt,
            hunger = (rogerio.hunger - dt * 0.03f).coerceAtLeast(0f),
            thirst = (rogerio.thirst - dt * 0.04f).coerceAtLeast(0f)
        )
    }

    private fun stepTraffic(dt: Float) {
        for (car in traffic) {
            val dir = if (abs(car.heading) < 1.2f) 1f else -1f
            car.z += dir * car.speed * dt
            if (car.z > 2060f) car.z = 160f
            if (car.z < 150f) car.z = 2050f
            car.x = WorldTerrain.roadCenterX(car.z) + car.laneOffset
            val slopeTan = WorldTerrain.roadSlopeTangent(car.z)
            car.heading = if (dir > 0f) atan2(slopeTan, 1f) else (Math.PI.toFloat() + atan2(slopeTan, 1f))
        }
    }

    private fun stepPedestrians(dt: Float) {
        for (p in pedestrians) {
            p.x += sin(p.heading) * 1.15f * dt
            p.z += cos(p.heading) * 1.15f * dt
            if (hypot(p.x - p.baseX, p.z - p.baseZ) > p.patrolRadius) {
                p.heading += 2.2f
            }
        }
    }

    private fun resolveCollisions(nx: Float, nz: Float, radius: Float, includeVehicle: Boolean): Pair<Float, Float> {
        var rx = nx
        var rz = nz
        for (col in colliders) {
            val dx = rx - col.x
            val dz = rz - col.z
            val ox = (col.halfX + radius) - abs(dx)
            val oz = (col.halfZ + radius) - abs(dz)
            if (ox > 0f && oz > 0f) {
                if (ox < oz) {
                    rx += if (dx >= 0f) ox else -ox
                } else {
                    rz += if (dz >= 0f) oz else -oz
                }
            }
        }
        if (includeVehicle) {
            val dx = rx - vehicle.x
            val dz = rz - vehicle.z
            val ox = 1.15f + radius - abs(dx)
            val oz = 2.25f + radius - abs(dz)
            if (ox > 0f && oz > 0f) {
                if (ox < oz) rx += if (dx >= 0f) ox else -ox
                else rz += if (dz >= 0f) oz else -oz
            }
        }
        return Pair(rx, rz)
    }

    fun switchCharacter() {
        synchronized(simLock) {
            activeChar = if (activeChar == CharacterId.DANTE) CharacterId.ROGERIO else CharacterId.DANTE
            val c = if (activeChar == CharacterId.DANTE) dante else rogerio
            if (c.insideVehicle) {
                syncCharactersInVehicle(0.016f)
            }
        }
        val who = activeChar
        postToast(if (isPt) "Controlando ${who.fullName}" else "Controlling ${who.fullName}")
        syncHudNow()
    }

    fun toggleEnterExitVehicle() {
        var msg: String? = null
        synchronized(simLock) {
            val active = if (activeChar == CharacterId.DANTE) dante else rogerio
            if (active.insideVehicle) {
                if (abs(vehicle.speed) > 2.5f) {
                    msg = if (isPt) "Freie a Perua antes de sair!" else "Slow the Station Wagon down before exiting!"
                } else {
                    val hSin = sin(vehicle.heading)
                    val hCos = cos(vehicle.heading)
                    val exitDX = vehicle.x - hCos * 2.1f
                    val exitDZ = vehicle.z + hSin * 2.1f
                    val exitRX = vehicle.x + hCos * 2.1f
                    val exitRZ = vehicle.z - hSin * 2.1f
                    vehicle = vehicle.copy(speed = 0f, gear = DriveGear.PARK, driverDoorOpen = true, passengerDoorOpen = true)
                    dante = dante.copy(
                        x = exitDX, y = WorldTerrain.terrainHeight(exitDX, exitDZ), z = exitDZ,
                        insideVehicle = false, isDriver = false, animation = CharacterAnimation.ENTER_EXIT
                    )
                    rogerio = rogerio.copy(
                        x = exitRX, y = WorldTerrain.terrainHeight(exitRX, exitRZ), z = exitRZ,
                        insideVehicle = false, isDriver = false, animation = CharacterAnimation.ENTER_EXIT
                    )
                    timedAnimRemaining = 0.7f
                    cameraMode = CameraMode.FIRST_PERSON
                    cameraOrbitYaw = 0f
                    cameraPitch = 0f
                    msg = if (isPt) "Saiu da Perua 1998" else "Exited Station Wagon"
                }
            } else {
                val dist = hypot(active.x - vehicle.x, active.z - vehicle.z)
                if (dist <= 5.5f) {
                    if (active.carryingPart != null) {
                        installCarriedPartInternal()
                        return
                    }
                    if (!vehicle.isDrivable) {
                        vehicle = vehicle.copy(hoodOpen = true)
                        activeOverlay = ActiveOverlay.UNDER_HOOD_REPAIR
                        msg = if (isPt) "Faltam peças na Perua! Confira a bancada." else "Station Wagon needs assembly! Check the bench."
                    } else {
                        vehicle = vehicle.copy(driverDoorOpen = false, passengerDoorOpen = false, hoodOpen = false, trunkOpen = false)
                        syncCharactersInVehicle(0.016f)
                        cameraMode = if (settingsState.value.firstPersonDriving) CameraMode.FIRST_PERSON else CameraMode.CHASE
                        cameraOrbitYaw = 0f
                        cameraPitch = 0f
                        msg = if (isPt) "Entrou na Perua (${active.id.displayName} dirigindo)" else "Entered Station Wagon (${active.id.displayName} driving)"
                    }
                } else {
                    msg = if (isPt) "Chegue mais perto da Perua para entrar" else "Walk closer to the Station Wagon to enter"
                }
            }
        }
        msg?.let { postToast(it) }
        syncHudNow()
    }

    fun interactWithNearest() {
        var toastMsg: String? = null
        var openEncounter: ActiveEncounter? = null
        var openInterior: InteriorRoomState? = null
        var openRepair = false
        var openCust = false

        synchronized(simLock) {
            val c = if (activeChar == CharacterId.DANTE) dante else rogerio
            if (c.insideVehicle) return

            val distToCar = hypot(c.x - vehicle.x, c.z - vehicle.z)
            if (distToCar <= 4.8f && c.carryingPart != null) {
                installCarriedPartInternal()
                return
            }

            val nearest = interactables.filter { !it.collected }
                .minByOrNull { hypot(c.x - it.x, c.z - it.z) }
            if (nearest != null && hypot(c.x - nearest.x, c.z - nearest.z) <= nearest.radius) {
                when (nearest.type) {
                    WorldInteractableType.SCAVENGE_PART -> {
                        val part = nearest.partType ?: CarPartType.REPAIR_KIT
                        val idx = interactables.indexOfFirst { it.id == nearest.id }
                        if (idx >= 0) interactables[idx] = nearest.copy(collected = true)

                        if (part == CarPartType.FUEL_CAN) {
                            addInventoryItem(InventoryItem("part_fuel", if (isPt) "Galão 20L" else part.displayName, ItemCategory.FUEL, 1, 28, part))
                            toastMsg = if (isPt) "Pegou Galão 20L! Leve até o carro para abastecer." else "Collected 20L Jerry Can! Walk to the car to refuel."
                        } else if (part == CarPartType.REPAIR_KIT) {
                            addInventoryItem(InventoryItem("part_kit", if (isPt) "Kit Mecânico" else part.displayName, ItemCategory.TOOL, 1, 45, part))
                            toastMsg = if (isPt) "Kit de Ferramentas coletado!" else "Picked up Mechanic Tool Roll!"
                        } else {
                            if (c.carryingPart != null) {
                                addInventoryItem(InventoryItem("carried_${c.carryingPart.name}", c.carryingPart.displayName, ItemCategory.CAR_PART, 1, 40, c.carryingPart))
                            }
                            if (activeChar == CharacterId.DANTE) {
                                dante = dante.copy(carryingPart = part, animation = CharacterAnimation.CARRY)
                            } else {
                                rogerio = rogerio.copy(carryingPart = part, animation = CharacterAnimation.CARRY)
                            }
                            toastMsg = if (isPt) "Carregando ${part.displayName}! Leve até a Perua." else "Carrying ${part.displayName}! Bring it to the Station Wagon."
                        }
                    }
                    WorldInteractableType.GAS_PUMP -> {
                        val needed = (100f - vehicle.fuelLevel).coerceAtLeast(0f)
                        val discount = if (activeChar == CharacterId.ROGERIO) 0.75f else 1.0f
                        val cost = (needed * 0.45f * discount).toInt().coerceAtLeast(5)
                        if (needed < 2f) {
                            toastMsg = if (isPt) "Tanque já está cheio!" else "Fuel tank is already full!"
                        } else if (cash >= cost) {
                            cash -= cost
                            vehicle = vehicle.copy(fuelLevel = 100f)
                            toastMsg = if (isPt) "Tanque cheio 100% (-$$cost)" else "Filled tank to 100% ($$cost)"
                        } else {
                            toastMsg = if (isPt) "Precisa de $$cost (tem $$cash)." else "Need $$cost for a full tank (have $$cash)."
                        }
                    }
                    WorldInteractableType.DINER_DOOR, WorldInteractableType.GENERAL_STORE -> {
                        openInterior = if (isPt) InteriorRoomState(
                            buildingName = nearest.interiorName ?: nearest.title,
                            region = nearest.region,
                            description = "Luzes fluorescentes de 1998, mesas retrô e um rádio AM chiando no balcão.",
                            npcName = if (nearest.region == RegionId.ROUTE_66) "Mabel (Dona do Diner)" else "Clara (Atendente)",
                            npcGreeting = "\"Longe da queda do avião, rapazes. Temos café, rações, água e peças.\"",
                            canBuySupplies = true,
                            canRest = nearest.region == RegionId.REDSTONE,
                            mysteryClue = "Caminhões militares passaram rumo ao Setor-7 de Redstone esta semana."
                        ) else InteriorRoomState(
                            buildingName = nearest.interiorName ?: nearest.title,
                            region = nearest.region,
                            description = "Warm 1998 fluorescent lighting, Formica booths, and a crackling AM radio behind the counter.",
                            npcName = if (nearest.region == RegionId.ROUTE_66) "Mabel (Diner Owner)" else "Clara (Storekeeper)",
                            npcGreeting = "\"Long way from the crash, boys. Coffee's hot and we have jerky, canteens, and repair kits.\"",
                            canBuySupplies = true,
                            canRest = nearest.region == RegionId.REDSTONE,
                            mysteryClue = "Heard military convoy trucks heading north toward Redstone Sector-7 all week."
                        )
                    }
                    WorldInteractableType.REPAIR_GARAGE -> {
                        openRepair = true
                        openCust = true
                        openInterior = if (isPt) InteriorRoomState(
                            buildingName = nearest.interiorName ?: nearest.title,
                            region = nearest.region,
                            description = "Elevador hidráulico, chaves pneumáticas, pneus e tintas automotivas.",
                            npcName = "Big Ed (Mestre Mecânico)",
                            npcGreeting = if (activeChar == CharacterId.ROGERIO)
                                "\"Mãos sujas de graxa — gostei! 25% de desconto na oficina pra você.\""
                            else "\"Pode encostar a perua 98! Trocamos pneus, suspensão ou colocamos motor V8.\"",
                            canBuySupplies = true,
                            canRepairOrTune = true
                        ) else InteriorRoomState(
                            buildingName = nearest.interiorName ?: nearest.title,
                            region = nearest.region,
                            description = "Hydraulic lift, pneumatic wrenches, tire racks, and custom 1998 body-shop paint cans.",
                            npcName = "Big Ed (Master Mechanic)",
                            npcGreeting = if (activeChar == CharacterId.ROGERIO)
                                "\"You've got grease under your nails—I like that! 25% shop discount for a fellow wrench.\""
                            else "\"Pull that '98 wagon in! We can swap tires, lift the suspension, or drop in a tuned V8.\"",
                            canBuySupplies = true,
                            canRepairOrTune = true
                        )
                    }
                    WorldInteractableType.PAYPHONE -> {
                        openEncounter = if (isPt) ActiveEncounter(
                            id = "payphone_clue",
                            title = "ORELLÃO DE COYOTE CREST",
                            region = nearest.region,
                            lines = listOf(
                                DialogueLine("Voz Desconhecida", null, "\"...Dante Moreira? Não confie no manifesto que saiu de Mojave. O Setor-7 espera por essa carga...\"", FacialExpression.SURPRISED),
                                DialogueLine("Dante", CharacterId.DANTE, "A linha caiu — só ficou o zumbido de 104.7 MHz.", FacialExpression.STRESSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Sinistro. Ainda bem que peguei ferramentas extras.", FacialExpression.CALM)
                            )
                        ) else ActiveEncounter(
                            id = "payphone_clue",
                            title = "COYOTE CREST PAYPHONE",
                            region = nearest.region,
                            lines = listOf(
                                DialogueLine("Unknown Caller", null, "\"...Dante Moreira? Don't trust the manifest you flew out of Mojave. Redstone Sector-7 is waiting for that crate...\"", FacialExpression.SURPRISED),
                                DialogueLine("Dante", CharacterId.DANTE, "The line went dead—just that 104.7 MHz carrier tone again.", FacialExpression.STRESSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Okay, officially creepy. Good thing I grabbed extra socket wrenches.", FacialExpression.CALM)
                            )
                        )
                    }
                    WorldInteractableType.RADIO_TOWER, WorldInteractableType.SCENIC_VIEWPOINT -> {
                        openEncounter = if (isPt) ActiveEncounter(
                            id = "tower_${nearest.id}",
                            title = nearest.title.uppercase(),
                            region = nearest.region,
                            lines = listOf(
                                DialogueLine("Dante", CharacterId.DANTE, "A antena aponta direto para a bacia federal de Redstone.", FacialExpression.FOCUSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Quem derrubou nosso jato queria interceptar a carga antes de Redstone.", FacialExpression.SURPRISED)
                            )
                        ) else ActiveEncounter(
                            id = "tower_${nearest.id}",
                            title = nearest.title.uppercase(),
                            region = nearest.region,
                            lines = listOf(
                                DialogueLine("Dante", CharacterId.DANTE, "Look at the directional dish alignment—it's triangulating straight toward Redstone Federal Basin.", FacialExpression.FOCUSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Whoever downed our jet wanted that military hardware diverted before Redstone.", FacialExpression.SURPRISED)
                            )
                        )
                    }
                    WorldInteractableType.CAMPFIRE -> {
                        restAndSleep(6f)
                        toastMsg = if (isPt) "Descansou na fogueira (+Energia, +6h)" else "Rested by the warm campfire (+Stamina, +6h)"
                    }
                    WorldInteractableType.REDSTONE_GATE -> {
                        questStage = 6
                        openEncounter = if (isPt) ActiveEncounter(
                            id = "redstone_climax",
                            title = "PORTÃO FEDERAL SETOR-7 — DEAD FREQUENCY",
                            region = RegionId.REDSTONE,
                            lines = listOf(
                                DialogueLine("Dante", CharacterId.DANTE, "Aqui está a origem de 104.7 MHz. E o número do nosso voo clandestino está no registro da guarita.", FacialExpression.FOCUSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Dante... essa frequência não era ataque. Era um sinal de socorro automático do subsolo.", FacialExpression.SURPRISED),
                                DialogueLine("Dante", CharacterId.DANTE, "Sobrevivemos à queda na ilha, reconstruímos uma perua e cruzamos 210 milhas até aqui. Hora de descobrir a verdade no Setor-7.", FacialExpression.CALM)
                            ),
                            choices = listOf(
                                DialogueChoice("Continuar explorando o mundo aberto", "Modo Livre Liberado", "close")
                            )
                        ) else ActiveEncounter(
                            id = "redstone_climax",
                            title = "SECTOR-7 FEDERAL GATE — DEAD FREQUENCY",
                            region = RegionId.REDSTONE,
                            lines = listOf(
                                DialogueLine("Dante", CharacterId.DANTE, "Here it is—the origin of 104.7 MHz. And our flight manifest number is posted on the security gate log.", FacialExpression.FOCUSED),
                                DialogueLine("Rogério", CharacterId.ROGERIO, "Dante... that 'Dead Frequency' wasn't jamming us. It was an automated distress transponder from underground.", FacialExpression.SURPRISED),
                                DialogueLine("Dante", CharacterId.DANTE, "We survived the island crash, rebuilt a dead wagon, and drove 210 miles here. Time to uncover what they buried in Sector-7.", FacialExpression.CALM)
                            ),
                            choices = listOf(
                                DialogueChoice("Continue exploring the open world", "Free Roam Unlocked", "close")
                            )
                        )
                    }
                    else -> {}
                }
            } else if (distToCar <= 5.0f) {
                vehicle = vehicle.copy(hoodOpen = true)
                openRepair = true
            } else {
                val ped = pedestrians.minByOrNull { hypot(c.x - it.x, c.z - it.z) }
                if (ped != null && hypot(c.x - ped.x, c.z - ped.z) <= 5.0f) {
                    openEncounter = ActiveEncounter(
                        id = "ped_${ped.id}",
                        title = ped.name.uppercase(),
                        region = RegionId.fromZ(ped.z),
                        lines = listOf(
                            DialogueLine(ped.name, null, "\"${ped.dialogLine}\"", FacialExpression.CALM),
                            DialogueLine(activeChar.displayName, activeChar, if (isPt) "Valeu pela dica. Boa estrada." else "Appreciate the tip. Safe roads out here.", FacialExpression.CALM)
                        )
                    )
                } else {
                    toastMsg = if (isPt) "Nada perto suficiente para interagir." else "Nothing close enough to interact with."
                }
            }
        }

        if (openInterior != null) {
            _hudState.update { it.copy(activeInterior = openInterior, activeOverlay = ActiveOverlay.INTERIOR_VIEW) }
        } else if (openCust) {
            synchronized(simLock) { activeOverlay = ActiveOverlay.CUSTOMIZATION }
            _hudState.update { it.copy(activeOverlay = ActiveOverlay.CUSTOMIZATION) }
        } else if (openRepair) {
            synchronized(simLock) { activeOverlay = ActiveOverlay.UNDER_HOOD_REPAIR }
            _hudState.update { it.copy(activeOverlay = ActiveOverlay.UNDER_HOOD_REPAIR) }
        }
        openEncounter?.let { showEncounter(it) }
        toastMsg?.let { postToast(it) }
        syncHudNow()
        saveGameAsync()
    }

    private fun installCarriedPartInternal() {
        val c = if (activeChar == CharacterId.DANTE) dante else rogerio
        val part = c.carryingPart ?: return
        vehicle = vehicle.copy(hoodOpen = true)
        when (part) {
            CarPartType.ENGINE_BLOCK -> vehicle = vehicle.copy(engineInstalled = true, engineHealth = 78f)
            CarPartType.CAR_BATTERY -> vehicle = vehicle.copy(batteryInstalled = true, batteryCharge = 85f)
            CarPartType.RADIATOR -> vehicle = vehicle.copy(radiatorInstalled = true, radiatorHealth = 82f)
            CarPartType.FRONT_TIRE -> vehicle = vehicle.copy(tireFlHealth = 85f)
            CarPartType.REAR_TIRE -> vehicle = vehicle.copy(tireRrHealth = 85f)
            CarPartType.ALTERNATOR -> vehicle = vehicle.copy(alternatorInstalled = true)
            else -> {}
        }
        val clearChar = c.copy(carryingPart = null, animation = CharacterAnimation.REPAIR)
        if (activeChar == CharacterId.DANTE) dante = clearChar else rogerio = clearChar
        timedAnimRemaining = 1.4f
        if (vehicle.isDrivable && questStage < 1) {
            questStage = 1
        }
        postToast("Installed ${part.displayName} into the Station Wagon!")
        syncHudNow()
        saveGameAsync()
    }

    private fun addInventoryItem(item: InventoryItem) {
        val existingIdx = inventory.indexOfFirst { it.id == item.id }
        if (existingIdx >= 0) {
            val existing = inventory[existingIdx]
            inventory[existingIdx] = existing.copy(quantity = existing.quantity + item.quantity)
        } else {
            inventory.add(item)
        }
    }

    fun openUnderHoodRepair() {
        synchronized(simLock) {
            vehicle = vehicle.copy(hoodOpen = true)
            activeOverlay = ActiveOverlay.UNDER_HOOD_REPAIR
        }
        syncHudNow()
    }

    fun openCustomization() {
        synchronized(simLock) {
            activeOverlay = ActiveOverlay.CUSTOMIZATION
        }
        syncHudNow()
    }

    fun closeOverlay() {
        synchronized(simLock) {
            activeOverlay = ActiveOverlay.NONE
        }
        _hudState.update { it.copy(activeOverlay = ActiveOverlay.NONE, activeEncounter = null, activeInterior = null) }
        syncHudNow()
    }

    fun openOverlay(overlay: ActiveOverlay) {
        synchronized(simLock) {
            activeOverlay = overlay
        }
        syncHudNow()
    }

    fun toggleHeadlights() {
        synchronized(simLock) {
            vehicle = vehicle.copy(headlightsOn = !vehicle.headlightsOn)
        }
        syncHudNow()
    }

    fun cycleTurnSignal(sig: TurnSignal) {
        synchronized(simLock) {
            val next = if (vehicle.turnSignal == sig) TurnSignal.NONE else sig
            vehicle = vehicle.copy(turnSignal = next)
        }
        syncHudNow()
    }

    fun toggleDoor(which: String) {
        synchronized(simLock) {
            vehicle = when (which) {
                "hood" -> vehicle.copy(hoodOpen = !vehicle.hoodOpen)
                "trunk" -> vehicle.copy(trunkOpen = !vehicle.trunkOpen)
                "driver" -> vehicle.copy(driverDoorOpen = !vehicle.driverDoorOpen)
                "passenger" -> vehicle.copy(passengerDoorOpen = !vehicle.passengerDoorOpen)
                else -> vehicle
            }
        }
        syncHudNow()
    }

    fun cycleCameraMode() {
        synchronized(simLock) {
            cameraMode = if (cameraMode == CameraMode.FIRST_PERSON || cameraMode == CameraMode.COCKPIT) {
                CameraMode.CHASE
            } else {
                CameraMode.FIRST_PERSON
            }
            cameraOrbitYaw = 0f
            cameraPitch = 0f
        }
        syncHudNow()
    }

    fun installFromInventoryOrRepair(action: String) {
        var msg = ""
        synchronized(simLock) {
            val bonus = if (activeChar == CharacterId.ROGERIO) 28f else 16f
            val hasKit = inventory.any { it.id == "part_kit" || it.id == "tool_wrench" }
            when (action) {
                "refuel_can" -> {
                    val idx = inventory.indexOfFirst { it.category == ItemCategory.FUEL && it.quantity > 0 }
                    if (idx >= 0) {
                        val item = inventory[idx]
                        if (item.quantity <= 1) inventory.removeAt(idx) else inventory[idx] = item.copy(quantity = item.quantity - 1)
                        vehicle = vehicle.copy(fuelLevel = (vehicle.fuelLevel + 45f).coerceAtMost(100f))
                        msg = "Poured 20L Jerry Can (+45% Fuel)"
                    } else msg = "No Jerry Can in inventory."
                }
                "repair_engine" -> {
                    if (!vehicle.engineInstalled) {
                        msg = "Install V6 Engine Core first (scavenge near Hangar)."
                    } else if (hasKit) {
                        vehicle = vehicle.copy(engineHealth = (vehicle.engineHealth + bonus).coerceAtMost(100f), engineTemp = 60f)
                        msg = "Tuned engine (+${bonus.toInt()}%)"
                    }
                }
                "repair_radiator" -> {
                    if (vehicle.radiatorInstalled) {
                        vehicle = vehicle.copy(radiatorHealth = (vehicle.radiatorHealth + bonus).coerceAtMost(100f), engineTemp = 55f)
                        msg = "Flushed & sealed radiator (+${bonus.toInt()}%)"
                    } else msg = "Install Copper Radiator first."
                }
                "repair_tires" -> {
                    vehicle = vehicle.copy(
                        tireFlHealth = if (vehicle.tireFlHealth > 5f) (vehicle.tireFlHealth + bonus).coerceAtMost(100f) else vehicle.tireFlHealth,
                        tireFrHealth = (vehicle.tireFrHealth + bonus).coerceAtMost(100f),
                        tireRlHealth = (vehicle.tireRlHealth + bonus).coerceAtMost(100f),
                        tireRrHealth = if (vehicle.tireRrHealth > 5f) (vehicle.tireRrHealth + bonus).coerceAtMost(100f) else vehicle.tireRrHealth
                    )
                    msg = "Patched & inflated tires (+${bonus.toInt()}%)"
                }
                "repair_suspension" -> {
                    vehicle = vehicle.copy(
                        suspensionHealth = (vehicle.suspensionHealth + bonus).coerceAtMost(100f),
                        brakeHealth = (vehicle.brakeHealth + bonus).coerceAtMost(100f),
                        fuelLeakRate = 0f
                    )
                    msg = "Serviced suspension, brakes & fuel lines (+${bonus.toInt()}%)"
                }
                "charge_battery" -> {
                    if (vehicle.batteryInstalled) {
                        vehicle = vehicle.copy(batteryCharge = (vehicle.batteryCharge + bonus * 1.5f).coerceAtMost(100f), headlightHealth = 100f)
                        msg = "Cleaned terminals & recharged battery"
                    } else msg = "Install 12V Battery first."
                }
            }
            if (activeChar == CharacterId.DANTE) {
                dante = dante.copy(animation = CharacterAnimation.REPAIR)
            } else {
                rogerio = rogerio.copy(animation = CharacterAnimation.REPAIR)
            }
            timedAnimRemaining = 1.6f
        }
        if (msg.isNotBlank()) postToast(msg)
        syncHudNow()
        saveGameAsync()
    }

    fun applyCustomization(
        paint: PaintColor? = null,
        wheels: WheelStyle? = null,
        tires: TireType? = null,
        suspension: SuspensionTier? = null,
        engine: EngineTier? = null,
        roofRack: Boolean? = null,
        auxLights: Boolean? = null,
        storageBox: Boolean? = null,
        decor: DashboardDecor? = null
    ) {
        var msg = "Updated Wagon"
        synchronized(simLock) {
            val discount = if (activeChar == CharacterId.ROGERIO) 0.75f else 1.0f
            var cost = 0
            paint?.let { cost += 40 }
            wheels?.let { if (it != vehicle.wheelStyle) cost += it.cost }
            tires?.let { if (it != vehicle.tireType) cost += it.cost }
            suspension?.let { if (it != vehicle.suspensionTier) cost += it.cost }
            engine?.let { if (it != vehicle.engineTier) cost += it.cost }
            roofRack?.let { if (it && !vehicle.roofRackInstalled) cost += 110 }
            auxLights?.let { if (it && !vehicle.auxHeadlightsInstalled) cost += 95 }
            storageBox?.let { if (it && !vehicle.storageCompartmentInstalled) cost += 85 }
            decor?.let { if (it != vehicle.dashboardDecor) cost += it.cost }

            val finalCost = (cost * discount).toInt()
            if (cash < finalCost) {
                msg = "Need $$finalCost (have $$cash)"
            } else {
                cash -= finalCost
                vehicle = vehicle.copy(
                    paintColor = paint ?: vehicle.paintColor,
                    wheelStyle = wheels ?: vehicle.wheelStyle,
                    tireType = tires ?: vehicle.tireType,
                    suspensionTier = suspension ?: vehicle.suspensionTier,
                    engineTier = engine ?: vehicle.engineTier,
                    roofRackInstalled = roofRack ?: vehicle.roofRackInstalled,
                    auxHeadlightsInstalled = auxLights ?: vehicle.auxHeadlightsInstalled,
                    storageCompartmentInstalled = storageBox ?: vehicle.storageCompartmentInstalled,
                    dashboardDecor = decor ?: vehicle.dashboardDecor
                )
                msg = "Applied custom upgrade (-$$finalCost)"
            }
        }
        postToast(msg)
        syncHudNow()
        saveGameAsync()
    }

    fun consumeItem(category: ItemCategory) {
        var msg = ""
        synchronized(simLock) {
            val idx = inventory.indexOfFirst { it.category == category && it.quantity > 0 }
            if (idx < 0) {
                msg = "None left in pack!"
            } else {
                val item = inventory[idx]
                if (item.quantity <= 1) inventory.removeAt(idx) else inventory[idx] = item.copy(quantity = item.quantity - 1)
                if (category == ItemCategory.FOOD) {
                    dante = dante.copy(hunger = (dante.hunger + 35f).coerceAtMost(100f), animation = CharacterAnimation.EAT)
                    rogerio = rogerio.copy(hunger = (rogerio.hunger + 35f).coerceAtMost(100f), animation = CharacterAnimation.EAT)
                    msg = "Ate ${item.name} (+35% Hunger)"
                } else if (category == ItemCategory.WATER) {
                    dante = dante.copy(thirst = (dante.thirst + 40f).coerceAtMost(100f), stamina = (dante.stamina + 20f).coerceAtMost(100f), animation = CharacterAnimation.DRINK)
                    rogerio = rogerio.copy(thirst = (rogerio.thirst + 40f).coerceAtMost(100f), stamina = (rogerio.stamina + 20f).coerceAtMost(100f), animation = CharacterAnimation.DRINK)
                    msg = "Drank ${item.name} (+40% Thirst)"
                }
                timedAnimRemaining = 1.5f
            }
        }
        postToast(msg)
        syncHudNow()
    }

    fun buySupply(id: String, name: String, category: ItemCategory, baseCost: Int) {
        var msg = ""
        synchronized(simLock) {
            val cost = if (activeChar == CharacterId.ROGERIO) (baseCost * 0.75f).toInt() else baseCost
            if (cash < cost) {
                msg = "Not enough cash (need $$cost)"
            } else {
                cash -= cost
                addInventoryItem(InventoryItem(id, name, category, 1, baseCost))
                msg = "Bought $name (-$$cost)"
            }
        }
        postToast(msg)
        syncHudNow()
    }

    fun restAndSleep(hours: Float = 6f) {
        synchronized(simLock) {
            timeOfDay = (timeOfDay + hours) % 24f
            dante = dante.copy(stamina = 100f, animation = CharacterAnimation.SLEEP)
            rogerio = rogerio.copy(stamina = 100f, animation = CharacterAnimation.SLEEP)
            timedAnimRemaining = 2.0f
            activeOverlay = ActiveOverlay.NONE
        }
        postToast("Slept ${hours.toInt()} hours. Stamina fully restored.")
        syncHudNow()
        saveGameAsync()
    }

    fun talkToPartner() {
        val reg = RegionId.fromZ(vehicle.z)
        synchronized(simLock) {
            dante = dante.copy(animation = CharacterAnimation.TALK)
            rogerio = rogerio.copy(animation = CharacterAnimation.TALK)
            timedAnimRemaining = 2.4f
        }
        val banter = if (isPt) when {
            !vehicle.isDrivable -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "Ainda precisamos instalar peças antes dessa perua 98 rodar.", FacialExpression.FOCUSED),
                DialogueLine("Dante", CharacterId.DANTE, "Procure perto do hangar, tanques e destroços do jato. Siga os sinalizadores verdes.", FacialExpression.CALM)
            )
            reg == RegionId.HOLLOW_CREEK -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "A perua está roncando bonito. Siga ao norte para pegar a Rota 66.", FacialExpression.CALM),
                DialogueLine("Rogério", CharacterId.ROGERIO, "Se acharmos um diner, eu peço café por litro!", FacialExpression.AMUSED)
            )
            reg == RegionId.ROUTE_66 -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "A Rota 66 está estranhamente vazia. Até os orelhões estão zumbindo.", FacialExpression.CALM),
                DialogueLine("Dante", CharacterId.DANTE, "O sinal 104.7 MHz fica mais forte quanto mais vamos para o norte.", FacialExpression.FOCUSED)
            )
            reg == RegionId.DRY_VALLEY -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "Dry Valley tem uma boa oficina. Vale reforçar pneus e suspensão antes da serra.", FacialExpression.CALM),
                DialogueLine("Rogério", CharacterId.ROGERIO, "Deixa que eu negocio desconto nas peças.", FacialExpression.AMUSED)
            )
            reg == RegionId.BLACK_MOUNTAIN -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "Cuidado com o precipício! Essa ponte não tem margem pra erro.", FacialExpression.SURPRISED),
                DialogueLine("Dante", CharacterId.DANTE, "Mão firme no volante. Redstone está logo depois do túnel.", FacialExpression.FOCUSED)
            )
            else -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "O Setor-7 de Redstone está logo adiante na avenida.", FacialExpression.FOCUSED),
                DialogueLine("Rogério", CharacterId.ROGERIO, "Seja o que for essa 104.7 MHz, vamos descobrir juntos.", FacialExpression.CALM)
            )
        } else when {
            !vehicle.isDrivable -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "We still need ${vehicle.missingPartsSummary.joinToString(", ")} before this '98 beast rolls.", FacialExpression.FOCUSED),
                DialogueLine("Dante", CharacterId.DANTE, "Check around the hangar, fuel tanks, and jet debris. Watch for green beacons.", FacialExpression.CALM)
            )
            reg == RegionId.HOLLOW_CREEK -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "Station wagon is purring. Head north on the dirt road to hit Route 66.", FacialExpression.CALM),
                DialogueLine("Rogério", CharacterId.ROGERIO, "And if we spot a diner, I'm ordering coffee by the gallon!", FacialExpression.AMUSED)
            )
            reg == RegionId.ROUTE_66 -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "Route 66 feels emptier than usual for '98. Even the payphones are humming.", FacialExpression.CALM),
                DialogueLine("Dante", CharacterId.DANTE, "That 104.7 MHz tone is getting clearer further north.", FacialExpression.FOCUSED)
            )
            reg == RegionId.DRY_VALLEY -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "Dry Valley has an auto shop. Good place to reinforce tires and suspension.", FacialExpression.CALM),
                DialogueLine("Rogério", CharacterId.ROGERIO, "Plus I can negotiate parts prices down.", FacialExpression.AMUSED)
            )
            reg == RegionId.BLACK_MOUNTAIN -> listOf(
                DialogueLine("Rogério", CharacterId.ROGERIO, "Watch those canyon edges! That bridge drops straight down.", FacialExpression.SURPRISED),
                DialogueLine("Dante", CharacterId.DANTE, "Steady hands on the wheel. Redstone is just past the ridge tunnel.", FacialExpression.FOCUSED)
            )
            else -> listOf(
                DialogueLine("Dante", CharacterId.DANTE, "Redstone Sector-7 is straight ahead down the boulevard.", FacialExpression.FOCUSED),
                DialogueLine("Rogério", CharacterId.ROGERIO, "Whatever's behind 104.7 MHz, we're walking in together.", FacialExpression.CALM)
            )
        }
        showEncounter(
            ActiveEncounter(
                id = "banter_${System.currentTimeMillis()}",
                title = "DANTE & ROGÉRIO",
                region = reg,
                lines = banter
            )
        )
    }

    fun selectEncounterChoice(choice: DialogueChoice) {
        if (choice.actionId == "close") {
            closeOverlay()
        }
    }

    fun tuneRadio(index: Int) {
        _hudState.update { it.copy(activeRadioIndex = index.coerceIn(0, 2), radioOn = true) }
    }

    fun toggleRadio() {
        _hudState.update { it.copy(radioOn = !it.radioOn) }
    }

    private fun showEncounter(encounter: ActiveEncounter) {
        synchronized(simLock) {
            activeOverlay = ActiveOverlay.ENCOUNTER_DIALOG
        }
        _hudState.update { it.copy(activeEncounter = encounter, activeOverlay = ActiveOverlay.ENCOUNTER_DIALOG) }
    }

    fun postToast(msg: String) {
        _hudState.update { it.copy(statusToast = msg) }
        viewModelScope.launch {
            delay(3200L)
            _hudState.update { current -> if (current.statusToast == msg) current.copy(statusToast = null) else current }
        }
    }

    fun saveNow() {
        saveGameAsync()
        val msg = if (isPt) {
            if (cloudRepository != null) "Salvo na nuvem e no celular." else "Progresso salvo no aparelho."
        } else {
            if (cloudRepository != null) "Journey synced to Cloud & Device." else "Journey saved to device."
        }
        postToast(msg)
    }

    private fun saveGameAsync() {
        val snap = synchronized(simLock) {
            LoadedGameSnapshot(
                activeCharacter = activeChar,
                dante = dante,
                rogerio = rogerio,
                vehicle = vehicle,
                inventory = inventory.toList(),
                collectedIds = interactables.filter { it.collected }.map { it.id }.toSet(),
                triggeredEncounters = triggeredEncounters.toSet(),
                cash = cash,
                timeOfDayHours = timeOfDay,
                odometerKm = odometerKm,
                questStage = questStage
            )
        }
        viewModelScope.launch {
            repository.saveGame(snap)
            cloudRepository?.saveRoadTrip(currentUserId, snap)?.onFailure { err ->
                Log.w("GameVM", "Cloud save deferred: ${err.message}")
            }
        }
    }

    fun returnToTitle() {
        saveGameAsync()
        synchronized(simLock) { activeOverlay = ActiveOverlay.NONE }
        _hudState.update { it.copy(route = GameScreenRoute.TITLE, activeOverlay = ActiveOverlay.NONE) }
    }

    private fun syncHudNow() {
        val lang = settingsState.value.language
        val pt = lang == GameLanguage.PT
        val snapshot = synchronized(simLock) {
            val active = if (activeChar == CharacterId.DANTE) dante else rogerio
            val reg = RegionId.fromZ(vehicle.z)
            val distCar = hypot(active.x - vehicle.x, active.z - vehicle.z)
            val nearInt = if (!active.insideVehicle) {
                interactables.filter { !it.collected }
                    .map { it to hypot(active.x - it.x, active.z - it.z) }
                    .filter { it.second <= it.first.radius }
                    .minByOrNull { it.second }?.first
            } else null

            val objective = if (pt) when {
                !vehicle.isDrivable -> "Montar Perua 1998 (faltam ${vehicle.missingPartsSummary.size} peças)"
                reg == RegionId.HOLLOW_CREEK -> "Dirija para o norte saindo da Ilha até a Rota 66"
                reg == RegionId.ROUTE_66 -> "Siga pela Rota 66 até Dry Valley"
                reg == RegionId.DRY_VALLEY -> "Revise a perua em Dry Valley para Black Mountain"
                reg == RegionId.BLACK_MOUNTAIN -> "Atravesse a ponte e o túnel de Black Mountain até Redstone"
                questStage < 6 -> "Chegue ao Portão Setor-7 no sul de Redstone"
                else -> "Frequência Decodificada — Exploração Livre"
            } else when {
                !vehicle.isDrivable -> "Rebuild Station Wagon (${vehicle.missingPartsSummary.size} needed): ${vehicle.missingPartsSummary.take(2).joinToString(", ")}"
                reg == RegionId.HOLLOW_CREEK -> "Drive north out of Hollow Creek toward Route 66"
                reg == RegionId.ROUTE_66 -> "Travel Route 66 toward Dry Valley"
                reg == RegionId.DRY_VALLEY -> "Prep the wagon in Dry Valley for Black Mountain Pass"
                reg == RegionId.BLACK_MOUNTAIN -> "Cross Black Mountain Bridge & Tunnel into Redstone"
                questStage < 6 -> "Reach Sector-7 Federal Gate in South Redstone"
                else -> "Dead Frequency Decoded — Free Roam"
            }

            Triple(
                Triple(activeChar, dante, rogerio),
                Triple(vehicle, reg, objective),
                Triple(nearInt, distCar <= 5.5f, inventory.toList())
            )
        }

        val (chars, world, near) = snapshot
        val (actChar, d, r) = chars
        val (v, reg, obj) = world
        val (nearInt, nearCar, inv) = near

        _hudState.update { current ->
            current.copy(
                activeCharacter = actChar,
                dante = d,
                rogerio = r,
                vehicle = v,
                currentRegion = reg,
                cameraMode = cameraMode,
                activeOverlay = activeOverlay,
                cash = cash,
                timeOfDayHours = timeOfDay,
                odometerKm = odometerKm,
                questStage = questStage,
                objectiveText = obj,
                nearbyInteractable = nearInt,
                isNearVehicle = nearCar,
                canEnterVehicle = nearCar && !(if (actChar == CharacterId.DANTE) d else r).insideVehicle,
                inventory = inv,
                radioChannels = defaultRadioChannels(reg, lang)
            )
        }
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = (b - a) % (Math.PI * 2f).toFloat()
        if (diff > Math.PI) diff -= (Math.PI * 2f).toFloat()
        if (diff < -Math.PI) diff += (Math.PI * 2f).toFloat()
        return a + diff * t
    }
}
