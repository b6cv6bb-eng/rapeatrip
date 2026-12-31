package com.example.engine3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.data.DashboardDecor
import com.example.data.PaintColor
import com.example.data.TireType
import com.example.data.TurnSignal
import com.example.data.VehicleState
import com.example.data.WheelStyle
import kotlin.math.sin

class VehicleRenderer {
    private var cachedPaint: PaintColor? = null
    private var bodyMesh: Mesh? = null
    private var hoodMesh: Mesh? = null
    private var trunkMesh: Mesh? = null
    private var doorLeftMesh: Mesh? = null
    private var doorRightMesh: Mesh? = null

    private var cachedWheelKey: String = ""
    private var wheelMesh: Mesh? = null

    private val engineMesh = MeshBuilder(240).apply {
        // V6/V8 iron block + intake manifold + valve covers
        addBox(0f, 0.62f, 1.48f, 0.56f, 0.42f, 0.72f, 0xFF3E4247, 0.76f)
        addBox(0f, 0.86f, 1.48f, 0.42f, 0.14f, 0.64f, 0xFFB5BAC2, 0.68f)
        addCylinderY(0f, 0.98f, 1.48f, 0.22f, 0.22f, 0.10f, 12, 0xFF1F2226, 0.82f) // Air filter housing
        addBox(-0.26f, 0.82f, 1.48f, 0.12f, 0.10f, 0.62f, 0xFFC2402A, 0.80f) // Valve cover L
        addBox(0.26f, 0.82f, 1.48f, 0.12f, 0.10f, 0.62f, 0xFFC2402A, 0.80f)  // Valve cover R
    }.build()

    private val batteryMesh = MeshBuilder(80).apply {
        addBox(-0.56f, 0.68f, 1.62f, 0.26f, 0.22f, 0.20f, 0xFF1A1B1E, 0.88f)
        addBox(-0.62f, 0.81f, 1.62f, 0.05f, 0.04f, 0.05f, 0xFFD93829, 0.85f) // + terminal
        addBox(-0.50f, 0.81f, 1.62f, 0.05f, 0.04f, 0.05f, 0xFF9AA0A6, 0.68f) // - terminal
    }.build()

    private val radiatorMesh = MeshBuilder(90).apply {
        addBox(0f, 0.62f, 1.98f, 0.92f, 0.38f, 0.09f, 0xFF9E6135, 0.72f)
        addBox(0f, 0.82f, 1.98f, 0.94f, 0.06f, 0.11f, 0xFF232528, 0.82f)
    }.build()

    private val alternatorMesh = MeshBuilder(60).apply {
        addCylinderY(0.38f, 0.74f, 1.78f, 0.10f, 0.10f, 0.16f, 10, 0xFFB0B5BC, 0.66f)
    }.build()

    private val roofRackMesh = MeshBuilder(240).apply {
        // Side rails & crossbars
        addBox(-0.68f, 1.66f, -0.35f, 0.06f, 0.07f, 1.75f, 0xFF202225, 0.75f)
        addBox(0.68f, 1.66f, -0.35f, 0.06f, 0.07f, 1.75f, 0xFF202225, 0.75f)
        addBox(0f, 1.65f, 0.42f, 1.38f, 0.05f, 0.07f, 0xFF202225, 0.75f)
        addBox(0f, 1.65f, -0.35f, 1.38f, 0.05f, 0.07f, 0xFF202225, 0.75f)
        addBox(0f, 1.65f, -1.12f, 1.38f, 0.05f, 0.07f, 0xFF202225, 0.75f)
        // Spare tire + Jerrycan + Duffel bag
        addCylinderY(-0.24f, 1.79f, -0.15f, 0.34f, 0.34f, 0.18f, 12, 0xFF1E2023, 0.94f)
        addCylinderY(-0.24f, 1.80f, -0.15f, 0.18f, 0.18f, 0.20f, 10, 0xFFADB2B8, 0.68f)
        addBox(0.38f, 1.81f, -0.15f, 0.24f, 0.26f, 0.40f, 0xFFB83227, 0.86f) // Red fuel can
        addBox(0.05f, 1.80f, -0.82f, 0.72f, 0.24f, 0.46f, 0xFF5D5342, 0.94f) // Cargo duffel
    }.build()

    private val auxLightsMesh = MeshBuilder(120).apply {
        addBox(0f, 1.68f, 0.56f, 1.15f, 0.06f, 0.08f, 0xFF1B1D20, 0.76f)
        for (lx in floatArrayOf(-0.42f, -0.14f, 0.14f, 0.42f)) {
            addBox(lx, 1.74f, 0.57f, 0.15f, 0.13f, 0.09f, 0xFF202225, 0.75f)
            addBox(lx, 1.74f, 0.62f, 0.12f, 0.10f, 0.02f, 0xFFFFF1C7, 0.40f)
        }
    }.build()

    private val storageBoxMesh = MeshBuilder(60).apply {
        addBox(0f, 0.72f, -1.62f, 1.16f, 0.36f, 0.58f, 0xFF393E46, 0.88f)
        addBox(0f, 0.91f, -1.62f, 1.18f, 0.04f, 0.60f, 0xFF22252A, 0.82f)
    }.build()

    private val steeringWheelMesh = MeshBuilder(90).apply {
        addCylinderY(0f, 0f, 0f, 0.18f, 0.18f, 0.04f, 12, 0xFF1D1E22, 0.88f)
        addBox(0f, 0f, 0f, 0.34f, 0.035f, 0.035f, 0xFF4C5058, 0.75f)
    }.build()

    private val headlightOnMesh = MeshBuilder(40).apply {
        addBox(-0.66f, 0.68f, 2.16f, 0.28f, 0.15f, 0.04f, 0xFFFFF4D2, 0.35f)
        addBox(0.66f, 0.68f, 2.16f, 0.28f, 0.15f, 0.04f, 0xFFFFF4D2, 0.35f)
    }.build()

    private val headlightOffMesh = MeshBuilder(40).apply {
        addBox(-0.66f, 0.68f, 2.16f, 0.28f, 0.15f, 0.04f, 0xFFB8C0C8, 0.65f)
        addBox(0.66f, 0.68f, 2.16f, 0.28f, 0.15f, 0.04f, 0xFFB8C0C8, 0.65f)
    }.build()

    private val brakeLightsOnMesh = MeshBuilder(40).apply {
        addBox(-0.74f, 0.74f, -2.18f, 0.22f, 0.18f, 0.04f, 0xFFFF362B, 0.35f)
        addBox(0.74f, 0.74f, -2.18f, 0.22f, 0.18f, 0.04f, 0xFFFF362B, 0.35f)
    }.build()

    private val brakeLightsOffMesh = MeshBuilder(40).apply {
        addBox(-0.74f, 0.74f, -2.18f, 0.22f, 0.18f, 0.04f, 0xFF701D18, 0.80f)
        addBox(0.74f, 0.74f, -2.18f, 0.22f, 0.18f, 0.04f, 0xFF701D18, 0.80f)
    }.build()

    private val signalLeftMesh = MeshBuilder(30).apply {
        addBox(-0.84f, 0.64f, 2.14f, 0.10f, 0.12f, 0.05f, 0xFFFFAA1D, 0.35f)
        addBox(-0.84f, 0.62f, -2.17f, 0.10f, 0.12f, 0.05f, 0xFFFFAA1D, 0.35f)
    }.build()

    private val signalRightMesh = MeshBuilder(30).apply {
        addBox(0.84f, 0.64f, 2.14f, 0.10f, 0.12f, 0.05f, 0xFFFFAA1D, 0.35f)
        addBox(0.84f, 0.62f, -2.17f, 0.10f, 0.12f, 0.05f, 0xFFFFAA1D, 0.35f)
    }.build()

    private val decorHulaMesh = MeshBuilder(50).apply {
        addCylinderY(0f, 0.04f, 0f, 0.035f, 0.025f, 0.08f, 8, 0xFF47A652, 0.9f)
        addSphere(0f, 0.11f, 0f, 0.025f, 0.035f, 0.025f, 6, 8, 0xFFD9A682, 0.9f)
    }.build()

    private val decorDiceMesh = MeshBuilder(40).apply {
        addBox(-0.04f, -0.05f, 0f, 0.055f, 0.055f, 0.055f, 0xFFF28C28, 0.85f)
        addBox(0.04f, -0.08f, 0.01f, 0.055f, 0.055f, 0.055f, 0xFFF28C28, 0.85f)
    }.build()

    private val decorCompassMesh = MeshBuilder(40).apply {
        addSphere(0f, 0.04f, 0f, 0.045f, 0.045f, 0.045f, 8, 10, 0xFF282C32, 0.72f)
        addBox(0f, 0.04f, 0.042f, 0.05f, 0.02f, 0.01f, 0xFF66E29D, 0.40f)
    }.build()

    private val tmpModel = FloatArray(16)
    private val tmpSub = FloatArray(16)
    private val tmpMvp = FloatArray(16)
    private val tmpNorm = FloatArray(9)

    private fun ensureBodyMeshes(paint: PaintColor) {
        if (cachedPaint == paint && bodyMesh != null) return
        cachedPaint = paint
        bodyMesh?.dispose(); hoodMesh?.dispose(); trunkMesh?.dispose()
        doorLeftMesh?.dispose(); doorRightMesh?.dispose()

        val pCol = paint.hex
        val trimCol = paint.trimHex
        val chrome = 0xFFD5DCE4
        val glass = 0xFF283A47
        val interior = 0xFF423229

        bodyMesh = MeshBuilder(900).apply {
            // Lower chassis frame
            addBox(0f, 0.36f, 0f, 1.72f, 0.20f, 4.18f, 0xFF1F2124, 0.88f)
            // Front & rear chrome bumpers
            addBox(0f, 0.42f, 2.18f, 1.88f, 0.16f, 0.16f, chrome, 0.65f)
            addBox(0f, 0.42f, -2.18f, 1.88f, 0.16f, 0.16f, chrome, 0.65f)
            // Front grille & radiator fascia
            addBox(0f, 0.68f, 2.14f, 1.02f, 0.24f, 0.06f, 0xFF2B2E33, 0.72f)
            addBox(0f, 0.68f, 2.15f, 0.96f, 0.04f, 0.07f, chrome, 0.65f)
            // Front fenders (flanking engine bay!)
            addBox(-0.79f, 0.68f, 1.48f, 0.22f, 0.46f, 1.28f, pCol, 0.82f)
            addBox(0.79f, 0.68f, 1.48f, 0.22f, 0.46f, 1.28f, pCol, 0.82f)
            // Rear quarter panels & woodgrain trim
            addBox(-0.79f, 0.68f, -1.32f, 0.22f, 0.50f, 1.62f, pCol, 0.82f)
            addBox(0.79f, 0.68f, -1.32f, 0.22f, 0.50f, 1.62f, pCol, 0.82f)
            addBox(-0.905f, 0.66f, -0.35f, 0.02f, 0.28f, 3.10f, trimCol, 0.88f)
            addBox(0.905f, 0.66f, -0.35f, 0.02f, 0.28f, 3.10f, trimCol, 0.88f)
            // Cabin floor, seats & dashboard
            addBox(0f, 0.46f, -0.35f, 1.56f, 0.08f, 2.95f, interior, 0.94f)
            addBox(-0.42f, 0.66f, 0.16f, 0.52f, 0.36f, 0.50f, 0xFF5A4232, 0.94f) // Driver seat
            addBox(-0.42f, 0.98f, -0.04f, 0.48f, 0.48f, 0.14f, 0xFF5A4232, 0.94f)
            addBox(0.42f, 0.66f, 0.16f, 0.52f, 0.36f, 0.50f, 0xFF5A4232, 0.94f)  // Passenger seat
            addBox(0.42f, 0.98f, -0.04f, 0.48f, 0.48f, 0.14f, 0xFF5A4232, 0.94f)
            addBox(0f, 0.72f, -0.68f, 1.46f, 0.34f, 0.48f, 0xFF5A4232, 0.94f)   // Rear bench
            // Dashboard console
            addBox(0f, 0.88f, 0.74f, 1.52f, 0.26f, 0.34f, 0xFF2B2420, 0.90f)
            addBox(-0.42f, 0.90f, 0.58f, 0.42f, 0.14f, 0.04f, 0xFF265C4B, 0.45f) // Illuminated green 1998 cluster
            // Roof & Pillars (Station Wagon long roofline!)
            addBox(0f, 1.58f, -0.45f, 1.58f, 0.09f, 2.75f, pCol, 0.82f)
            // Windshield + A/B/C/D Pillars
            addBox(0f, 1.24f, 0.82f, 1.48f, 0.58f, 0.05f, glass, 0.62f)
            addBox(-0.77f, 1.26f, 0.78f, 0.09f, 0.58f, 0.10f, pCol, 0.82f)
            addBox(0.77f, 1.26f, 0.78f, 0.09f, 0.58f, 0.10f, pCol, 0.82f)
            addBox(-0.77f, 1.26f, -0.22f, 0.09f, 0.58f, 0.12f, pCol, 0.82f)
            addBox(0.77f, 1.26f, -0.22f, 0.09f, 0.58f, 0.12f, pCol, 0.82f)
            addBox(-0.77f, 1.26f, -1.78f, 0.11f, 0.58f, 0.16f, pCol, 0.82f)
            addBox(0.77f, 1.26f, -1.78f, 0.11f, 0.58f, 0.16f, pCol, 0.82f)
            // Rear side windows
            addBox(-0.78f, 1.24f, -1.0f, 0.04f, 0.44f, 1.38f, glass, 0.62f)
            addBox(0.78f, 1.24f, -1.0f, 0.04f, 0.44f, 1.38f, glass, 0.62f)
        }.build()

        // Hood pivoted at windshield cowl (z = 0.86, y = 0.94)
        hoodMesh = MeshBuilder(120).apply {
            addBox(0f, 0.02f, 0.64f, 1.36f, 0.07f, 1.26f, pCol, 0.82f)
            addBox(0f, 0.06f, 0.60f, 0.68f, 0.03f, 1.05f, pCol, 0.82f) // Hood power bulge
        }.build()

        // Rear hatch pivoted at roof edge (z = -1.82, y = 1.54)
        trunkMesh = MeshBuilder(120).apply {
            addBox(0f, -0.30f, -0.15f, 1.44f, 0.52f, 0.07f, glass, 0.62f)
            addBox(0f, -0.76f, -0.22f, 1.48f, 0.48f, 0.10f, pCol, 0.82f)
            addBox(0f, -0.80f, -0.27f, 0.42f, 0.12f, 0.03f, chrome, 0.65f)
        }.build()

        // Driver door (pivoted at front hinge x = -0.86, z = 0.72)
        doorLeftMesh = MeshBuilder(90).apply {
            addBox(0.05f, 0.24f, -0.45f, 0.10f, 0.48f, 0.96f, pCol, 0.82f)
            addBox(0.04f, 0.22f, -0.45f, 0.12f, 0.24f, 0.92f, trimCol, 0.88f)
            addBox(0.05f, 0.66f, -0.45f, 0.05f, 0.36f, 0.86f, glass, 0.62f)
        }.build()

        // Passenger door (pivoted at front hinge x = +0.86, z = 0.72)
        doorRightMesh = MeshBuilder(90).apply {
            addBox(-0.05f, 0.24f, -0.45f, 0.10f, 0.48f, 0.96f, pCol, 0.82f)
            addBox(-0.04f, 0.22f, -0.45f, 0.12f, 0.24f, 0.92f, trimCol, 0.88f)
            addBox(-0.05f, 0.66f, -0.45f, 0.05f, 0.36f, 0.86f, glass, 0.62f)
        }.build()
    }

    private fun ensureWheelMesh(style: WheelStyle, tire: TireType) {
        val key = "${style.name}_${tire.name}"
        if (key == cachedWheelKey && wheelMesh != null) return
        cachedWheelKey = key
        wheelMesh?.dispose()

        val radius = when (tire) {
            TireType.HIGHWAY_TOURING -> 0.35f
            TireType.ALL_TERRAIN -> 0.38f
            TireType.HEAVY_MUD -> 0.41f
        }
        val width = when (tire) {
            TireType.HIGHWAY_TOURING -> 0.23f
            TireType.ALL_TERRAIN -> 0.26f
            TireType.HEAVY_MUD -> 0.30f
        }
        val rimColor = when (style) {
            WheelStyle.STEEL_RIMS -> 0xFFA2A8B0
            WheelStyle.ALLOY_SPOKES -> 0xFFE2E7ED
            WheelStyle.OFFROAD_BEADLOCK -> 0xFF2B2E33
        }

        wheelMesh = MeshBuilder(180).apply {
            addCylinderX(0f, 0f, 0f, radius, width, 14, 0xFF191A1D, 0.95f)
            addCylinderX(0f, 0f, 0f, radius * 0.58f, width + 0.02f, 12, rimColor, 0.66f)
            addCylinderX(0f, 0f, 0f, radius * 0.22f, width + 0.04f, 8, 0xFF24262A, 0.72f)
        }.build()
    }

    fun drawVehicle(
        v: VehicleState,
        timeSec: Float,
        viewProjMatrix: FloatArray,
        uModelLoc: Int,
        uMvpLoc: Int,
        uNormLoc: Int
    ) {
        ensureBodyMeshes(v.paintColor)
        ensureWheelMesh(v.wheelStyle, v.tireType)

        val rideLift = v.suspensionTier.rideHeight
        val bodyMatrix = tmpModel
        Matrix.setIdentityM(bodyMatrix, 0)
        Matrix.translateM(bodyMatrix, 0, v.x, v.y + rideLift, v.z)
        Matrix.rotateM(bodyMatrix, 0, Math.toDegrees(v.heading.toDouble()).toFloat(), 0f, 1f, 0f)
        Matrix.rotateM(bodyMatrix, 0, v.pitch, 1f, 0f, 0f)
        Matrix.rotateM(bodyMatrix, 0, v.roll, 0f, 0f, 1f)

        bodyMesh?.let { drawPart(it, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc) }

        // Installed Engine Bay Components
        if (v.engineInstalled) drawPart(engineMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        if (v.batteryInstalled) drawPart(batteryMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        if (v.radiatorInstalled) drawPart(radiatorMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        if (v.alternatorInstalled) drawPart(alternatorMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Customizations
        if (v.roofRackInstalled) drawPart(roofRackMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        if (v.auxHeadlightsInstalled) drawPart(auxLightsMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        if (v.storageCompartmentInstalled) drawPart(storageBoxMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Headlights, Brake lights, Turn Signals
        drawPart(if (v.headlightsOn) headlightOnMesh else headlightOffMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        drawPart(if (v.brakeLightsOn) brakeLightsOnMesh else brakeLightsOffMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        val blinkOn = ((timeSec * 2.4f).toInt() % 2) == 0
        if (blinkOn && (v.turnSignal == TurnSignal.LEFT || v.turnSignal == TurnSignal.HAZARD)) {
            drawPart(signalLeftMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }
        if (blinkOn && (v.turnSignal == TurnSignal.RIGHT || v.turnSignal == TurnSignal.HAZARD)) {
            drawPart(signalRightMesh, bodyMatrix, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }

        // Steering wheel
        Matrix.setIdentityM(tmpSub, 0)
        System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
        Matrix.translateM(tmpSub, 0, -0.42f, 0.96f, 0.45f)
        Matrix.rotateM(tmpSub, 0, 68f, 1f, 0f, 0f)
        Matrix.rotateM(tmpSub, 0, Math.toDegrees(v.steerAngle.toDouble()).toFloat() * 3.5f, 0f, 1f, 0f)
        drawPart(steeringWheelMesh, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Dashboard Decor
        when (v.dashboardDecor) {
            DashboardDecor.HULA_DANCER -> {
                System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
                Matrix.translateM(tmpSub, 0, 0.05f, 1.02f, 0.72f)
                Matrix.rotateM(tmpSub, 0, sin(timeSec * 4.5f) * 10f + v.roll * 1.5f, 0f, 0f, 1f)
                drawPart(decorHulaMesh, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
            }
            DashboardDecor.FUZZY_DICE -> {
                System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
                Matrix.translateM(tmpSub, 0, 0f, 1.46f, 0.68f)
                Matrix.rotateM(tmpSub, 0, v.roll * 2.5f, 0f, 0f, 1f)
                drawPart(decorDiceMesh, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
            }
            DashboardDecor.MINI_COMPASS -> {
                System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
                Matrix.translateM(tmpSub, 0, -0.14f, 1.02f, 0.70f)
                drawPart(decorCompassMesh, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
            }
            DashboardDecor.NONE -> {}
        }

        // Pivoting Hood
        System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
        Matrix.translateM(tmpSub, 0, 0f, 0.94f, 0.86f)
        if (v.hoodOpen) Matrix.rotateM(tmpSub, 0, -52f, 1f, 0f, 0f)
        hoodMesh?.let { drawPart(it, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc) }

        // Pivoting Rear Hatch
        System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
        Matrix.translateM(tmpSub, 0, 0f, 1.54f, -1.82f)
        if (v.trunkOpen) Matrix.rotateM(tmpSub, 0, -74f, 1f, 0f, 0f)
        trunkMesh?.let { drawPart(it, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc) }

        // Pivoting Doors
        System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
        Matrix.translateM(tmpSub, 0, -0.86f, 0.48f, 0.72f)
        if (v.driverDoorOpen) Matrix.rotateM(tmpSub, 0, -58f, 0f, 1f, 0f)
        doorLeftMesh?.let { drawPart(it, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc) }

        System.arraycopy(bodyMatrix, 0, tmpSub, 0, 16)
        Matrix.translateM(tmpSub, 0, 0.86f, 0.48f, 0.72f)
        if (v.passengerDoorOpen) Matrix.rotateM(tmpSub, 0, 58f, 0f, 1f, 0f)
        doorRightMesh?.let { drawPart(it, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc) }

        // 4 Wheels (only drawn if installed!)
        val wheel = wheelMesh ?: return
        val wBaseY = 0.36f
        val wheelSpecs = listOf(
            Triple(-0.84f, 1.38f, v.tireFlHealth > 5f) to true,
            Triple(0.84f, 1.38f, v.tireFrHealth > 5f) to true,
            Triple(-0.84f, -1.32f, v.tireRlHealth > 5f) to false,
            Triple(0.84f, -1.32f, v.tireRrHealth > 5f) to false
        )
        for ((spec, isFront) in wheelSpecs) {
            val (wx, wz, present) = spec
            if (!present) continue
            Matrix.setIdentityM(tmpSub, 0)
            Matrix.translateM(tmpSub, 0, v.x, v.y, v.z)
            Matrix.rotateM(tmpSub, 0, Math.toDegrees(v.heading.toDouble()).toFloat(), 0f, 1f, 0f)
            Matrix.translateM(tmpSub, 0, wx, wBaseY, wz)
            if (isFront) {
                Matrix.rotateM(tmpSub, 0, Math.toDegrees(v.steerAngle.toDouble()).toFloat(), 0f, 1f, 0f)
            }
            Matrix.rotateM(tmpSub, 0, Math.toDegrees(v.wheelSpin.toDouble()).toFloat(), 1f, 0f, 0f)
            drawPart(wheel, tmpSub, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }
    }

    private fun drawPart(
        mesh: Mesh,
        modelMatrix: FloatArray,
        viewProjMatrix: FloatArray,
        uModelLoc: Int,
        uMvpLoc: Int,
        uNormLoc: Int
    ) {
        Matrix.multiplyMM(tmpMvp, 0, viewProjMatrix, 0, modelMatrix, 0)
        tmpNorm[0] = modelMatrix[0]; tmpNorm[1] = modelMatrix[1]; tmpNorm[2] = modelMatrix[2]
        tmpNorm[3] = modelMatrix[4]; tmpNorm[4] = modelMatrix[5]; tmpNorm[5] = modelMatrix[6]
        tmpNorm[6] = modelMatrix[8]; tmpNorm[7] = modelMatrix[9]; tmpNorm[8] = modelMatrix[10]

        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, tmpMvp, 0)
        GLES30.glUniformMatrix3fv(uNormLoc, 1, false, tmpNorm, 0)
        mesh.draw()
    }

    fun dispose() {
        bodyMesh?.dispose(); hoodMesh?.dispose(); trunkMesh?.dispose()
        doorLeftMesh?.dispose(); doorRightMesh?.dispose(); wheelMesh?.dispose()
        engineMesh.dispose(); batteryMesh.dispose(); radiatorMesh.dispose(); alternatorMesh.dispose()
        roofRackMesh.dispose(); auxLightsMesh.dispose(); storageBoxMesh.dispose()
        steeringWheelMesh.dispose(); headlightOnMesh.dispose(); headlightOffMesh.dispose()
        brakeLightsOnMesh.dispose(); brakeLightsOffMesh.dispose()
        signalLeftMesh.dispose(); signalRightMesh.dispose()
        decorHulaMesh.dispose(); decorDiceMesh.dispose(); decorCompassMesh.dispose()
    }
}
