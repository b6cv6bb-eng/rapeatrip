package com.example.engine3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.data.CarPartType
import com.example.data.CharacterAnimation
import com.example.data.CharacterId
import com.example.data.CharacterState
import com.example.data.FacialExpression
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class CharacterRenderer {
    private class RigMeshes(
        val pelvis: Mesh,
        val torso: Mesh,
        val headCalm: Mesh,
        val headTalk: Mesh,
        val upperArm: Mesh,
        val forearm: Mesh,
        val thigh: Mesh,
        val shinBoot: Mesh,
        val carryPartBox: Mesh,
        val carryWheel: Mesh
    ) {
        fun dispose() {
            pelvis.dispose(); torso.dispose(); headCalm.dispose(); headTalk.dispose()
            upperArm.dispose(); forearm.dispose(); thigh.dispose(); shinBoot.dispose()
            carryPartBox.dispose(); carryWheel.dispose()
        }
    }

    private val danteRig = buildCharacterRig(CharacterId.DANTE)
    private val rogerioRig = buildCharacterRig(CharacterId.ROGERIO)

    private val tmpModel = FloatArray(16)
    private val tmpMvp = FloatArray(16)
    private val tmpNorm = FloatArray(9)
    private val stack = Array(6) { FloatArray(16) }

    private fun buildCharacterRig(id: CharacterId): RigMeshes {
        val isDante = id == CharacterId.DANTE
        val skin = if (isDante) 0xFFD9A682 else 0xFFD29B76
        val hair = if (isDante) 0xFF211C19 else 0xFF3A2D24
        val jacket = if (isDante) 0xFF4F4639 else 0xFF5D3424 // Dante pilot bomber vs Rogerio leather mechanic jacket
        val shirt = if (isDante) 0xFFD8D0C2 else 0xFF3D5A6E  // Dante tee vs Rogerio work shirt
        val jeans = if (isDante) 0xFF2F4562 else 0xFF28374A
        val boots = if (isDante) 0xFF3A281E else 0xFF261E19

        val pelvis = MeshBuilder(120).apply {
            addBox(0f, 0f, 0f, 0.36f, 0.18f, 0.24f, jeans, 0.94f)
            addBox(0f, 0.08f, 0f, 0.37f, 0.05f, 0.25f, 0xFF241B16, 0.9f) // belt
        }.build()

        val torso = MeshBuilder(240).apply {
            // Chest & jacket
            addBox(0f, 0.24f, 0f, 0.42f, 0.46f, 0.26f, jacket, 0.92f)
            // Inner shirt V-front
            addBox(0f, 0.26f, 0.125f, 0.14f, 0.36f, 0.03f, shirt, 0.94f)
            // Collar / shoulders
            addBox(0f, 0.46f, 0f, 0.44f, 0.08f, 0.26f, jacket, 0.92f)
            if (isDante) {
                // Pilot flight patch
                addBox(-0.12f, 0.34f, 0.135f, 0.08f, 0.05f, 0.015f, 0xFFE3A23C, 0.85f)
            } else {
                // Mechanic pocket & badge
                addBox(0.12f, 0.31f, 0.135f, 0.08f, 0.07f, 0.015f, 0xFFB89668, 0.9f)
            }
        }.build()

        fun buildHead(mouthOpen: Boolean): Mesh = MeshBuilder(260).apply {
            // Neck & Cranium
            addCylinderY(0f, 0.04f, 0f, 0.065f, 0.07f, 0.1f, 8, skin, 0.94f)
            addBox(0f, 0.17f, 0f, 0.22f, 0.24f, 0.23f, skin, 0.94f)
            // Hair cap (Dante neat short, Rogerio slightly messy/wider)
            addBox(0f, 0.28f, -0.01f, if (isDante) 0.23f else 0.245f, 0.08f, 0.24f, hair, 0.95f)
            addBox(0f, 0.20f, -0.105f, 0.22f, 0.16f, 0.05f, hair, 0.95f)
            if (!isDante) {
                // Rogerio light beard & mustache
                addBox(0f, 0.09f, 0.095f, 0.21f, 0.09f, 0.07f, 0xFF3A2D24, 0.95f)
            }
            // Eyes + Brows + Nose
            addBox(-0.05f, 0.19f, 0.118f, 0.038f, 0.025f, 0.015f, 0xFFF2F2F2, 0.9f)
            addBox(0.05f, 0.19f, 0.118f, 0.038f, 0.025f, 0.015f, 0xFFF2F2F2, 0.9f)
            addBox(-0.05f, 0.19f, 0.123f, 0.018f, 0.02f, 0.015f, 0xFF1D1815, 0.85f)
            addBox(0.05f, 0.19f, 0.123f, 0.018f, 0.02f, 0.015f, 0xFF1D1815, 0.85f)
            addBox(-0.05f, 0.225f, 0.12f, 0.05f, 0.016f, 0.015f, hair, 0.95f)
            addBox(0.05f, 0.225f, 0.12f, 0.05f, 0.016f, 0.015f, hair, 0.95f)
            addBox(0f, 0.155f, 0.125f, 0.03f, 0.05f, 0.03f, skin, 0.94f)
            // Mouth
            addBox(0f, 0.105f, 0.119f, 0.065f, if (mouthOpen) 0.032f else 0.014f, 0.016f, 0xFF4F2824, 0.9f)
        }.build()

        val upperArm = MeshBuilder(90).apply {
            addBox(0f, -0.14f, 0f, 0.11f, 0.28f, 0.11f, jacket, 0.92f)
        }.build()

        val forearm = MeshBuilder(120).apply {
            addBox(0f, -0.12f, 0f, 0.095f, 0.22f, 0.095f, if (isDante) jacket else shirt, 0.93f)
            addBox(0f, -0.26f, 0f, 0.085f, 0.09f, 0.085f, skin, 0.94f) // Hand
        }.build()

        val thigh = MeshBuilder(90).apply {
            addBox(0f, -0.19f, 0f, 0.145f, 0.38f, 0.145f, jeans, 0.94f)
        }.build()

        val shinBoot = MeshBuilder(140).apply {
            addBox(0f, -0.17f, 0f, 0.125f, 0.34f, 0.125f, jeans, 0.94f)
            // Boot ankle & sole
            addBox(0f, -0.37f, 0.03f, 0.135f, 0.11f, 0.22f, boots, 0.9f)
        }.build()

        val carryPartBox = MeshBuilder(80).apply {
            addBox(0f, 0f, 0f, 0.34f, 0.26f, 0.26f, 0xFFB54C2E, 0.85f)
            addBox(0f, 0.14f, 0f, 0.22f, 0.06f, 0.18f, 0xFF282B30, 0.78f)
        }.build()

        val carryWheel = MeshBuilder(140).apply {
            addCylinderX(0f, 0f, 0f, 0.31f, 0.20f, 12, 0xFF1D1E21, 0.95f)
            addCylinderX(0f, 0f, 0f, 0.17f, 0.22f, 10, 0xFFC2C6CC, 0.68f)
        }.build()

        return RigMeshes(
            pelvis, torso,
            buildHead(false), buildHead(true),
            upperArm, forearm, thigh, shinBoot,
            carryPartBox, carryWheel
        )
    }

    fun drawCharacter(
        character: CharacterState,
        viewProjMatrix: FloatArray,
        uModelLoc: Int,
        uMvpLoc: Int,
        uNormLoc: Int
    ) {
        val rig = if (character.id == CharacterId.DANTE) danteRig else rogerioRig
        val p = character.animPhase

        // Compute joint angles (degrees) from procedural animation state
        var hipYOffset = 0.80f
        var bodyPitch = 0f
        var torsoLean = 0f
        var headYaw = 0f
        var headPitch = 0f
        var legLAngle = 0f
        var legRAngle = 0f
        var kneeLAngle = 0f
        var kneeRAngle = 0f
        var armLAngle = 0f
        var armRAngle = 0f
        var elbowLAngle = -12f
        var elbowRAngle = -12f

        when (character.animation) {
            CharacterAnimation.IDLE -> {
                hipYOffset = 0.80f + sin(p * 2.1f) * 0.012f
                armLAngle = sin(p * 2.1f) * 3f
                armRAngle = -sin(p * 2.1f) * 3f
                headYaw = sin(p * 0.8f) * 8f
            }
            CharacterAnimation.WALK -> {
                val stride = sin(p * 7.5f)
                hipYOffset = 0.80f + abs(cos(p * 7.5f)) * 0.035f
                torsoLean = 6f
                legLAngle = stride * 32f
                legRAngle = -stride * 32f
                kneeLAngle = (if (stride < 0) -stride * 36f else 6f)
                kneeRAngle = (if (stride > 0) stride * 36f else 6f)
                armLAngle = -stride * 26f
                armRAngle = stride * 26f
                elbowLAngle = -20f
                elbowRAngle = -20f
            }
            CharacterAnimation.RUN -> {
                val stride = sin(p * 12.0f)
                hipYOffset = 0.77f + abs(cos(p * 12.0f)) * 0.06f
                torsoLean = 18f
                legLAngle = stride * 52f
                legRAngle = -stride * 52f
                kneeLAngle = (if (stride < 0) -stride * 68f else 18f)
                kneeRAngle = (if (stride > 0) stride * 68f else 18f)
                armLAngle = -stride * 48f
                armRAngle = stride * 48f
                elbowLAngle = -65f
                elbowRAngle = -65f
            }
            CharacterAnimation.SIT, CharacterAnimation.DRIVE -> {
                hipYOffset = 0.44f
                legLAngle = -82f
                legRAngle = -82f
                kneeLAngle = 78f
                kneeRAngle = 78f
                if (character.animation == CharacterAnimation.DRIVE) {
                    torsoLean = 6f
                    armLAngle = -52f + sin(p * 3f) * 4f
                    armRAngle = -52f - sin(p * 3f) * 4f
                    elbowLAngle = -38f
                    elbowRAngle = -38f
                } else {
                    armLAngle = -22f
                    armRAngle = -22f
                    elbowLAngle = -55f
                    elbowRAngle = -55f
                }
            }
            CharacterAnimation.ENTER_EXIT -> {
                hipYOffset = 0.62f + sin(p * 4f) * 0.12f
                torsoLean = 14f
                legLAngle = -45f
                legRAngle = -15f
                kneeLAngle = 52f
                armLAngle = -38f
            }
            CharacterAnimation.REPAIR -> {
                hipYOffset = 0.62f
                torsoLean = 38f
                legLAngle = -38f
                legRAngle = -15f
                kneeLAngle = 58f
                kneeRAngle = 25f
                armLAngle = -68f + sin(p * 9f) * 16f
                armRAngle = -76f - sin(p * 9f) * 18f
                elbowLAngle = -42f
                elbowRAngle = -48f
                headPitch = 18f
            }
            CharacterAnimation.PICKUP -> {
                hipYOffset = 0.48f
                torsoLean = 48f
                legLAngle = -52f
                legRAngle = -52f
                kneeLAngle = 85f
                kneeRAngle = 85f
                armLAngle = -78f
                armRAngle = -78f
                elbowLAngle = -15f
                elbowRAngle = -15f
            }
            CharacterAnimation.CARRY -> {
                val stride = if (character.speed > 0.15f) sin(p * 7.0f) else 0f
                hipYOffset = 0.79f + abs(stride) * 0.025f
                torsoLean = 4f
                legLAngle = stride * 26f
                legRAngle = -stride * 26f
                kneeLAngle = if (stride < 0) -stride * 28f else 4f
                kneeRAngle = if (stride > 0) stride * 28f else 4f
                armLAngle = -58f
                armRAngle = -58f
                elbowLAngle = -62f
                elbowRAngle = -62f
            }
            CharacterAnimation.TALK -> {
                hipYOffset = 0.80f
                headYaw = sin(p * 3.2f) * 12f
                headPitch = sin(p * 5.0f) * 5f
                armLAngle = -22f + sin(p * 4.5f) * 18f
                armRAngle = -28f + cos(p * 4.5f) * 22f
                elbowLAngle = -55f
                elbowRAngle = -62f
            }
            CharacterAnimation.POINT -> {
                hipYOffset = 0.80f
                torsoLean = 8f
                armRAngle = -88f
                elbowRAngle = -4f
                headYaw = -8f
            }
            CharacterAnimation.SLEEP -> {
                hipYOffset = 0.16f
                bodyPitch = -86f
                legLAngle = 6f
                legRAngle = -4f
                armLAngle = -20f
                armRAngle = -35f
                elbowLAngle = -75f
                elbowRAngle = -75f
            }
            CharacterAnimation.EAT, CharacterAnimation.DRINK -> {
                hipYOffset = 0.80f
                headPitch = if (character.animation == CharacterAnimation.DRINK) -18f else 6f
                armRAngle = -64f + sin(p * 5.5f) * 14f
                elbowRAngle = -88f
                armLAngle = -18f
            }
            CharacterAnimation.REACT -> {
                hipYOffset = 0.78f
                torsoLean = -12f
                armLAngle = -72f
                armRAngle = -72f
                elbowLAngle = -45f
                elbowRAngle = -45f
                headPitch = -10f
            }
        }

        if (character.expression == FacialExpression.STRESSED) {
            headPitch += 6f
        } else if (character.expression == FacialExpression.SURPRISED) {
            headPitch -= 8f
        }

        // Root matrix at character world position
        val root = stack[0]
        Matrix.setIdentityM(root, 0)
        Matrix.translateM(root, 0, character.x, character.y + hipYOffset, character.z)
        Matrix.rotateM(root, 0, Math.toDegrees(character.heading.toDouble()).toFloat(), 0f, 1f, 0f)
        if (bodyPitch != 0f) {
            Matrix.rotateM(root, 0, bodyPitch, 1f, 0f, 0f)
        }

        drawPart(rig.pelvis, root, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Torso
        val torsoMat = stack[1]
        System.arraycopy(root, 0, torsoMat, 0, 16)
        Matrix.translateM(torsoMat, 0, 0f, 0.08f, 0f)
        Matrix.rotateM(torsoMat, 0, torsoLean, 1f, 0f, 0f)
        drawPart(rig.torso, torsoMat, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Head
        val headMat = stack[2]
        System.arraycopy(torsoMat, 0, headMat, 0, 16)
        Matrix.translateM(headMat, 0, 0f, 0.50f, 0f)
        Matrix.rotateM(headMat, 0, headYaw, 0f, 1f, 0f)
        Matrix.rotateM(headMat, 0, headPitch, 1f, 0f, 0f)
        val mouthOpen = character.animation == CharacterAnimation.TALK && sin(p * 11f) > 0f
        drawPart(if (mouthOpen) rig.headTalk else rig.headCalm, headMat, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        // Left Arm
        drawLimb(
            rig.upperArm, rig.forearm, torsoMat,
            -0.27f, 0.43f, 0f,
            armLAngle, elbowLAngle, -0.26f,
            viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc
        )
        // Right Arm
        drawLimb(
            rig.upperArm, rig.forearm, torsoMat,
            0.27f, 0.43f, 0f,
            armRAngle, elbowRAngle, -0.26f,
            viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc
        )

        // Left Leg
        drawLimb(
            rig.thigh, rig.shinBoot, root,
            -0.105f, -0.05f, 0f,
            legLAngle, kneeLAngle, -0.37f,
            viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc
        )
        // Right Leg
        drawLimb(
            rig.thigh, rig.shinBoot, root,
            0.105f, -0.05f, 0f,
            legRAngle, kneeRAngle, -0.37f,
            viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc
        )

        // Carried 3D Car Part in front of torso
        val carried = character.carryingPart
        if (carried != null && character.animation == CharacterAnimation.CARRY) {
            val carryMat = stack[3]
            System.arraycopy(torsoMat, 0, carryMat, 0, 16)
            Matrix.translateM(carryMat, 0, 0f, 0.24f, 0.34f)
            val mesh = if (carried == CarPartType.FRONT_TIRE || carried == CarPartType.REAR_TIRE) {
                rig.carryWheel
            } else {
                rig.carryPartBox
            }
            drawPart(mesh, carryMat, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
        }
    }

    private fun drawLimb(
        upperMesh: Mesh,
        lowerMesh: Mesh,
        parentMat: FloatArray,
        ox: Float, oy: Float, oz: Float,
        upperRotX: Float,
        lowerRotX: Float,
        lowerOffsetY: Float,
        viewProjMatrix: FloatArray,
        uModelLoc: Int,
        uMvpLoc: Int,
        uNormLoc: Int
    ) {
        val upperMat = stack[4]
        System.arraycopy(parentMat, 0, upperMat, 0, 16)
        Matrix.translateM(upperMat, 0, ox, oy, oz)
        Matrix.rotateM(upperMat, 0, upperRotX, 1f, 0f, 0f)
        drawPart(upperMesh, upperMat, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)

        val lowerMat = stack[5]
        System.arraycopy(upperMat, 0, lowerMat, 0, 16)
        Matrix.translateM(lowerMat, 0, 0f, lowerOffsetY, 0f)
        Matrix.rotateM(lowerMat, 0, lowerRotX, 1f, 0f, 0f)
        drawPart(lowerMesh, lowerMat, viewProjMatrix, uModelLoc, uMvpLoc, uNormLoc)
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
        // Extract upper-left 3x3 normal matrix (rotations/translations only -> uniform scale 1)
        tmpNorm[0] = modelMatrix[0]; tmpNorm[1] = modelMatrix[1]; tmpNorm[2] = modelMatrix[2]
        tmpNorm[3] = modelMatrix[4]; tmpNorm[4] = modelMatrix[5]; tmpNorm[5] = modelMatrix[6]
        tmpNorm[6] = modelMatrix[8]; tmpNorm[7] = modelMatrix[9]; tmpNorm[8] = modelMatrix[10]

        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, tmpMvp, 0)
        GLES30.glUniformMatrix3fv(uNormLoc, 1, false, tmpNorm, 0)
        mesh.draw()
    }

    fun dispose() {
        danteRig.dispose()
        rogerioRig.dispose()
    }
}
