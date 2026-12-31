package com.example.engine3d

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.ActiveOverlay
import com.example.data.CameraMode
import com.example.data.CharacterId
import com.example.data.CharacterState
import com.example.data.TrafficVehicle
import com.example.data.VehicleState
import com.example.data.WorldInteractable
import com.example.data.WorldInteractableType
import com.example.data.WorldPedestrian
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class RenderSceneSnapshot(
    val dante: CharacterState,
    val rogerio: CharacterState,
    val activeCharacter: CharacterId,
    val vehicle: VehicleState,
    val interactables: List<WorldInteractable>,
    val traffic: List<TrafficVehicle>,
    val pedestrians: List<WorldPedestrian>,
    val cameraMode: CameraMode,
    val activeOverlay: ActiveOverlay,
    val timeOfDayHours: Float,
    val cameraOrbitYaw: Float,
    val cameraPitch: Float = 0f,
    val drawDistanceZ: Float = 620f
)

class GameRenderer(
    private val snapshotProvider: () -> RenderSceneSnapshot,
    private val onStepSimulation: (Float) -> Unit
) : GLSurfaceView.Renderer {

    private lateinit var worldShader: ShaderProgram
    private lateinit var skyShader: ShaderProgram
    private lateinit var skyDome: Mesh
    private lateinit var terrainChunks: List<Pair<Float, Mesh>>
    private lateinit var propChunks: List<WorldChunkProps>
    private lateinit var vehicleRenderer: VehicleRenderer
    private lateinit var characterRenderer: CharacterRenderer

    // Reusable dynamic prop meshes
    private lateinit var pickupBoxMesh: Mesh
    private lateinit var pickupWheelMesh: Mesh
    private lateinit var beaconMarkerMesh: Mesh
    private lateinit var trafficCarMesh: Mesh
    private lateinit var trafficTruckMesh: Mesh
    private lateinit var pedMesh: Mesh

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val normalMatrix = FloatArray(9)

    private var camX = -10f
    private var camY = 5f
    private var camZ = -210f
    private var camLookX = -10f
    private var camLookY = 1.5f
    private var camLookZ = -195f

    private var lastFrameNs = 0L
    private var elapsedSec = 0f
    private var viewportWidth = 1280
    private var viewportHeight = 720

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        GLES30.glClearColor(0.08f, 0.06f, 0.09f, 1f)

        worldShader = ShaderProgram(
            ShaderProgram.WORLD_VERTEX_SHADER,
            ShaderProgram.WORLD_FRAGMENT_SHADER
        )
        skyShader = ShaderProgram(
            ShaderProgram.SKY_VERTEX_SHADER,
            ShaderProgram.SKY_FRAGMENT_SHADER
        )

        skyDome = MeshBuilder(600).apply { addSkyDome(950f) }.build()
        terrainChunks = WorldTerrain.buildWorldTerrainChunks()
        propChunks = WorldBuilder.buildStaticWorldChunks().first
        vehicleRenderer = VehicleRenderer()
        characterRenderer = CharacterRenderer()

        pickupBoxMesh = MeshBuilder(90).apply {
            addBox(0f, 0.35f, 0f, 0.56f, 0.44f, 0.46f, 0xFFE68A2E, 0.78f)
            addBox(0f, 0.60f, 0f, 0.34f, 0.08f, 0.28f, 0xFF282C34, 0.72f)
            addSphere(0f, 0.92f, 0f, 0.10f, 0.10f, 0.10f, 6, 8, 0xFF66E29D, 0.35f)
        }.build()

        pickupWheelMesh = MeshBuilder(120).apply {
            addCylinderX(0f, 0.40f, 0f, 0.36f, 0.24f, 12, 0xFF1D1F22, 0.94f)
            addCylinderX(0f, 0.40f, 0f, 0.20f, 0.26f, 10, 0xFFD4D8DE, 0.68f)
            addSphere(0f, 0.96f, 0f, 0.10f, 0.10f, 0.10f, 6, 8, 0xFF66E29D, 0.35f)
        }.build()

        beaconMarkerMesh = MeshBuilder(40).apply {
            addSphere(0f, 1.8f, 0f, 0.22f, 0.22f, 0.22f, 6, 8, 0xFFF28C28, 0.35f)
        }.build()

        trafficCarMesh = MeshBuilder(200).apply {
            addBox(0f, 0.56f, 0f, 1.82f, 0.56f, 4.1f, 0xFF4A6B82, 0.82f)
            addBox(0f, 1.06f, -0.2f, 1.56f, 0.48f, 2.0f, 0xFF3E586B, 0.78f)
            addBox(-0.65f, 0.60f, 2.06f, 0.26f, 0.14f, 0.04f, 0xFFFFF1C7, 0.35f)
            addBox(0.65f, 0.60f, 2.06f, 0.26f, 0.14f, 0.04f, 0xFFFFF1C7, 0.35f)
            addBox(-0.68f, 0.62f, -2.06f, 0.22f, 0.14f, 0.04f, 0xFFFF362B, 0.35f)
            addBox(0.68f, 0.62f, -2.06f, 0.22f, 0.14f, 0.04f, 0xFFFF362B, 0.35f)
            for ((wx, wz) in listOf(-0.84f to 1.3f, 0.84f to 1.3f, -0.84f to -1.3f, 0.84f to -1.3f)) {
                addCylinderX(wx, 0.32f, wz, 0.32f, 0.22f, 10, 0xFF1A1B1E, 0.94f)
            }
        }.build()

        trafficTruckMesh = MeshBuilder(220).apply {
            addBox(0f, 0.82f, 1.4f, 2.15f, 1.2f, 2.2f, 0xFFA64332, 0.84f) // Cab
            addBox(0f, 1.48f, -1.3f, 2.25f, 2.1f, 3.8f, 0xFFD9D3C7, 0.90f) // Cargo box
            addBox(-0.78f, 0.65f, 2.52f, 0.28f, 0.16f, 0.04f, 0xFFFFF1C7, 0.35f)
            addBox(0.78f, 0.65f, 2.52f, 0.28f, 0.16f, 0.04f, 0xFFFFF1C7, 0.35f)
            for ((wx, wz) in listOf(-0.98f to 1.6f, 0.98f to 1.6f, -0.98f to -1.9f, 0.98f to -1.9f)) {
                addCylinderX(wx, 0.42f, wz, 0.42f, 0.28f, 10, 0xFF1A1B1E, 0.94f)
            }
        }.build()

        pedMesh = MeshBuilder(140).apply {
            addBox(-0.10f, 0.38f, 0f, 0.13f, 0.74f, 0.14f, 0xFF2E3B4E, 0.94f)
            addBox(0.10f, 0.38f, 0f, 0.13f, 0.74f, 0.14f, 0xFF2E3B4E, 0.94f)
            addBox(0f, 1.02f, 0f, 0.40f, 0.56f, 0.24f, 0xFF8C5A46, 0.92f)
            addBox(0f, 1.44f, 0f, 0.22f, 0.24f, 0.22f, 0xFFD9A682, 0.94f)
            addBox(0f, 1.56f, 0f, 0.24f, 0.08f, 0.24f, 0xFF2B221D, 0.95f)
        }.build()

        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 58f, aspect, 0.25f, 1400f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs
        elapsedSec += dt

        onStepSimulation(dt)
        val scene = snapshotProvider()

        updateCamera(scene, dt)
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val atmos = computeAtmosphere(scene.timeOfDayHours)

        // 1. Render Sky Dome centered on camera
        GLES30.glDepthMask(false)
        GLES30.glDisable(GLES30.GL_CULL_FACE)
        skyShader.use()
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, camX, camY - 12f, camZ)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(skyShader.getUniformLocation("uMVP"), 1, false, mvpMatrix, 0)
        GLES30.glUniform3fv(skyShader.getUniformLocation("uSkyTop"), 1, atmos.skyTop, 0)
        GLES30.glUniform3fv(skyShader.getUniformLocation("uSkyMid"), 1, atmos.skyMid, 0)
        GLES30.glUniform3fv(skyShader.getUniformLocation("uSkyHorizon"), 1, atmos.skyHorizon, 0)
        GLES30.glUniform3fv(skyShader.getUniformLocation("uSunDir"), 1, atmos.sunDir, 0)
        GLES30.glUniform3fv(skyShader.getUniformLocation("uSunColor"), 1, atmos.sunColor, 0)
        GLES30.glUniform1f(skyShader.getUniformLocation("uNightFactor"), atmos.nightFactor)
        GLES30.glUniform1f(skyShader.getUniformLocation("uTime"), elapsedSec)
        skyDome.draw()
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glDepthMask(true)

        // 2. Render Lit 3D World
        worldShader.use()
        val uModelLoc = worldShader.getUniformLocation("uModel")
        val uMvpLoc = worldShader.getUniformLocation("uMVP")
        val uNormLoc = worldShader.getUniformLocation("uNormalMat")

        GLES30.glUniform3f(worldShader.getUniformLocation("uCameraPos"), camX, camY, camZ)
        GLES30.glUniform3fv(worldShader.getUniformLocation("uSunDir"), 1, atmos.sunDir, 0)
        GLES30.glUniform3fv(worldShader.getUniformLocation("uSunColor"), 1, atmos.sunColor, 0)
        GLES30.glUniform3fv(worldShader.getUniformLocation("uSkyAmbient"), 1, atmos.skyAmbient, 0)
        GLES30.glUniform3fv(worldShader.getUniformLocation("uGroundAmbient"), 1, atmos.groundAmbient, 0)
        GLES30.glUniform3fv(worldShader.getUniformLocation("uFogColor"), 1, atmos.fogColor, 0)
        GLES30.glUniform1f(worldShader.getUniformLocation("uFogDensity"), atmos.fogDensity)
        GLES30.glUniform1f(worldShader.getUniformLocation("uTime"), elapsedSec)

        // Station Wagon Headlights Uniforms
        val v = scene.vehicle
        val hSin = sin(v.heading)
        val hCos = cos(v.heading)
        val hlPower = if (v.headlightsOn && v.batteryInstalled && v.batteryCharge > 2f) {
            (if (v.auxHeadlightsInstalled) 1.55f else 1.0f) * (v.headlightHealth / 100f).coerceAtLeast(0.25f)
        } else 0f
        GLES30.glUniform3f(
            worldShader.getUniformLocation("uHeadlightPos"),
            v.x + hSin * 2.15f, v.y + 0.8f, v.z + hCos * 2.15f
        )
        GLES30.glUniform3f(
            worldShader.getUniformLocation("uHeadlightDir"),
            hSin, -0.09f, hCos
        )
        GLES30.glUniform1f(worldShader.getUniformLocation("uHeadlightPower"), hlPower)

        // Nearest warm local light (Diner / Gas Station / Campfire / Federal Complex)
        val localLight = findNearestLocalLight(camZ)
        GLES30.glUniform3f(
            worldShader.getUniformLocation("uLocalLightPos"),
            localLight.first, localLight.second, localLight.third
        )
        GLES30.glUniform3f(
            worldShader.getUniformLocation("uLocalLightColor"),
            1.0f, 0.68f, 0.34f
        )

        // Identity matrix for static world terrain & prop chunks
        Matrix.setIdentityM(modelMatrix, 0)
        setIdentityNormal(normalMatrix)
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, viewProjMatrix, 0)
        GLES30.glUniformMatrix3fv(uNormLoc, 1, false, normalMatrix, 0)

        for ((centerZ, chunkMesh) in terrainChunks) {
            if (abs(centerZ - camZ) < scene.drawDistanceZ) {
                chunkMesh.draw()
            }
        }
        for (chunk in propChunks) {
            if (abs(chunk.centerZ - camZ) < scene.drawDistanceZ + 30f) {
                chunk.mesh.draw()
            }
        }

        // 3. Draw Scavengeable Car Parts & Interactive Beacons
        for (item in scene.interactables) {
            if (item.collected) continue
            if (abs(item.z - camZ) > 360f) continue
            val iy = WorldTerrain.terrainHeight(item.x, item.z)
            Matrix.setIdentityM(modelMatrix, 0)
            if (item.type == WorldInteractableType.SCAVENGE_PART) {
                val bob = sin(elapsedSec * 2.5f + item.x) * 0.08f
                Matrix.translateM(modelMatrix, 0, item.x, iy + bob, item.z)
                Matrix.rotateM(modelMatrix, 0, elapsedSec * 38f, 0f, 1f, 0f)
                val mesh = if (item.partType?.name?.contains("TIRE") == true) pickupWheelMesh else pickupBoxMesh
                drawWithMatrix(mesh, modelMatrix, uModelLoc, uMvpLoc, uNormLoc)
            }
        }

        // 4. Draw Traffic Vehicles
        for (car in scene.traffic) {
            if (abs(car.z - camZ) > 400f) continue
            val cy = WorldTerrain.terrainHeight(car.x, car.z)
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, car.x, cy, car.z)
            Matrix.rotateM(modelMatrix, 0, Math.toDegrees(car.heading.toDouble()).toFloat(), 0f, 1f, 0f)
            drawWithMatrix(if (car.isTruck) trafficTruckMesh else trafficCarMesh, modelMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }

        // 5. Draw Pedestrians
        for (ped in scene.pedestrians) {
            if (abs(ped.z - camZ) > 260f) continue
            val py = WorldTerrain.terrainHeight(ped.x, ped.z)
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, ped.x, py, ped.z)
            Matrix.rotateM(modelMatrix, 0, Math.toDegrees(ped.heading.toDouble()).toFloat(), 0f, 1f, 0f)
            drawWithMatrix(pedMesh, modelMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }

        // 6. Draw 1998 Station Wagon
        vehicleRenderer.drawVehicle(v, elapsedSec, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // 7. Draw Dante & Rogério (hide active player's own mesh in First-Person / Cockpit so camera never clips inside head!)
        val hideActiveInFirstPerson =
            scene.activeOverlay != ActiveOverlay.UNDER_HOOD_REPAIR &&
                scene.activeOverlay != ActiveOverlay.CUSTOMIZATION &&
                (scene.cameraMode == CameraMode.FIRST_PERSON || scene.cameraMode == CameraMode.COCKPIT)

        if (!hideActiveInFirstPerson || scene.activeCharacter != CharacterId.DANTE) {
            characterRenderer.drawCharacter(scene.dante, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }
        if (!hideActiveInFirstPerson || scene.activeCharacter != CharacterId.ROGERIO) {
            characterRenderer.drawCharacter(scene.rogerio, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }
    }

    private fun updateCamera(scene: RenderSceneSnapshot, dt: Float) {
        val active = if (scene.activeCharacter == CharacterId.DANTE) scene.dante else scene.rogerio
        val v = scene.vehicle

        val targetPosX: Float
        val targetPosY: Float
        val targetPosZ: Float
        val lookAtX: Float
        val lookAtY: Float
        val lookAtZ: Float

        val smoothRate = (dt * 7.5f).coerceIn(0.05f, 1.0f)

        if (scene.activeOverlay == ActiveOverlay.UNDER_HOOD_REPAIR ||
            scene.activeOverlay == ActiveOverlay.CUSTOMIZATION
        ) {
            val sideOffset = if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 3.8f else 0.9f
            val dist = if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 4.8f else 3.3f
            val angle = v.heading + (if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 0.72f else 0.25f)
            targetPosX = v.x + sin(angle) * dist + cos(v.heading) * sideOffset * 0.25f
            targetPosY = v.y + if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 2.2f else 2.0f
            targetPosZ = v.z + cos(angle) * dist
            lookAtX = v.x + sin(v.heading) * (if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 0.2f else 1.4f)
            lookAtY = v.y + 0.85f
            lookAtZ = v.z + cos(v.heading) * (if (scene.activeOverlay == ActiveOverlay.CUSTOMIZATION) 0.2f else 1.4f)
        } else if (active.insideVehicle && (scene.cameraMode == CameraMode.COCKPIT || scene.cameraMode == CameraMode.FIRST_PERSON)) {
            val hSin = sin(v.heading)
            val hCos = cos(v.heading)
            val lookAngle = v.heading + scene.cameraOrbitYaw
            val lSin = sin(lookAngle)
            val lCos = cos(lookAngle)
            val pTan = sin(scene.cameraPitch)
            // Driver seat eye position inside station wagon
            val eyeLocalX = -0.42f
            val eyeLocalZ = 0.20f
            targetPosX = v.x + hCos * eyeLocalX + hSin * eyeLocalZ
            targetPosY = v.y + v.suspensionTier.rideHeight + 1.26f
            targetPosZ = v.z - hSin * eyeLocalX + hCos * eyeLocalZ
            lookAtX = targetPosX + lSin * 18f
            lookAtY = targetPosY - 0.12f + v.pitch * 0.2f + pTan * 12f
            lookAtZ = targetPosZ + lCos * 18f
            camX = targetPosX; camY = targetPosY; camZ = targetPosZ
            camLookX = lookAtX; camLookY = lookAtY; camLookZ = lookAtZ
            Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, camLookX, camLookY, camLookZ, 0f, 1f, 0f)
            return
        } else if (active.insideVehicle) {
            val camAngle = v.heading + scene.cameraOrbitYaw
            val dist = 7.4f + (abs(v.speed) * 0.08f).coerceAtMost(1.8f)
            targetPosX = v.x - sin(camAngle) * dist
            targetPosZ = v.z - cos(camAngle) * dist
            val groundAtCam = WorldTerrain.terrainHeight(targetPosX, targetPosZ)
            targetPosY = maxOf(v.y + 3.0f, groundAtCam + 1.5f)
            lookAtX = v.x + sin(v.heading) * 4.0f
            lookAtY = v.y + 1.15f
            lookAtZ = v.z + cos(v.heading) * 4.0f
        } else if (scene.cameraMode == CameraMode.FIRST_PERSON) {
            // True First-Person On-Foot Eye Camera with gentle walk bob & pitch look
            val walkBob = if (active.speed > 0.2f) sin(active.animPhase * 9.5f) * 0.045f else 0f
            val lookAngle = active.heading
            val lSin = sin(lookAngle)
            val lCos = cos(lookAngle)
            val pitchSin = sin(scene.cameraPitch)
            targetPosX = active.x
            targetPosY = active.y + 1.62f + walkBob
            targetPosZ = active.z
            lookAtX = targetPosX + lSin * 14f
            lookAtY = targetPosY + pitchSin * 14f
            lookAtZ = targetPosZ + lCos * 14f
            camX = targetPosX; camY = targetPosY; camZ = targetPosZ
            camLookX = lookAtX; camLookY = lookAtY; camLookZ = lookAtZ
            Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, camLookX, camLookY, camLookZ, 0f, 1f, 0f)
            return
        } else {
            val camAngle = active.heading + scene.cameraOrbitYaw
            val dist = 4.6f
            targetPosX = active.x - sin(camAngle) * dist
            targetPosZ = active.z - cos(camAngle) * dist
            val groundAtCam = WorldTerrain.terrainHeight(targetPosX, targetPosZ)
            targetPosY = maxOf(active.y + 2.25f, groundAtCam + 1.2f)
            lookAtX = active.x
            lookAtY = active.y + 1.32f
            lookAtZ = active.z
        }

        camX += (targetPosX - camX) * smoothRate
        camY += (targetPosY - camY) * smoothRate
        camZ += (targetPosZ - camZ) * smoothRate
        camLookX += (lookAtX - camLookX) * smoothRate
        camLookY += (lookAtY - camLookY) * smoothRate
        camLookZ += (lookAtZ - camLookZ) * smoothRate

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, camLookX, camLookY, camLookZ, 0f, 1f, 0f)
    }

    private fun drawWithMatrix(
        mesh: Mesh,
        mat: FloatArray,
        uModelLoc: Int,
        uMvpLoc: Int,
        uNormLoc: Int
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, mat, 0)
        normalMatrix[0] = mat[0]; normalMatrix[1] = mat[1]; normalMatrix[2] = mat[2]
        normalMatrix[3] = mat[4]; normalMatrix[4] = mat[5]; normalMatrix[5] = mat[6]
        normalMatrix[6] = mat[8]; normalMatrix[7] = mat[9]; normalMatrix[8] = mat[10]
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, mat, 0)
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix3fv(uNormLoc, 1, false, normalMatrix, 0)
        mesh.draw()
    }

    private fun setIdentityNormal(n: FloatArray) {
        n[0] = 1f; n[1] = 0f; n[2] = 0f
        n[3] = 0f; n[4] = 1f; n[5] = 0f
        n[6] = 0f; n[7] = 0f; n[8] = 1f
    }

    private fun findNearestLocalLight(z: Float): Triple<Float, Float, Float> = when {
        z < 120f -> Triple(-18f, WorldTerrain.terrainHeight(-18f, -218f) + 3.5f, -218f)
        z < 500f -> Triple(WorldTerrain.roadCenterX(332f) + 12f, 3.2f, 332f)
        z < 1140f -> Triple(WorldTerrain.roadCenterX(925f) - 11f, 6.2f, 925f)
        z < 1660f -> Triple(WorldTerrain.roadCenterX(1500f), WorldTerrain.roadElevation(1500f) + 5.2f, 1500f)
        else -> Triple(0f, WorldTerrain.terrainHeight(0f, 2145f) + 18f, 2145f)
    }

    private class Atmosphere(
        val skyTop: FloatArray,
        val skyMid: FloatArray,
        val skyHorizon: FloatArray,
        val sunDir: FloatArray,
        val sunColor: FloatArray,
        val skyAmbient: FloatArray,
        val groundAmbient: FloatArray,
        val fogColor: FloatArray,
        val fogDensity: Float,
        val nightFactor: Float
    )

    private fun computeAtmosphere(hour: Float): Atmosphere {
        // Golden Sunset (17.5..19.5), Twilight/Night (20..5), Daylight (7..17)
        val h = ((hour % 24f) + 24f) % 24f
        val nightFactor = when {
            h >= 20.5f || h < 5.0f -> 1.0f
            h in 18.5f..20.5f -> (h - 18.5f) / 2.0f
            h in 5.0f..7.0f -> 1.0f - (h - 5.0f) / 2.0f
            else -> 0.0f
        }
        val sunsetFactor = when {
            h in 16.5f..18.5f -> (h - 16.5f) / 2.0f
            h in 18.5f..20.5f -> 1.0f - (h - 18.5f) / 2.0f
            h in 5.5f..7.5f -> 1.0f - abs(h - 6.5f)
            else -> 0.0f
        }

        // Day -> Sunset -> Night blends
        fun blend3(day: FloatArray, sun: FloatArray, night: FloatArray): FloatArray {
            val tmp = FloatArray(3)
            for (i in 0..2) {
                val base = day[i] * (1f - sunsetFactor) + sun[i] * sunsetFactor
                tmp[i] = base * (1f - nightFactor) + night[i] * nightFactor
            }
            return tmp
        }

        val skyTop = blend3(
            floatArrayOf(0.24f, 0.45f, 0.72f),
            floatArrayOf(0.26f, 0.16f, 0.30f),
            floatArrayOf(0.05f, 0.06f, 0.16f)
        )
        val skyMid = blend3(
            floatArrayOf(0.54f, 0.72f, 0.88f),
            floatArrayOf(0.78f, 0.36f, 0.22f),
            floatArrayOf(0.14f, 0.11f, 0.28f)
        )
        val skyHorizon = blend3(
            floatArrayOf(0.88f, 0.76f, 0.62f),
            floatArrayOf(0.98f, 0.56f, 0.24f),
            floatArrayOf(0.24f, 0.15f, 0.32f)
        )

        val sunElev = sin(((h - 6f) / 12f) * Math.PI.toFloat()).coerceAtLeast(0.08f)
        val sunDir = floatArrayOf(0.35f, sunElev, 0.85f)
        val sunColor = blend3(
            floatArrayOf(1.05f, 0.96f, 0.84f),
            floatArrayOf(1.18f, 0.58f, 0.24f),
            floatArrayOf(0.24f, 0.26f, 0.44f)
        )
        val skyAmbient = blend3(
            floatArrayOf(0.36f, 0.44f, 0.55f),
            floatArrayOf(0.45f, 0.26f, 0.24f),
            floatArrayOf(0.12f, 0.11f, 0.22f)
        )
        val groundAmbient = blend3(
            floatArrayOf(0.32f, 0.22f, 0.16f),
            floatArrayOf(0.34f, 0.18f, 0.12f),
            floatArrayOf(0.07f, 0.05f, 0.09f)
        )

        return Atmosphere(
            skyTop = skyTop,
            skyMid = skyMid,
            skyHorizon = skyHorizon,
            sunDir = sunDir,
            sunColor = sunColor,
            skyAmbient = skyAmbient,
            groundAmbient = groundAmbient,
            fogColor = skyHorizon,
            fogDensity = 0.0022f + nightFactor * 0.0012f,
            nightFactor = nightFactor
        )
    }

    fun dispose() {
        if (::worldShader.isInitialized) worldShader.dispose()
        if (::skyShader.isInitialized) skyShader.dispose()
        if (::skyDome.isInitialized) skyDome.dispose()
        if (::terrainChunks.isInitialized) terrainChunks.forEach { it.second.dispose() }
        if (::propChunks.isInitialized) propChunks.forEach { it.mesh.dispose() }
        if (::vehicleRenderer.isInitialized) vehicleRenderer.dispose()
        if (::characterRenderer.isInitialized) characterRenderer.dispose()
    }
}
