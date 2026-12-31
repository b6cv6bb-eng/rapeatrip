package com.example.engine3d

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Continuous mathematical geography of the entire 5-region open world:
 * Hollow Creek Desert (-280..140) -> Route 66 (140..680) -> Dry Valley (680..1140) ->
 * Black Mountain Pass (1140..1660) -> Redstone City (1660..2260).
 */
object WorldTerrain {

    const val WORLD_MIN_Z = -270f
    const val WORLD_MAX_Z = 2250f
    const val WORLD_HALF_X = 210f

    fun roadCenterX(z: Float): Float = when {
        z < 120f -> {
            // Dirt access road curving from maintenance hangar (-18, -195) onto Route 66 (0, 120)
            val t = ((z + 210f) / 330f).coerceIn(0f, 1f)
            val smooth = t * t * (3f - 2f * t)
            -18f * (1f - smooth)
        }
        z < 680f -> {
            // Route 66 sweeping desert curves
            val t = z - 120f
            sin(t * 0.0085f) * 26f
        }
        z < 1140f -> {
            // Transition into Dry Valley main street
            val t = ((z - 680f) / 460f).coerceIn(0f, 1f)
            val fromR66 = sin((680f - 120f) * 0.0085f) * 26f
            fromR66 * (1f - t) + sin(t * 3.14159f) * 10f
        }
        z < 1660f -> {
            // Black Mountain switchbacks
            val t = z - 1140f
            sin(t * 0.0155f) * 44f
        }
        else -> {
            // Straight into Redstone Grand Boulevard
            val t = ((z - 1660f) / 140f).coerceIn(0f, 1f)
            val fromMtn = sin((1660f - 1140f) * 0.0155f) * 44f
            fromMtn * (1f - t)
        }
    }

    fun roadSlopeTangent(z: Float): Float {
        val dz = 1.5f
        return (roadCenterX(z + dz) - roadCenterX(z - dz)) / (2f * dz)
    }

    fun roadElevation(z: Float): Float {
        val base = when {
            z < 680f -> 0.4f + sin(z * 0.004f) * 0.45f
            z < 1140f -> {
                val t = (z - 680f) / 460f
                0.8f + t * 5.2f
            }
            z < 1660f -> {
                // Steep climb up to Black Mountain Pass (peak ~36m) then descent to Redstone (7m)
                val t = (z - 1140f) / 520f
                val peak = sin(t * Math.PI.toFloat())
                6.0f + peak * 30.5f + t * 1.5f
            }
            else -> {
                val t = ((z - 1660f) / 180f).coerceIn(0f, 1f)
                7.5f * (1f - t * 0.35f)
            }
        }
        return base
    }

    fun isBridgeSpan(z: Float): Boolean = z in 1308f..1362f

    fun isTunnelSpan(z: Float): Boolean = z in 1465f..1535f

    fun terrainHeight(x: Float, z: Float): Float {
        val roadX = roadCenterX(z)
        val roadY = roadElevation(z)
        val distToRoad = abs(x - roadX)

        // Natural regional height outside the road
        var naturalY = when {
            // Hollow Creek Desert: flat basin with distant red rock mesas
            z < 140f -> {
                val rolling = sin(x * 0.03f) * cos(z * 0.025f) * 0.85f
                val mesaMask = smoothstep(46f, 110f, distToRoad)
                val mesa = max(0f, sin(x * 0.038f + 1.2f) * cos(z * 0.031f)) * 18f * mesaMask
                0.35f + rolling + mesa
            }
            // Route 66: wide Mojave desert floor + mesa ridges far off road
            z < 680f -> {
                val rolling = sin(x * 0.025f + z * 0.015f) * 1.1f
                val ridge = smoothstep(52f, 125f, distToRoad) * (6f + 14f * abs(sin(x * 0.022f - z * 0.014f)))
                roadY + rolling * 0.5f + ridge
            }
            // Dry Valley: gentle valley floor rising to canyon foothills
            z < 1140f -> {
                val valley = smoothstep(44f, 115f, distToRoad) * 15f
                roadY + valley + sin(x * 0.04f) * cos(z * 0.04f) * 0.7f
            }
            // Black Mountain: dramatic rocky ridges, gorge under bridge, mountain peak above tunnel!
            z < 1660f -> {
                var y = roadY + smoothstep(12f, 65f, distToRoad) * (12f + 18f * abs(sin(x * 0.035f + z * 0.02f)))
                // Deep canyon gorge beneath the bridge!
                if (z in 1300f..1370f) {
                    val gorgeDepth = sin(((z - 1300f) / 70f) * Math.PI.toFloat()) * 18f
                    y -= gorgeDepth
                    if (distToRoad < 6.2f && isBridgeSpan(z)) {
                        return roadY // Bridge deck height!
                    }
                }
                // Mountain ridge rising over the tunnel roof
                if (z in 1465f..1535f && distToRoad < 7.2f) {
                    return roadY // Tunnel floor!
                }
                y
            }
            // Redstone City: flat urban basin framed by outer desert hills
            else -> {
                val outerHills = smoothstep(95f, 175f, abs(x)) * 18f
                roadY + outerHills
            }
        }

        // Flatten airstrip in Hollow Creek (x in -4..38, z in -250..-110)
        if (z in -255f..-105f && x in -8f..42f) {
            val stripDist = max(
                max(-8f - x, x - 42f).coerceAtLeast(0f),
                max(-255f - z, z + 105f).coerceAtLeast(0f)
            )
            val blend = 1f - smoothstep(0f, 14f, stripDist)
            naturalY = lerp(naturalY, 0.42f, blend)
        }

        // Flatten Roadside Settlement Pads (Route 66 Diner/Gas, Dry Valley Town, Redstone Plaza)
        if (z in 240f..360f && abs(x - roadX) < 38f) {
            val padBlend = 1f - smoothstep(26f, 38f, abs(x - roadX))
            naturalY = lerp(naturalY, roadY, padBlend)
        }
        if (z in 760f..1040f && abs(x - roadX) < 48f) {
            val padBlend = 1f - smoothstep(36f, 48f, abs(x - roadX))
            naturalY = lerp(naturalY, roadY, padBlend)
        }
        if (z >= 1700f && abs(x) < 92f) {
            val cityBlend = 1f - smoothstep(76f, 92f, abs(x))
            naturalY = lerp(naturalY, roadY, cityBlend)
        }

        // Smoothly grade road bed + shoulders
        val roadBlend = 1f - smoothstep(5.4f, 12.5f, distToRoad)
        return lerp(naturalY, roadY, roadBlend)
    }

    fun isOnRoad(x: Float, z: Float): Boolean {
        val dist = abs(x - roadCenterX(z))
        if (dist < 5.2f) return true
        // Hollow Creek airstrip runway
        if (z in -245f..-115f && x in 2f..30f) return true
        // Redstone cross-streets
        if (z > 1760f && abs(x) < 75f && ((z % 70f) < 11f || abs(x) < 8f || abs(abs(x) - 42f) < 5f)) return true
        return false
    }

    fun terrainNormal(x: Float, z: Float): Triple<Float, Float, Float> {
        val e = 0.8f
        val hL = terrainHeight(x - e, z)
        val hR = terrainHeight(x + e, z)
        val hD = terrainHeight(x, z - e)
        val hU = terrainHeight(x, z + e)
        var nx = hL - hR
        var ny = 2f * e
        var nz = hD - hU
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
        nx /= len; ny /= len; nz /= len
        return Triple(nx, ny, nz)
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    /**
     * Generates chunked static terrain + road ribbon meshes for fast rendering across the 2.5km open world.
     */
    fun buildWorldTerrainChunks(chunkLengthZ: Float = 280f): List<Pair<Float, Mesh>> {
        val chunks = mutableListOf<Pair<Float, Mesh>>()
        var zStart = WORLD_MIN_Z
        while (zStart < WORLD_MAX_Z) {
            val zEnd = min(zStart + chunkLengthZ, WORLD_MAX_Z)
            val mesh = buildTerrainChunkMesh(zStart, zEnd)
            chunks.add(Pair((zStart + zEnd) * 0.5f, mesh))
            zStart = zEnd
        }
        return chunks
    }

    private fun buildTerrainChunkMesh(zStart: Float, zEnd: Float): Mesh {
        val mb = MeshBuilder(4200)
        val stepZ = 7.0f
        val xSamples = floatArrayOf(
            -210f, -155f, -110f, -72f, -45f, -26f, -14f, -7.5f,
            -4.6f, 0f, 4.6f,
            7.5f, 14f, 26f, 45f, 72f, 110f, 155f, 210f
        )

        val zSteps = ((zEnd - zStart) / stepZ).toInt().coerceAtLeast(2)
        val cols = xSamples.size
        val gridIndices = Array(zSteps + 1) { IntArray(cols) }

        for (iz in 0..zSteps) {
            val z = zStart + (zEnd - zStart) * (iz.toFloat() / zSteps)
            val rx = roadCenterX(z)
            for (ix in 0 until cols) {
                val offset = xSamples[ix]
                // Snap inner vertices near road center so road ribbon stays razor sharp!
                val x = if (abs(offset) <= 14f) rx + offset else (rx + offset).coerceIn(-WORLD_HALF_X, WORLD_HALF_X)
                val y = terrainHeight(x, z)
                val (nx, ny, nz) = terrainNormal(x, z)
                val color = sampleTerrainColor(x, y, z, abs(offset))
                val r = ((color shr 16) and 0xFF) / 255f
                val g = ((color shr 8) and 0xFF) / 255f
                val b = (color and 0xFF) / 255f
                gridIndices[iz][ix] = mb.addVertex(x, y, z, nx, ny, nz, r, g, b, 1.0f)
            }
        }

        for (iz in 0 until zSteps) {
            for (ix in 0 until cols - 1) {
                val v00 = gridIndices[iz][ix]
                val v10 = gridIndices[iz][ix + 1]
                val v01 = gridIndices[iz + 1][ix]
                val v11 = gridIndices[iz + 1][ix + 1]
                mb.addQuad(v00, v10, v11, v01)
            }
        }

        // Add raised paved/dirt road ribbon & yellow centerline markings slightly (+0.04m) above terrain
        for (iz in 0 until zSteps) {
            val z0 = zStart + (zEnd - zStart) * (iz.toFloat() / zSteps)
            val z1 = zStart + (zEnd - zStart) * ((iz + 1).toFloat() / zSteps)
            val rx0 = roadCenterX(z0); val ry0 = roadElevation(z0) + 0.045f
            val rx1 = roadCenterX(z1); val ry1 = roadElevation(z1) + 0.045f
            val isDirt = z0 < 120f
            val roadColor = if (isDirt) 0xFF8C6239 else 0xFF2E2C30
            val rr = ((roadColor shr 16) and 0xFF) / 255f
            val rg = ((roadColor shr 8) and 0xFF) / 255f
            val rb = (roadColor and 0xFF) / 255f

            val halfW = if (z0 >= 1660f) 6.5f else 4.6f
            val a = mb.addVertex(rx0 - halfW, ry0, z0, 0f, 1f, 0f, rr, rg, rb, 0.96f)
            val b = mb.addVertex(rx0 + halfW, ry0, z0, 0f, 1f, 0f, rr, rg, rb, 0.96f)
            val c = mb.addVertex(rx1 + halfW, ry1, z1, 0f, 1f, 0f, rr, rg, rb, 0.96f)
            val d = mb.addVertex(rx1 - halfW, ry1, z1, 0f, 1f, 0f, rr, rg, rb, 0.96f)
            mb.addQuad(a, b, c, d)

            // Yellow highway centerline on paved highways
            if (!isDirt && iz % 2 == 0) {
                val la = mb.addVertex(rx0 - 0.14f, ry0 + 0.02f, z0, 0f, 1f, 0f, 0.92f, 0.72f, 0.18f, 0.96f)
                val lb = mb.addVertex(rx0 + 0.14f, ry0 + 0.02f, z0, 0f, 1f, 0f, 0.92f, 0.72f, 0.18f, 0.96f)
                val lc = mb.addVertex(rx1 + 0.14f, ry1 + 0.02f, z1, 0f, 1f, 0f, 0.92f, 0.72f, 0.18f, 0.96f)
                val ld = mb.addVertex(rx1 - 0.14f, ry1 + 0.02f, z1, 0f, 1f, 0f, 0.92f, 0.72f, 0.18f, 0.96f)
                mb.addQuad(la, lb, lc, ld)
            }
        }

        return mb.build()
    }

    private fun sampleTerrainColor(x: Float, y: Float, z: Float, distOffset: Float): Long {
        // Airstrip tarmac
        if (z in -245f..-115f && x in 2f..30f) return 0xFF3A373A
        // Redstone city concrete sidewalks
        if (z >= 1700f && abs(x) < 78f) return 0xFF56514E
        // Region natural ground colors
        return when {
            z < 140f -> if (y > 4.5f) 0xFF9C5133 else 0xFFC78652 // Hollow Creek burnt sand & red mesa
            z < 680f -> if (y > 6.5f) 0xFF8B4C35 else 0xFFBC7B4B // Route 66 Mojave ochre
            z < 1140f -> if (y > 10f) 0xFF754D3B else 0xFF9C7654 // Dry Valley dusty clay
            z < 1660f -> if (y > 20f) 0xFF4D4A48 else 0xFF5C5846 // Black Mountain granite & pine scrub
            else -> 0xFF8E7259 // Redstone basin
        }
    }
}
