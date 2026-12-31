package com.example.ui.gl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MeshBuffer(data: FloatArray) {
    private val vertexCount = data.size / 6
    private var vboId: Int = 0
    private val fallbackBuffer: FloatBuffer = ByteBuffer
        .allocateDirect(data.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(data)
            position(0)
        }

    fun uploadToGpu() {
        val ids = IntArray(1)
        GLES20.glGenBuffers(1, ids, 0)
        vboId = ids[0]
        if (vboId != 0) {
            fallbackBuffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
            GLES20.glBufferData(
                GLES20.GL_ARRAY_BUFFER,
                fallbackBuffer.capacity() * 4,
                fallbackBuffer,
                GLES20.GL_STATIC_DRAW
            )
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        }
    }

    fun draw(aPositionLoc: Int, aNormalLoc: Int) {
        val stride = 6 * 4
        if (vboId != 0) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
            GLES20.glEnableVertexAttribArray(aPositionLoc)
            GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, stride, 0)
            GLES20.glEnableVertexAttribArray(aNormalLoc)
            GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, stride, 3 * 4)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        } else {
            fallbackBuffer.position(0)
            GLES20.glEnableVertexAttribArray(aPositionLoc)
            GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, stride, fallbackBuffer)
            fallbackBuffer.position(3)
            GLES20.glEnableVertexAttribArray(aNormalLoc)
            GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, stride, fallbackBuffer)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        }
    }
}

class MeshLibrary {
    val cube = MeshBuffer(buildCube())
    val sphere = MeshBuffer(buildSphere(stacks = 12, slices = 18))
    val cylinder = MeshBuffer(buildCylinder(segments = 16))
    val capsule = MeshBuffer(buildTaperedLimb(topR = 0.48f, botR = 0.48f, segments = 14))
    val limbTapered = MeshBuffer(buildTaperedLimb(topR = 0.52f, botR = 0.34f, segments = 14))
    val torsoMesh = MeshBuffer(buildTaperedLimb(topR = 0.54f, botR = 0.42f, segments = 16))
    val cone = MeshBuffer(buildCone(segments = 16))
    val octahedron = MeshBuffer(buildOctahedron())
    val ring = MeshBuffer(buildTorus(majorSegs = 20, minorSegs = 8, minorR = 0.12f))

    fun uploadAll() {
        cube.uploadToGpu()
        sphere.uploadToGpu()
        cylinder.uploadToGpu()
        capsule.uploadToGpu()
        limbTapered.uploadToGpu()
        torsoMesh.uploadToGpu()
        cone.uploadToGpu()
        octahedron.uploadToGpu()
        ring.uploadToGpu()
    }
}

private fun MutableList<Float>.pushV(px: Float, py: Float, pz: Float, nx: Float, ny: Float, nz: Float) {
    add(px); add(py); add(pz)
    add(nx); add(ny); add(nz)
}

private fun MutableList<Float>.pushTriFlat(
    ax: Float, ay: Float, az: Float,
    bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float
) {
    val ux = bx - ax; val uy = by - ay; val uz = bz - az
    val vx = cx - ax; val vy = cy - ay; val vz = cz - az
    var nx = uy * vz - uz * vy
    var ny = uz * vx - ux * vz
    var nz = ux * vy - uy * vx
    val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-6f)
    nx /= len; ny /= len; nz /= len
    pushV(ax, ay, az, nx, ny, nz)
    pushV(bx, by, bz, nx, ny, nz)
    pushV(cx, cy, cz, nx, ny, nz)
}

private fun MutableList<Float>.pushQuadFlat(
    ax: Float, ay: Float, az: Float,
    bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float,
    dx: Float, dy: Float, dz: Float
) {
    pushTriFlat(ax, ay, az, bx, by, bz, cx, cy, cz)
    pushTriFlat(ax, ay, az, cx, cy, cz, dx, dy, dz)
}

private fun buildCube(): FloatArray {
    val v = mutableListOf<Float>()
    val h = 0.5f
    // Front (+Z)
    v.pushQuadFlat(-h, -h, h, h, -h, h, h, h, h, -h, h, h)
    // Back (-Z)
    v.pushQuadFlat(h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h)
    // Right (+X)
    v.pushQuadFlat(h, -h, h, h, -h, -h, h, h, -h, h, h, h)
    // Left (-X)
    v.pushQuadFlat(-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h)
    // Top (+Y)
    v.pushQuadFlat(-h, h, h, h, h, h, h, h, -h, -h, h, -h)
    // Bottom (-Y)
    v.pushQuadFlat(-h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h)
    return v.toFloatArray()
}

private fun buildSphere(stacks: Int, slices: Int): FloatArray {
    val v = mutableListOf<Float>()
    val r = 0.5f
    for (i in 0 until stacks) {
        val phi1 = (PI * i / stacks).toFloat()
        val phi2 = (PI * (i + 1) / stacks).toFloat()
        for (j in 0 until slices) {
            val th1 = (2.0 * PI * j / slices).toFloat()
            val th2 = (2.0 * PI * (j + 1) / slices).toFloat()

            val n1x = sin(phi1) * cos(th1); val n1y = cos(phi1); val n1z = sin(phi1) * sin(th1)
            val n2x = sin(phi2) * cos(th1); val n2y = cos(phi2); val n2z = sin(phi2) * sin(th1)
            val n3x = sin(phi2) * cos(th2); val n3y = cos(phi2); val n3z = sin(phi2) * sin(th2)
            val n4x = sin(phi1) * cos(th2); val n4y = cos(phi1); val n4z = sin(phi1) * sin(th2)

            v.pushV(n1x * r, n1y * r, n1z * r, n1x, n1y, n1z)
            v.pushV(n2x * r, n2y * r, n2z * r, n2x, n2y, n2z)
            v.pushV(n3x * r, n3y * r, n3z * r, n3x, n3y, n3z)

            v.pushV(n1x * r, n1y * r, n1z * r, n1x, n1y, n1z)
            v.pushV(n3x * r, n3y * r, n3z * r, n3x, n3y, n3z)
            v.pushV(n4x * r, n4y * r, n4z * r, n4x, n4y, n4z)
        }
    }
    return v.toFloatArray()
}

private fun buildCylinder(segments: Int): FloatArray {
    val v = mutableListOf<Float>()
    val r = 0.5f
    val h = 0.5f
    for (i in 0 until segments) {
        val a1 = (2.0 * PI * i / segments).toFloat()
        val a2 = (2.0 * PI * (i + 1) / segments).toFloat()
        val c1 = cos(a1); val s1 = sin(a1)
        val c2 = cos(a2); val s2 = sin(a2)

        // Side quad with smooth normals
        v.pushV(c1 * r, -h, s1 * r, c1, 0f, s1)
        v.pushV(c1 * r, h, s1 * r, c1, 0f, s1)
        v.pushV(c2 * r, h, s2 * r, c2, 0f, s2)

        v.pushV(c1 * r, -h, s1 * r, c1, 0f, s1)
        v.pushV(c2 * r, h, s2 * r, c2, 0f, s2)
        v.pushV(c2 * r, -h, s2 * r, c2, 0f, s2)

        // Top cap
        v.pushV(0f, h, 0f, 0f, 1f, 0f)
        v.pushV(c2 * r, h, s2 * r, 0f, 1f, 0f)
        v.pushV(c1 * r, h, s1 * r, 0f, 1f, 0f)

        // Bottom cap
        v.pushV(0f, -h, 0f, 0f, -1f, 0f)
        v.pushV(c1 * r, -h, s1 * r, 0f, -1f, 0f)
        v.pushV(c2 * r, -h, s2 * r, 0f, -1f, 0f)
    }
    return v.toFloatArray()
}

private fun buildTaperedLimb(topR: Float, botR: Float, segments: Int): FloatArray {
    // Sculpted anatomical limb/torso segment in y in [-0.5, 0.5] with rounded top & bottom domes
    val v = mutableListOf<Float>()
    val rings = 8
    fun ringRadiusY(t: Int): Pair<Float, Float> {
        val u = t.toFloat() / rings
        val y = -0.5f + u
        val dome = when {
            u < 0.2f -> sin((u / 0.2f) * (PI.toFloat() * 0.5f)) * 0.25f + 0.75f
            u > 0.8f -> sin(((1f - u) / 0.2f) * (PI.toFloat() * 0.5f)) * 0.25f + 0.75f
            else -> 1f
        }
        val baseR = botR + (topR - botR) * u
        return (baseR * dome) to y
    }

    for (t in 0 until rings) {
        val (r1, y1) = ringRadiusY(t)
        val (r2, y2) = ringRadiusY(t + 1)
        val ny1 = if (t == 0) -0.55f else 0f
        val ny2 = if (t + 1 == rings) 0.55f else 0f
        for (i in 0 until segments) {
            val a1 = (2.0 * PI * i / segments).toFloat()
            val a2 = (2.0 * PI * (i + 1) / segments).toFloat()
            val c1 = cos(a1); val s1 = sin(a1)
            val c2 = cos(a2); val s2 = sin(a2)

            v.pushV(c1 * r1, y1, s1 * r1, c1, ny1, s1)
            v.pushV(c1 * r2, y2, s1 * r2, c1, ny2, s1)
            v.pushV(c2 * r2, y2, s2 * r2, c2, ny2, s2)

            v.pushV(c1 * r1, y1, s1 * r1, c1, ny1, s1)
            v.pushV(c2 * r2, y2, s2 * r2, c2, ny2, s2)
            v.pushV(c2 * r1, y1, s2 * r1, c2, ny1, s2)
        }
    }
    // Close top & bottom
    for (i in 0 until segments) {
        val a1 = (2.0 * PI * i / segments).toFloat()
        val a2 = (2.0 * PI * (i + 1) / segments).toFloat()
        val c1 = cos(a1); val s1 = sin(a1)
        val c2 = cos(a2); val s2 = sin(a2)
        val (rt, yt) = ringRadiusY(rings)
        val (rb, yb) = ringRadiusY(0)
        v.pushV(0f, yt + 0.03f, 0f, 0f, 1f, 0f)
        v.pushV(c2 * rt, yt, s2 * rt, 0f, 1f, 0f)
        v.pushV(c1 * rt, yt, s1 * rt, 0f, 1f, 0f)

        v.pushV(0f, yb - 0.03f, 0f, 0f, -1f, 0f)
        v.pushV(c1 * rb, yb, s1 * rb, 0f, -1f, 0f)
        v.pushV(c2 * rb, yb, s2 * rb, 0f, -1f, 0f)
    }
    return v.toFloatArray()
}

private fun buildCone(segments: Int): FloatArray {
    val v = mutableListOf<Float>()
    val r = 0.5f
    val h = 0.5f
    for (i in 0 until segments) {
        val a1 = (2.0 * PI * i / segments).toFloat()
        val a2 = (2.0 * PI * (i + 1) / segments).toFloat()
        val c1 = cos(a1); val s1 = sin(a1)
        val c2 = cos(a2); val s2 = sin(a2)

        v.pushTriFlat(c1 * r, -h, s1 * r, 0f, h, 0f, c2 * r, -h, s2 * r)
        v.pushV(0f, -h, 0f, 0f, -1f, 0f)
        v.pushV(c1 * r, -h, s1 * r, 0f, -1f, 0f)
        v.pushV(c2 * r, -h, s2 * r, 0f, -1f, 0f)
    }
    return v.toFloatArray()
}

private fun buildOctahedron(): FloatArray {
    val v = mutableListOf<Float>()
    val h = 0.55f
    val r = 0.34f
    val pts = arrayOf(
        floatArrayOf(r, 0f, 0f),
        floatArrayOf(0f, 0f, r),
        floatArrayOf(-r, 0f, 0f),
        floatArrayOf(0f, 0f, -r)
    )
    for (i in 0 until 4) {
        val p1 = pts[i]
        val p2 = pts[(i + 1) % 4]
        v.pushTriFlat(p1[0], p1[1], p1[2], 0f, h, 0f, p2[0], p2[1], p2[2])
        v.pushTriFlat(p2[0], p2[1], p2[2], 0f, -h, 0f, p1[0], p1[1], p1[2])
    }
    return v.toFloatArray()
}

private fun buildTorus(majorSegs: Int, minorSegs: Int, minorR: Float): FloatArray {
    val v = mutableListOf<Float>()
    val majorR = 0.42f
    for (i in 0 until majorSegs) {
        val u1 = (2.0 * PI * i / majorSegs).toFloat()
        val u2 = (2.0 * PI * (i + 1) / majorSegs).toFloat()
        for (j in 0 until minorSegs) {
            val w1 = (2.0 * PI * j / minorSegs).toFloat()
            val w2 = (2.0 * PI * (j + 1) / minorSegs).toFloat()

            fun vert(u: Float, w: Float): FloatArray {
                val nx = cos(w) * cos(u)
                val ny = sin(w)
                val nz = cos(w) * sin(u)
                val px = (majorR + minorR * cos(w)) * cos(u)
                val py = minorR * sin(w)
                val pz = (majorR + minorR * cos(w)) * sin(u)
                return floatArrayOf(px, py, pz, nx, ny, nz)
            }

            val p1 = vert(u1, w1)
            val p2 = vert(u2, w1)
            val p3 = vert(u2, w2)
            val p4 = vert(u1, w2)
            v.pushV(p1[0], p1[1], p1[2], p1[3], p1[4], p1[5])
            v.pushV(p2[0], p2[1], p2[2], p2[3], p2[4], p2[5])
            v.pushV(p3[0], p3[1], p3[2], p3[3], p3[4], p3[5])
            v.pushV(p1[0], p1[1], p1[2], p1[3], p1[4], p1[5])
            v.pushV(p3[0], p3[1], p3[2], p3[3], p3[4], p3[5])
            v.pushV(p4[0], p4[1], p4[2], p4[3], p4[4], p4[5])
        }
    }
    return v.toFloatArray()
}
