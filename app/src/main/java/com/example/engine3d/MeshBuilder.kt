package com.example.engine3d

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.IntBuffer
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Mesh(
    vertices: FloatArray, // interleaved: x, y, z, nx, ny, nz, r, g, b, matHint (10 floats)
    indices: IntArray
) {
    private val vao = IntArray(1)
    private val vbo = IntArray(1)
    private val ibo = IntArray(1)
    val indexCount = indices.size

    init {
        val vBuf: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        vBuf.position(0)

        val iBuf: IntBuffer = ByteBuffer.allocateDirect(indices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asIntBuffer()
            .put(indices)
        iBuf.position(0)

        GLES30.glGenVertexArrays(1, vao, 0)
        GLES30.glGenBuffers(1, vbo, 0)
        GLES30.glGenBuffers(1, ibo, 0)

        GLES30.glBindVertexArray(vao[0])

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo[0])
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, vertices.size * 4, vBuf, GLES30.GL_STATIC_DRAW)

        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ibo[0])
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 4, iBuf, GLES30.GL_STATIC_DRAW)

        val stride = 10 * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)

        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)

        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 4, GLES30.GL_FLOAT, false, stride, 6 * 4)

        GLES30.glBindVertexArray(0)
    }

    fun draw() {
        if (indexCount <= 0) return
        GLES30.glBindVertexArray(vao[0])
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, indexCount, GLES30.GL_UNSIGNED_INT, 0)
        GLES30.glBindVertexArray(0)
    }

    fun dispose() {
        GLES30.glDeleteVertexArrays(1, vao, 0)
        GLES30.glDeleteBuffers(1, vbo, 0)
        GLES30.glDeleteBuffers(1, ibo, 0)
    }
}

class MeshBuilder(initialVerts: Int = 1024) {
    private var verts = FloatArray(initialVerts * 10)
    private var vCount = 0
    private var idx = IntArray(initialVerts * 3)
    private var iCount = 0

    private fun ensureVertCap(extra: Int) {
        val needed = (vCount + extra) * 10
        if (needed > verts.size) {
            verts = verts.copyOf((needed * 3) / 2 + 640)
        }
    }

    private fun ensureIdxCap(extra: Int) {
        val needed = iCount + extra
        if (needed > idx.size) {
            idx = idx.copyOf((needed * 3) / 2 + 512)
        }
    }

    fun addVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float, matHint: Float = 1.0f
    ): Int {
        ensureVertCap(1)
        val off = vCount * 10
        verts[off] = x
        verts[off + 1] = y
        verts[off + 2] = z
        verts[off + 3] = nx
        verts[off + 4] = ny
        verts[off + 5] = nz
        verts[off + 6] = r
        verts[off + 7] = g
        verts[off + 8] = b
        verts[off + 9] = matHint
        return vCount++
    }

    fun addTriangle(a: Int, b: Int, c: Int) {
        ensureIdxCap(3)
        idx[iCount++] = a
        idx[iCount++] = b
        idx[iCount++] = c
    }

    fun addQuad(a: Int, b: Int, c: Int, d: Int) {
        addTriangle(a, b, c)
        addTriangle(a, c, d)
    }

    fun addBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        colorHex: Long,
        matHint: Float = 1.0f
    ) {
        val r = ((colorHex shr 16) and 0xFF) / 255f
        val g = ((colorHex shr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f
        val hx = sx * 0.5f
        val hy = sy * 0.5f
        val hz = sz * 0.5f

        // Front (+Z)
        val f0 = addVertex(cx - hx, cy - hy, cz + hz, 0f, 0f, 1f, r, g, b, matHint)
        val f1 = addVertex(cx + hx, cy - hy, cz + hz, 0f, 0f, 1f, r, g, b, matHint)
        val f2 = addVertex(cx + hx, cy + hy, cz + hz, 0f, 0f, 1f, r, g, b, matHint)
        val f3 = addVertex(cx - hx, cy + hy, cz + hz, 0f, 0f, 1f, r, g, b, matHint)
        addQuad(f0, f1, f2, f3)

        // Back (-Z)
        val b0 = addVertex(cx + hx, cy - hy, cz - hz, 0f, 0f, -1f, r, g, b, matHint)
        val b1 = addVertex(cx - hx, cy - hy, cz - hz, 0f, 0f, -1f, r, g, b, matHint)
        val b2 = addVertex(cx - hx, cy + hy, cz - hz, 0f, 0f, -1f, r, g, b, matHint)
        val b3 = addVertex(cx + hx, cy + hy, cz - hz, 0f, 0f, -1f, r, g, b, matHint)
        addQuad(b0, b1, b2, b3)

        // Left (-X)
        val l0 = addVertex(cx - hx, cy - hy, cz - hz, -1f, 0f, 0f, r, g, b, matHint)
        val l1 = addVertex(cx - hx, cy - hy, cz + hz, -1f, 0f, 0f, r, g, b, matHint)
        val l2 = addVertex(cx - hx, cy + hy, cz + hz, -1f, 0f, 0f, r, g, b, matHint)
        val l3 = addVertex(cx - hx, cy + hy, cz - hz, -1f, 0f, 0f, r, g, b, matHint)
        addQuad(l0, l1, l2, l3)

        // Right (+X)
        val r0 = addVertex(cx + hx, cy - hy, cz + hz, 1f, 0f, 0f, r, g, b, matHint)
        val r1 = addVertex(cx + hx, cy - hy, cz - hz, 1f, 0f, 0f, r, g, b, matHint)
        val r2 = addVertex(cx + hx, cy + hy, cz - hz, 1f, 0f, 0f, r, g, b, matHint)
        val r3 = addVertex(cx + hx, cy + hy, cz + hz, 1f, 0f, 0f, r, g, b, matHint)
        addQuad(r0, r1, r2, r3)

        // Top (+Y)
        val t0 = addVertex(cx - hx, cy + hy, cz + hz, 0f, 1f, 0f, r, g, b, matHint)
        val t1 = addVertex(cx + hx, cy + hy, cz + hz, 0f, 1f, 0f, r, g, b, matHint)
        val t2 = addVertex(cx + hx, cy + hy, cz - hz, 0f, 1f, 0f, r, g, b, matHint)
        val t3 = addVertex(cx - hx, cy + hy, cz - hz, 0f, 1f, 0f, r, g, b, matHint)
        addQuad(t0, t1, t2, t3)

        // Bottom (-Y)
        val d0 = addVertex(cx - hx, cy - hy, cz - hz, 0f, -1f, 0f, r, g, b, matHint)
        val d1 = addVertex(cx + hx, cy - hy, cz - hz, 0f, -1f, 0f, r, g, b, matHint)
        val d2 = addVertex(cx + hx, cy - hy, cz + hz, 0f, -1f, 0f, r, g, b, matHint)
        val d3 = addVertex(cx - hx, cy - hy, cz + hz, 0f, -1f, 0f, r, g, b, matHint)
        addQuad(d0, d1, d2, d3)
    }

    fun addCylinderY(
        cx: Float, cy: Float, cz: Float,
        radiusBottom: Float, radiusTop: Float, height: Float,
        segments: Int,
        colorHex: Long,
        matHint: Float = 1.0f
    ) {
        val r = ((colorHex shr 16) and 0xFF) / 255f
        val g = ((colorHex shr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f
        val hy = height * 0.5f

        val topCenter = addVertex(cx, cy + hy, cz, 0f, 1f, 0f, r, g, b, matHint)
        val botCenter = addVertex(cx, cy - hy, cz, 0f, -1f, 0f, r, g, b, matHint)

        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * (Math.PI * 2.0).toFloat()
            val a1 = (((i + 1) % segments).toFloat() / segments) * (Math.PI * 2.0).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)

            val sb0 = addVertex(cx + c0 * radiusBottom, cy - hy, cz + s0 * radiusBottom, c0, 0.1f, s0, r, g, b, matHint)
            val sb1 = addVertex(cx + c1 * radiusBottom, cy - hy, cz + s1 * radiusBottom, c1, 0.1f, s1, r, g, b, matHint)
            val st1 = addVertex(cx + c1 * radiusTop, cy + hy, cz + s1 * radiusTop, c1, 0.1f, s1, r, g, b, matHint)
            val st0 = addVertex(cx + c0 * radiusTop, cy + hy, cz + s0 * radiusTop, c0, 0.1f, s0, r, g, b, matHint)
            addQuad(sb0, sb1, st1, st0)

            val tb0 = addVertex(cx + c0 * radiusTop, cy + hy, cz + s0 * radiusTop, 0f, 1f, 0f, r, g, b, matHint)
            val tb1 = addVertex(cx + c1 * radiusTop, cy + hy, cz + s1 * radiusTop, 0f, 1f, 0f, r, g, b, matHint)
            addTriangle(topCenter, tb1, tb0)

            val bb0 = addVertex(cx + c0 * radiusBottom, cy - hy, cz + s0 * radiusBottom, 0f, -1f, 0f, r, g, b, matHint)
            val bb1 = addVertex(cx + c1 * radiusBottom, cy - hy, cz + s1 * radiusBottom, 0f, -1f, 0f, r, g, b, matHint)
            addTriangle(botCenter, bb0, bb1)
        }
    }

    fun addCylinderX(
        cx: Float, cy: Float, cz: Float,
        radius: Float, width: Float,
        segments: Int,
        colorHex: Long,
        matHint: Float = 1.0f
    ) {
        val r = ((colorHex shr 16) and 0xFF) / 255f
        val g = ((colorHex shr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f
        val hx = width * 0.5f

        val leftCenter = addVertex(cx - hx, cy, cz, -1f, 0f, 0f, r, g, b, matHint)
        val rightCenter = addVertex(cx + hx, cy, cz, 1f, 0f, 0f, r, g, b, matHint)

        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * (Math.PI * 2.0).toFloat()
            val a1 = (((i + 1) % segments).toFloat() / segments) * (Math.PI * 2.0).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)

            val l0 = addVertex(cx - hx, cy + c0 * radius, cz + s0 * radius, 0f, c0, s0, r, g, b, matHint)
            val l1 = addVertex(cx - hx, cy + c1 * radius, cz + s1 * radius, 0f, c1, s1, r, g, b, matHint)
            val r1 = addVertex(cx + hx, cy + c1 * radius, cz + s1 * radius, 0f, c1, s1, r, g, b, matHint)
            val r0 = addVertex(cx + hx, cy + c0 * radius, cz + s0 * radius, 0f, c0, s0, r, g, b, matHint)
            addQuad(l0, r0, r1, l1)

            val lc0 = addVertex(cx - hx, cy + c0 * radius, cz + s0 * radius, -1f, 0f, 0f, r, g, b, matHint)
            val lc1 = addVertex(cx - hx, cy + c1 * radius, cz + s1 * radius, -1f, 0f, 0f, r, g, b, matHint)
            addTriangle(leftCenter, lc0, lc1)

            val rc0 = addVertex(cx + hx, cy + c0 * radius, cz + s0 * radius, 1f, 0f, 0f, r, g, b, matHint)
            val rc1 = addVertex(cx + hx, cy + c1 * radius, cz + s1 * radius, 1f, 0f, 0f, r, g, b, matHint)
            addTriangle(rightCenter, rc1, rc0)
        }
    }

    fun addSphere(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        rings: Int, sectors: Int,
        colorHex: Long,
        matHint: Float = 1.0f
    ) {
        val r = ((colorHex shr 16) and 0xFF) / 255f
        val g = ((colorHex shr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f

        val baseIndex = vCount
        for (ring in 0..rings) {
            val v = ring.toFloat() / rings
            val phi = v * Math.PI.toFloat()
            val sp = sin(phi)
            val cp = cos(phi)
            for (sec in 0..sectors) {
                val u = sec.toFloat() / sectors
                val theta = u * (Math.PI * 2.0).toFloat()
                val nx = sp * cos(theta)
                val ny = cp
                val nz = sp * sin(theta)
                addVertex(cx + nx * rx, cy + ny * ry, cz + nz * rz, nx, ny, nz, r, g, b, matHint)
            }
        }
        val stride = sectors + 1
        for (ring in 0 until rings) {
            for (sec in 0 until sectors) {
                val i0 = baseIndex + ring * stride + sec
                val i1 = i0 + 1
                val i2 = i0 + stride
                val i3 = i2 + 1
                addTriangle(i0, i2, i1)
                addTriangle(i1, i2, i3)
            }
        }
    }

    fun addSkyDome(radius: Float = 1.0f, rings: Int = 14, sectors: Int = 24) {
        val baseIndex = vCount
        for (ring in 0..rings) {
            val phi = (ring.toFloat() / rings) * (Math.PI * 0.65).toFloat()
            val sp = sin(phi)
            val cp = cos(phi)
            for (sec in 0..sectors) {
                val theta = (sec.toFloat() / sectors) * (Math.PI * 2.0).toFloat()
                val x = sp * cos(theta) * radius
                val y = cp * radius
                val z = sp * sin(theta) * radius
                addVertex(x, y, z, 0f, 1f, 0f, 1f, 1f, 1f, 1f)
            }
        }
        val stride = sectors + 1
        for (ring in 0 until rings) {
            for (sec in 0 until sectors) {
                val i0 = baseIndex + ring * stride + sec
                val i1 = i0 + 1
                val i2 = i0 + stride
                val i3 = i2 + 1
                addTriangle(i0, i1, i2)
                addTriangle(i1, i3, i2)
            }
        }
    }

    fun build(): Mesh {
        return Mesh(verts.copyOf(vCount * 10), idx.copyOf(iCount))
    }

    companion object {
        fun computeNormal(
            ax: Float, ay: Float, az: Float,
            bx: Float, by: Float, bz: Float,
            cx: Float, cy: Float, cz: Float
        ): Triple<Float, Float, Float> {
            val ux = bx - ax; val uy = by - ay; val uz = bz - az
            val vx = cx - ax; val vy = cy - ay; val vz = cz - az
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
            nx /= len; ny /= len; nz /= len
            return Triple(nx, ny, nz)
        }
    }
}
