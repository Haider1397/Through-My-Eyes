package com.example.engine3d

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.*

class GlMesh(
    val vertexCount: Int,
    private val vboId: Int
) {
    fun draw(posLoc: Int, normLoc: Int, swayLoc: Int) {
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        val stride = 7 * 4
        GLES30.glEnableVertexAttribArray(posLoc)
        GLES30.glVertexAttribPointer(posLoc, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(normLoc)
        GLES30.glVertexAttribPointer(normLoc, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(swayLoc)
        GLES30.glVertexAttribPointer(swayLoc, 1, GLES30.GL_FLOAT, false, stride, 6 * 4)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)
    }
}

object MeshBuilder {
    // Vertex format: x, y, z, nx, ny, nz, swayWeight (7 floats per vertex)
    private fun upload(floats: List<Float>): GlMesh {
        val arr = floats.toFloatArray()
        val buf: FloatBuffer = ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(arr)
        buf.position(0)
        val ids = IntArray(1)
        GLES30.glGenBuffers(1, ids, 0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, ids[0])
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, arr.size * 4, buf, GLES30.GL_STATIC_DRAW)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        return GlMesh(arr.size / 7, ids[0])
    }

    private fun pushTri(
        out: MutableList<Float>,
        p1: FloatArray, p2: FloatArray, p3: FloatArray,
        n1: FloatArray, n2: FloatArray, n3: FloatArray,
        s1: Float, s2: Float, s3: Float
    ) {
        out.add(p1[0]); out.add(p1[1]); out.add(p1[2]); out.add(n1[0]); out.add(n1[1]); out.add(n1[2]); out.add(s1)
        out.add(p2[0]); out.add(p2[1]); out.add(p2[2]); out.add(n2[0]); out.add(n2[1]); out.add(n2[2]); out.add(s2)
        out.add(p3[0]); out.add(p3[1]); out.add(p3[2]); out.add(n3[0]); out.add(n3[1]); out.add(n3[2]); out.add(s3)
    }

    private fun pushFlatTri(
        out: MutableList<Float>,
        p1: FloatArray, p2: FloatArray, p3: FloatArray,
        s1: Float = 0f, s2: Float = 0f, s3: Float = 0f
    ) {
        val ux = p2[0] - p1[0]; val uy = p2[1] - p1[1]; val uz = p2[2] - p1[2]
        val vx = p3[0] - p1[0]; val vy = p3[1] - p1[1]; val vz = p3[2] - p1[2]
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
        nx /= len; ny /= len; nz /= len
        val n = floatArrayOf(nx, ny, nz)
        pushTri(out, p1, p2, p3, n, n, n, s1, s2, s3)
    }

    fun buildSphere(radius: Float = 1f, stacks: Int = 12, slices: Int = 16, swayTop: Float = 0f): GlMesh {
        val out = mutableListOf<Float>()
        for (i in 0 until stacks) {
            val phi1 = PI * i / stacks
            val phi2 = PI * (i + 1) / stacks
            for (j in 0 until slices) {
                val th1 = 2.0 * PI * j / slices
                val th2 = 2.0 * PI * (j + 1) / slices
                val p1 = spherePt(radius, phi1, th1)
                val p2 = spherePt(radius, phi2, th1)
                val p3 = spherePt(radius, phi2, th2)
                val p4 = spherePt(radius, phi1, th2)
                val n1 = norm(p1); val n2 = norm(p2); val n3 = norm(p3); val n4 = norm(p4)
                val s1 = if (swayTop > 0f) ((p1[1] / radius + 1f) * 0.5f) * swayTop else 0f
                val s2 = if (swayTop > 0f) ((p2[1] / radius + 1f) * 0.5f) * swayTop else 0f
                val s3 = if (swayTop > 0f) ((p3[1] / radius + 1f) * 0.5f) * swayTop else 0f
                val s4 = if (swayTop > 0f) ((p4[1] / radius + 1f) * 0.5f) * swayTop else 0f
                pushTri(out, p1, p2, p3, n1, n2, n3, s1, s2, s3)
                pushTri(out, p1, p3, p4, n1, n3, n4, s1, s3, s4)
            }
        }
        return upload(out)
    }

    private fun spherePt(r: Float, phi: Double, theta: Double): FloatArray = floatArrayOf(
        (r * sin(phi) * cos(theta)).toFloat(),
        (r * cos(phi)).toFloat(),
        (r * sin(phi) * sin(theta)).toFloat()
    )

    private fun norm(p: FloatArray): FloatArray {
        val l = sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]).coerceAtLeast(1e-5f)
        return floatArrayOf(p[0] / l, p[1] / l, p[2] / l)
    }

    fun buildCylinder(radiusTop: Float, radiusBottom: Float, height: Float, slices: Int = 14, swayTop: Float = 0f): GlMesh {
        val out = mutableListOf<Float>()
        val halfH = height * 0.5f
        for (i in 0 until slices) {
            val a1 = 2.0 * PI * i / slices
            val a2 = 2.0 * PI * (i + 1) / slices
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            val c2 = cos(a2).toFloat(); val s2 = sin(a2).toFloat()

            val b1 = floatArrayOf(radiusBottom * c1, -halfH, radiusBottom * s1)
            val b2 = floatArrayOf(radiusBottom * c2, -halfH, radiusBottom * s2)
            val t1 = floatArrayOf(radiusTop * c1, halfH, radiusTop * s1)
            val t2 = floatArrayOf(radiusTop * c2, halfH, radiusTop * s2)

            val n1 = norm(floatArrayOf(c1, 0.15f, s1))
            val n2 = norm(floatArrayOf(c2, 0.15f, s2))
            pushTri(out, b1, t1, t2, n1, n1, n2, 0f, swayTop, swayTop)
            pushTri(out, b1, t2, b2, n1, n2, n2, 0f, swayTop, 0f)

            // Top cap
            val topCenter = floatArrayOf(0f, halfH, 0f)
            val topN = floatArrayOf(0f, 1f, 0f)
            pushTri(out, topCenter, t2, t1, topN, topN, topN, swayTop, swayTop, swayTop)

            // Bottom cap
            val botCenter = floatArrayOf(0f, -halfH, 0f)
            val botN = floatArrayOf(0f, -1f, 0f)
            pushTri(out, botCenter, b1, b2, botN, botN, botN, 0f, 0f, 0f)
        }
        return upload(out)
    }

    fun buildBox(w: Float, h: Float, d: Float, swayTop: Float = 0f): GlMesh {
        val out = mutableListOf<Float>()
        val x = w * 0.5f; val y = h * 0.5f; val z = d * 0.5f
        val p000 = floatArrayOf(-x, -y, -z); val p100 = floatArrayOf(x, -y, -z)
        val p110 = floatArrayOf(x, y, -z); val p010 = floatArrayOf(-x, y, -z)
        val p001 = floatArrayOf(-x, -y, z); val p101 = floatArrayOf(x, -y, z)
        val p111 = floatArrayOf(x, y, z); val p011 = floatArrayOf(-x, y, z)
        // Front (+z)
        pushFlatTri(out, p001, p101, p111, 0f, 0f, swayTop); pushFlatTri(out, p001, p111, p011, 0f, swayTop, swayTop)
        // Back (-z)
        pushFlatTri(out, p100, p000, p010, 0f, 0f, swayTop); pushFlatTri(out, p100, p010, p110, 0f, swayTop, swayTop)
        // Right (+x)
        pushFlatTri(out, p101, p100, p110, 0f, 0f, swayTop); pushFlatTri(out, p101, p110, p111, 0f, swayTop, swayTop)
        // Left (-x)
        pushFlatTri(out, p000, p001, p011, 0f, 0f, swayTop); pushFlatTri(out, p000, p011, p010, 0f, swayTop, swayTop)
        // Top (+y)
        pushFlatTri(out, p011, p111, p110, swayTop, swayTop, swayTop); pushFlatTri(out, p011, p110, p010, swayTop, swayTop, swayTop)
        // Bottom (-y)
        pushFlatTri(out, p000, p100, p101, 0f, 0f, 0f); pushFlatTri(out, p000, p101, p001, 0f, 0f, 0f)
        return upload(out)
    }

    fun buildPitchedRoof(w: Float, h: Float, d: Float): GlMesh {
        val out = mutableListOf<Float>()
        val x = w * 0.5f; val z = d * 0.5f
        val fl = floatArrayOf(-x, 0f, z); val fr = floatArrayOf(x, 0f, z)
        val bl = floatArrayOf(-x, 0f, -z); val br = floatArrayOf(x, 0f, -z)
        val topF = floatArrayOf(0f, h, z); val topB = floatArrayOf(0f, h, -z)
        // Left slope
        pushFlatTri(out, fl, topF, topB); pushFlatTri(out, fl, topB, bl)
        // Right slope
        pushFlatTri(out, fr, br, topB); pushFlatTri(out, fr, topB, topF)
        // Front gable
        pushFlatTri(out, fl, fr, topF)
        // Back gable
        pushFlatTri(out, br, bl, topB)
        return upload(out)
    }

    fun terrainHeightAt(x: Float, z: Float): Float {
        val distFromPath = abs(x - sin(z * 0.14f) * 1.6f)
        val pathFlatMask = ((distFromPath - 1.6f) / 3.0f).coerceIn(0f, 1f)
        val rolling = (sin(x * 0.18f) * cos(z * 0.15f) * 1.1f + sin(z * 0.08f + 1.2f) * 0.6f) * pathFlatMask
        val outerRise = ((sqrt(x * x + z * z) - 14f).coerceAtLeast(0f) * 0.14f)
        return rolling + outerRise
    }

    fun buildFeltTerrain(size: Float = 44f, divisions: Int = 44): GlMesh {
        val out = mutableListOf<Float>()
        val half = size * 0.5f
        val step = size / divisions

        fun pt(ix: Int, iz: Int): FloatArray {
            val x = -half + ix * step
            val z = -half + iz * step
            return floatArrayOf(x, terrainHeightAt(x, z), z)
        }

        fun nrm(x: Float, z: Float): FloatArray {
            val e = 0.2f
            val hL = terrainHeightAt(x - e, z)
            val hR = terrainHeightAt(x + e, z)
            val hD = terrainHeightAt(x, z - e)
            val hU = terrainHeightAt(x, z + e)
            return norm(floatArrayOf(hL - hR, 2f * e, hD - hU))
        }

        for (ix in 0 until divisions) {
            for (iz in 0 until divisions) {
                val p1 = pt(ix, iz)
                val p2 = pt(ix, iz + 1)
                val p3 = pt(ix + 1, iz + 1)
                val p4 = pt(ix + 1, iz)
                val n1 = nrm(p1[0], p1[2])
                val n2 = nrm(p2[0], p2[2])
                val n3 = nrm(p3[0], p3[2])
                val n4 = nrm(p4[0], p4[2])
                pushTri(out, p1, p2, p3, n1, n2, n3, 0f, 0f, 0f)
                pushTri(out, p1, p3, p4, n1, n3, n4, 0f, 0f, 0f)
            }
        }
        return upload(out)
    }

    fun buildStitchedPath(length: Float = 32f, halfWidth: Float = 1.45f, segments: Int = 48): GlMesh {
        val out = mutableListOf<Float>()
        val startZ = -length * 0.5f
        val step = length / segments
        for (i in 0 until segments) {
            val z1 = startZ + i * step
            val z2 = startZ + (i + 1) * step
            val cx1 = sin(z1 * 0.14f) * 1.6f
            val cx2 = sin(z2 * 0.14f) * 1.6f
            val y1 = terrainHeightAt(cx1, z1) + 0.035f
            val y2 = terrainHeightAt(cx2, z2) + 0.035f
            val p1 = floatArrayOf(cx1 - halfWidth, y1, z1)
            val p2 = floatArrayOf(cx2 - halfWidth, y2, z2)
            val p3 = floatArrayOf(cx2 + halfWidth, y2, z2)
            val p4 = floatArrayOf(cx1 + halfWidth, y1, z1)
            val n = floatArrayOf(0f, 1f, 0f)
            pushTri(out, p1, p2, p3, n, n, n, 0f, 0f, 0f)
            pushTri(out, p1, p3, p4, n, n, n, 0f, 0f, 0f)
        }
        return upload(out)
    }

    fun buildChenillePetalLoop(): GlMesh {
        // Tapered looped chenille petal pointing along +X with soft thickness
        val out = mutableListOf<Float>()
        val steps = 10
        val ringSlices = 6
        val tubeR = 0.055f
        fun loopPos(t: Double): FloatArray {
            val a = t * PI * 2.0
            val rx = (sin(a * 0.5) * 0.28).toFloat()
            val rz = (sin(a) * 0.11).toFloat()
            val ry = (sin(a * 0.5) * 0.06).toFloat()
            return floatArrayOf(rx, ry, rz)
        }
        for (i in 0 until steps) {
            val t1 = i.toDouble() / steps
            val t2 = (i + 1).toDouble() / steps
            val c1 = loopPos(t1)
            val c2 = loopPos(t2)
            for (j in 0 until ringSlices) {
                val r1 = 2.0 * PI * j / ringSlices
                val r2 = 2.0 * PI * (j + 1) / ringSlices
                val off1 = floatArrayOf(0f, (cos(r1) * tubeR).toFloat(), (sin(r1) * tubeR).toFloat())
                val off2 = floatArrayOf(0f, (cos(r2) * tubeR).toFloat(), (sin(r2) * tubeR).toFloat())
                val a = floatArrayOf(c1[0] + off1[0], c1[1] + off1[1], c1[2] + off1[2])
                val b = floatArrayOf(c2[0] + off1[0], c2[1] + off1[1], c2[2] + off1[2])
                val c = floatArrayOf(c2[0] + off2[0], c2[1] + off2[1], c2[2] + off2[2])
                val d = floatArrayOf(c1[0] + off2[0], c1[1] + off2[1], c1[2] + off2[2])
                pushFlatTri(out, a, b, c, 0.65f, 0.85f, 0.85f)
                pushFlatTri(out, a, c, d, 0.65f, 0.85f, 0.65f)
            }
        }
        return upload(out)
    }
}
