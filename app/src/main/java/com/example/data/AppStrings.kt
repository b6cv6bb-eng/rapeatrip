package com.example.data

data class AppStrings(
    // Boot & Loading
    val bootHeader: String,
    val bootMessages: List<String>,
    val worldLoadHeader: String,
    val worldLoadTips: List<String>,
    val carrierSignal: String,

    // Auth / Offline Entry
    val usa1998: String,
    val roadToRedstone: String,
    val authSubtitle: String,
    val signInGoogle: String,
    val signingIn: String,
    val offlineModeTitle: String,
    val offlineModeDesc: String,
    val enterMainMenu: String,
    val footerTagline: String,

    // Main Menu
    val continueJourney: String,
    val newJourney: String,
    val tutorials: String,
    val settings: String,
    val signOut: String,
    val cloudSyncing: String,
    val cloudReady: String,
    val cloudSavedPrefix: String,
    val localSaveBadge: String,
    val localFallbackBadge: String,
    val confirmNewTitle: String,
    val confirmNewBody: String,
    val cancel: String,
    val startFresh: String,

    // Settings
    val settingsTitle: String,
    val secLanguage: String,
    val secGraphics: String,
    val graphicsLabels: Map<GraphicsQuality, String>,
    val secControls: String,
    val cameraSensLabel: String,
    val steerSensLabel: String,
    val invertCameraLabel: String,
    val fpDrivingLabel: String,
    val secWorldHud: String,
    val radioTickerLabel: String,
    val timeCycleLabel: String,
    val timeSpeedLabels: Map<TimeCycleSpeed, String>,
    val resetDefaults: String,
    val saveBack: String,

    // Tutorials
    val guideTitle: String,
    val guideTabs: List<String>,
    val guideContent: List<List<Pair<String, String>>>,
    val gotIt: String,

    // Plane Flight & Island Crash Intro
    val introStageBadge: List<String>,
    val introLocation: List<String>,
    val introTitles: List<String>,
    val introAltitude: List<String>,
    val introSpeed: List<String>,
    val introSpeaker1: List<String>,
    val introLine1: List<String>,
    val introSpeaker2: List<String>,
    val introLine2: List<String>,
    val introActionLabels: List<String>,
    val introSkip: String,

    // Gameplay HUD
    val moveLabel: String,
    val steerLabel: String,
    val runLabel: String,
    val walkLabel: String,
    val brakeRevLabel: String,
    val gasLabel: String,
    val exitWagon: String,
    val enterDrive: String,
    val rebuildBtn: String,
    val installPartBtn: String,
    val interactBtn: String,
    val talkBtn: String,
    val hoodRepairBtn: String,
    val carryingPrefix: String,
    val walkToWagonHint: String,
    val camFirstPerson: String,
    val camChase: String,
    val foodStat: String,
    val waterStat: String,
    val stamStat: String,
    val fuelStat: String,
    val batStat: String,
    val tempStat: String,
    val condStat: String,
    val gearLabel: String,
    val swapLabel: String,

    // Pause Menu
    val pausedTitle: String,
    val resumeTrip: String,
    val saveProgress: String,
    val mainMenuBtn: String,

    // Overlays
    val repairBenchTitle: String,
    val customizeBtn: String,
    val readyToDrive: String,
    val scavengeParts: String,
    val mapTitle: String,
    val missionLog: String,
    val wagonChecklist: String,
    val returnToRoad: String,
    val survivalTitle: String,
    val eatFood: String,
    val drinkWater: String,
    val sleep6h: String,
    val stepOutside: String,
    val openGarage: String,
    val continueBtn: String
)

fun stringsFor(lang: GameLanguage): AppStrings = when (lang) {
    GameLanguage.PT -> PortugueseStrings
    GameLanguage.EN -> EnglishStrings
}

private val PortugueseStrings = AppStrings(
    bootHeader = "INICIALIZANDO RECEPTOR 104.7 MHz",
    bootMessages = listOf(
        "Escaneando repetidoras na Ilha de Hollow Creek...",
        "Carregando avião cargueiro e carga clandestina...",
        "Preparando simulação 3D em 1ª Pessoa e perua 1998..."
    ),
    worldLoadHeader = "SINTONIZANDO 104.7 MHz — CARREGANDO MUNDO 3D",
    worldLoadTips = listOf(
        "Arraste a tela para olhar ao redor em 1ª Pessoa.",
        "Recolha motor, radiador, bateria e rodas perto do hangar.",
        "Sintonize 104.7 MHz para rastrear o sinal até Redstone."
    ),
    carrierSignal = "SINAL PORTADOR",

    usa1998 = "EUA • 1998 • 104.7 MHz",
    roadToRedstone = "DO VOO CLANDESTINO À ESTRADA PARA REDSTONE",
    authSubtitle = "Entre com sua conta Google para salvar sua jornada na nuvem.",
    signInGoogle = "ENTRAR COM GOOGLE",
    signingIn = "CONECTANDO...",
    offlineModeTitle = "MODO LOCAL OFFLINE",
    offlineModeDesc = "Este APK não possui google-services.json embutido. O progresso será salvo no seu celular.",
    enterMainMenu = "ENTRAR NO MENU",
    footerTagline = "AVENTURA 3D EM 1ª PESSOA • ILHA HOLLOW CREEK → REDSTONE",

    continueJourney = "CONTINUAR",
    newJourney = "NOVO JOGO",
    tutorials = "TUTORIAIS",
    settings = "CONFIGURAÇÕES",
    signOut = "SAIR",
    cloudSyncing = "SINCRONIZANDO...",
    cloudReady = "NUVEM ATIVA",
    cloudSavedPrefix = "NUVEM",
    localSaveBadge = "SAVE LOCAL",
    localFallbackBadge = "SAVE LOCAL",
    confirmNewTitle = "INICIAR NOVO JOGO?",
    confirmNewBody = "Já existe um progresso salvo. Começar de novo apagará o save atual.",
    cancel = "Cancelar",
    startFresh = "Começar Novo",

    settingsTitle = "CONFIGURAÇÕES",
    secLanguage = "IDIOMA / LANGUAGE",
    secGraphics = "QUALIDADE 3D",
    graphicsLabels = mapOf(
        GraphicsQuality.LOW to "Baixa",
        GraphicsQuality.MEDIUM to "Média",
        GraphicsQuality.HIGH to "Alta"
    ),
    secControls = "CÂMERA E DIREÇÃO",
    cameraSensLabel = "Sensibilidade da Câmera",
    steerSensLabel = "Resposta do Volante",
    invertCameraLabel = "Inverter Câmera",
    fpDrivingLabel = "Dirigir em 1ª Pessoa (Cockpit)",
    secWorldHud = "MUNDO E HUD",
    radioTickerLabel = "Legendas do Rádio no HUD",
    timeCycleLabel = "Velocidade Dia/Noite",
    timeSpeedLabels = mapOf(
        TimeCycleSpeed.FROZEN to "Parado",
        TimeCycleSpeed.SLOW to "Lento",
        TimeCycleSpeed.NORMAL to "Normal"
    ),
    resetDefaults = "Padrão",
    saveBack = "Salvar e Voltar",

    guideTitle = "GUIA RÁPIDO",
    guideTabs = listOf("Controles", "Montar Carro", "Direção", "Sobreviver"),
    guideContent = listOf(
        listOf(
            "Visão em 1ª Pessoa" to "Arraste a tela para olhar ao redor; use o analógico esquerdo para andar e correr.",
            "Interagir e Pegar" to "Aproxime-se de peças brilhantes, bombas ou portas e toque em Interagir.",
            "Trocar Parceiro" to "Toque na barra superior para alternar entre piloto e mecânico."
        ),
        listOf(
            "1. Buscar Peças" to "Procure motor V6, radiador, bateria 12V e 2 rodas ao redor da pista e hangar.",
            "2. Instalar na Perua" to "Leve cada peça até a perua 1998 e toque em Instalar Peça.",
            "3. Bancada do Capô" to "Use Capô/Reparo perto do carro para ajustar motor, pneus e abastecer."
        ),
        listOf(
            "Pedais e Volante" to "Use GAS e FREIO/RÉ na direita com o volante na esquerda.",
            "Aquecimento" to "Subidas em Black Mountain esquentam o motor; cuide do radiador abaixo de 104°C.",
            "Faróis e Setas" to "Ligue os faróis à noite; sem alternador instalado a bateria descarrega."
        ),
        listOf(
            "Fome, Sede e Energia" to "Coma rações, beba água na Mochila ou pare em lanchonetes da Rota 66.",
            "Rádio 104.7 MHz" to "Alterne estações no topo para ouvir pistas sobre a carga clandestina.",
            "5 Regiões Conectadas" to "Ilha Hollow Creek → Rota 66 → Dry Valley → Black Mountain → Redstone."
        )
    ),
    gotIt = "Entendi",

    introStageBadge = listOf(
        "VOO CLANDESTINO 74-B • 22:40",
        "ALERTA CRÍTICO • 104.7 MHz",
        "IMPACTO NA ILHA DE HOLLOW CREEK"
    ),
    introLocation = listOf(
        "ROTA AÉREA SECRETA • SOBRE O OCEANO",
        "ESPAÇO AÉREO RESTRITO • ILHA HOLLOW CREEK",
        "PISTA ABANDONADA • ILHA HOLLOW CREEK"
    ),
    introTitles = listOf(
        "ENTREGA CLANDESTINA",
        "PANE NOS INSTRUMENTOS",
        "SOBREVIVENTES NA ILHA"
    ),
    introAltitude = listOf("ALT 18.400 PÉS", "ALT 2.100 PÉS ▼", "ALT 0 PÉS • SOLO"),
    introSpeed = listOf("460 KT", "310 KT • TURBINA #2 EM CHAMAS", "0 KT • FUSELAGEM DESTRUÍDA"),
    introSpeaker1 = listOf("Dante (Piloto)", "Dante (Piloto)", "Dante (Piloto)"),
    introLine1 = listOf(
        "Carga militar lacrada no porão. Mais 40 minutos e entregamos o material sem deixar rastro.",
        "Perdemos os dois alternadores! Uma portadora em 104.7 MHz fritou o painel — segura firme!",
        "O jato já era... mas sobrevivemos. Ali perto do hangar tem uma perua 1998 desmontada."
    ),
    introSpeaker2 = listOf("Rogério (Logística)", "Rogério (Logística)", "Rogério (Logística)"),
    introLine2 = listOf(
        "Só espero que ninguém pergunte o que tem dentro dessas caixas. Ei... ouviu esse zumbido no rádio?",
        "Tem uma pista velha naquela ilha logo abaixo! Corta o combustível e bota esse bico no chão!",
        "Falta motor, bateria, radiador e duas rodas. Se reconstruirmos ela, saímos da ilha rumo a Redstone!"
    ),
    introActionLabels = listOf(
        "AVANÇAR ROTA",
        "EXECUTAR POUSO FORÇADO",
        "INICIAR ROAD TRIP"
    ),
    introSkip = "Pular Intro",

    moveLabel = "ANDAR",
    steerLabel = "VOLANTE",
    runLabel = "CORRER",
    walkLabel = "ANDAR",
    brakeRevLabel = "FREIO\nRÉ",
    gasLabel = "ACEL",
    exitWagon = "SAIR",
    enterDrive = "DIRIGIR",
    rebuildBtn = "MONTAR",
    installPartBtn = "INSTALAR",
    interactBtn = "INTERAGIR",
    talkBtn = "Falar",
    hoodRepairBtn = "Capô / Reparo",
    carryingPrefix = "Carregando:",
    walkToWagonHint = "Leve até a perua",
    camFirstPerson = "1ª Pessoa",
    camChase = "3ª Pessoa",
    foodStat = "Fome",
    waterStat = "Sede",
    stamStat = "Energ",
    fuelStat = "COMB",
    batStat = "BAT",
    tempStat = "TEMP",
    condStat = "EST",
    gearLabel = "MAR",
    swapLabel = "TROCAR",

    pausedTitle = "PAUSA",
    resumeTrip = "Continuar Viagem",
    saveProgress = "Salvar Progresso",
    mainMenuBtn = "Menu Principal",

    repairBenchTitle = "PERUA 1998 — MECÂNICA",
    customizeBtn = "Customizar",
    readyToDrive = "Pronta p/ Dirigir",
    scavengeParts = "Buscar Peças",
    mapTitle = "MAPA DA ROTA — ILHA A REDSTONE",
    missionLog = "DIÁRIO DE MISSÃO",
    wagonChecklist = "PEÇAS DA PERUA",
    returnToRoad = "Voltar ao Jogo",
    survivalTitle = "MOCHILA E SOBREVIVÊNCIA",
    eatFood = "Comer",
    drinkWater = "Beber",
    sleep6h = "Dormir 6h",
    stepOutside = "Sair do Local",
    openGarage = "Abrir Oficina",
    continueBtn = "Continuar"
)

private val EnglishStrings = AppStrings(
    bootHeader = "INITIALIZING 104.7 MHz RECEIVER",
    bootMessages = listOf(
        "Scanning repeaters across Hollow Creek Island...",
        "Loading clandestine cargo jet & manifest...",
        "Preparing First-Person 3D world & 1998 Wagon..."
    ),
    worldLoadHeader = "TUNING 104.7 MHz — LOADING 3D WORLD",
    worldLoadTips = listOf(
        "Drag screen to look around in First-Person.",
        "Collect engine, radiator, battery & wheels near the hangar.",
        "Track 104.7 MHz north toward Redstone."
    ),
    carrierSignal = "CARRIER SIGNAL",

    usa1998 = "USA • 1998 • 104.7 MHz",
    roadToRedstone = "CLANDESTINE FLIGHT TO REDSTONE ROAD TRIP",
    authSubtitle = "Sign in with Google to sync your road trip across devices.",
    signInGoogle = "SIGN IN WITH GOOGLE",
    signingIn = "SIGNING IN...",
    offlineModeTitle = "LOCAL OFFLINE MODE",
    offlineModeDesc = "This APK has no bundled google-services.json. Progress saves directly on your device.",
    enterMainMenu = "ENTER MAIN MENU",
    footerTagline = "FIRST-PERSON 3D SURVIVAL • HOLLOW CREEK ISLAND → REDSTONE",

    continueJourney = "CONTINUE",
    newJourney = "NEW GAME",
    tutorials = "TUTORIALS",
    settings = "SETTINGS",
    signOut = "SIGN OUT",
    cloudSyncing = "SYNCING...",
    cloudReady = "CLOUD READY",
    cloudSavedPrefix = "CLOUD",
    localSaveBadge = "LOCAL SAVE",
    localFallbackBadge = "LOCAL SAVE",
    confirmNewTitle = "START NEW GAME?",
    confirmNewBody = "A saved trip already exists. Starting fresh will overwrite your current save.",
    cancel = "Cancel",
    startFresh = "Start Fresh",

    settingsTitle = "SETTINGS",
    secLanguage = "LANGUAGE / IDIOMA",
    secGraphics = "3D QUALITY",
    graphicsLabels = mapOf(
        GraphicsQuality.LOW to "Low",
        GraphicsQuality.MEDIUM to "Medium",
        GraphicsQuality.HIGH to "High"
    ),
    secControls = "CAMERA & STEERING",
    cameraSensLabel = "Camera Sensitivity",
    steerSensLabel = "Steering Response",
    invertCameraLabel = "Invert Camera",
    fpDrivingLabel = "First-Person Driving",
    secWorldHud = "WORLD & HUD",
    radioTickerLabel = "HUD Radio Ticker",
    timeCycleLabel = "Day/Night Speed",
    timeSpeedLabels = mapOf(
        TimeCycleSpeed.FROZEN to "Paused",
        TimeCycleSpeed.SLOW to "Slow",
        TimeCycleSpeed.NORMAL to "Normal"
    ),
    resetDefaults = "Defaults",
    saveBack = "Save & Back",

    guideTitle = "QUICK GUIDE",
    guideTabs = listOf("Controls", "Rebuild", "Driving", "Survival"),
    guideContent = listOf(
        listOf(
            "First-Person Look" to "Drag the screen to look around; use the left pad to walk or sprint.",
            "Interact & Loot" to "Walk near glowing parts, pumps or doors and tap Interact.",
            "Swap Partner" to "Tap the top bar to switch between pilot and mechanic."
        ),
        listOf(
            "1. Scavenge Parts" to "Find the V6 Engine, Radiator, 12V Battery & 2 wheels around the hangar.",
            "2. Install in Wagon" to "Carry each part back to the 1998 Wagon and tap Install.",
            "3. Under-Hood Bench" to "Open Hood/Repair beside the wagon to tune engine, tires & fuel."
        ),
        listOf(
            "Pedals & Steering" to "Use GAS & BRAKE/REV pedals on the right with STEER on the left.",
            "Overheating" to "Mountain climbs raise engine temp—keep the radiator serviced below 104°C.",
            "Lights & Battery" to "Headlights drain battery at night unless the Alternator is installed."
        ),
        listOf(
            "Food, Water & Rest" to "Eat/drink from your Survival Pack or visit diners along Route 66.",
            "104.7 MHz Radio" to "Cycle radio stations on top to trace the clandestine signal.",
            "5 Connected Regions" to "Hollow Creek Island → Route 66 → Dry Valley → Black Mountain → Redstone."
        )
    ),
    gotIt = "Got It",

    introStageBadge = listOf(
        "CLANDESTINE FLIGHT 74-B • 22:40",
        "MAYDAY • 104.7 MHz INTERFERENCE",
        "CRASH ON HOLLOW CREEK ISLAND"
    ),
    introLocation = listOf(
        "OFF-GRID AIR CORRIDOR • OVER OCEAN",
        "RESTRICTED AIRSPACE • HOLLOW CREEK ISLAND",
        "ABANDONED AIRSTRIP • HOLLOW CREEK ISLAND"
    ),
    introTitles = listOf(
        "CLANDESTINE CARGO",
        "AVIONICS FAILURE",
        "STRANDED ON THE ISLAND"
    ),
    introAltitude = listOf("ALT 18,400 FT", "ALT 2,100 FT ▼", "ALT 0 FT • GROUND"),
    introSpeed = listOf("460 KT", "310 KT • ENGINE #2 FIRE", "0 KT • WRECKED"),
    introSpeaker1 = listOf("Dante (Pilot)", "Dante (Pilot)", "Dante (Pilot)"),
    introLine1 = listOf(
        "Military crates are locked in the hold. Forty minutes left until the off-grid drop.",
        "Both alternators are dead! A 104.7 MHz spike fried the avionics—brace!",
        "The jet is toast... but we made it. Look by that hangar—a stripped 1998 station wagon."
    ),
    introSpeaker2 = listOf("Rogério (Logistics)", "Rogério (Logistics)", "Rogério (Logistics)"),
    introLine2 = listOf(
        "Just hope nobody checks the manifest. Wait... do you hear that hum on the radio?",
        "There's an old dirt strip on that island below! Cut fuel and bring her down!",
        "Missing engine, battery, radiator and two wheels. Rebuild it and we drive off this island to Redstone!"
    ),
    introActionLabels = listOf(
        "CONTINUE FLIGHT",
        "EXECUTE CRASH LANDING",
        "START ROAD TRIP"
    ),
    introSkip = "Skip Intro",

    moveLabel = "MOVE",
    steerLabel = "STEER",
    runLabel = "RUN",
    walkLabel = "WALK",
    brakeRevLabel = "BRAKE\nREV",
    gasLabel = "GAS",
    exitWagon = "EXIT",
    enterDrive = "DRIVE",
    rebuildBtn = "REBUILD",
    installPartBtn = "INSTALL",
    interactBtn = "INTERACT",
    talkBtn = "Talk",
    hoodRepairBtn = "Hood / Repair",
    carryingPrefix = "Carrying:",
    walkToWagonHint = "Walk to Wagon",
    camFirstPerson = "1st Person",
    camChase = "3rd Person",
    foodStat = "Food",
    waterStat = "Water",
    stamStat = "Stam",
    fuelStat = "FUEL",
    batStat = "BAT",
    tempStat = "TEMP",
    condStat = "COND",
    gearLabel = "GEAR",
    swapLabel = "SWAP",

    pausedTitle = "PAUSED",
    resumeTrip = "Resume Road Trip",
    saveProgress = "Save Progress",
    mainMenuBtn = "Main Menu",

    repairBenchTitle = "1998 WAGON — MECHANICS",
    customizeBtn = "Customize",
    readyToDrive = "Ready to Drive",
    scavengeParts = "Scavenge Parts",
    mapTitle = "ROUTE MAP — ISLAND TO REDSTONE",
    missionLog = "MISSION LOG",
    wagonChecklist = "WAGON CHECKLIST",
    returnToRoad = "Back to Game",
    survivalTitle = "SURVIVAL PACK",
    eatFood = "Eat",
    drinkWater = "Drink",
    sleep6h = "Sleep 6h",
    stepOutside = "Step Outside",
    openGarage = "Open Garage",
    continueBtn = "Continue"
)
