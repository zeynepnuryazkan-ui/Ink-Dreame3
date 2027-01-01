package com.example.ui.gl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

class MeshBuffer(data: FloatArray) {
    val vertexCount: Int = data.size / 6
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
    // Existing world & furniture meshes preserved cleanly
    val cube = MeshBuffer(buildCube())
    val sphere = MeshBuffer(buildSphere(stacks = 14, slices = 22))
    val cylinder = MeshBuffer(buildCylinder(segments = 18))
    val capsule = MeshBuffer(buildTaperedLimb(topR = 0.48f, botR = 0.48f, segments = 16))
    val limbTapered = MeshBuffer(buildTaperedLimb(topR = 0.52f, botR = 0.34f, segments = 16))
    val torsoMesh = MeshBuffer(buildTaperedLimb(topR = 0.54f, botR = 0.42f, segments = 18))
    val cone = MeshBuffer(buildCone(segments = 16))
    val octahedron = MeshBuffer(buildOctahedron())
    val ring = MeshBuffer(buildTorus(majorSegs = 20, minorSegs = 8, minorR = 0.12f))

    // High-detail sculpted anatomical Sims 4-quality character & fashion meshes
    val sculptedHead = MeshBuffer(buildSculptedHead(stacks = 22, slices = 28))
    val sculptedJaw = MeshBuffer(buildSculptedJaw(stacks = 10, slices = 18))
    val sculptedNeck = MeshBuffer(buildSculptedNeck(rings = 10, slices = 18))
    val sculptedTorsoFem = MeshBuffer(buildSculptedTorso(feminine = true, rings = 18, slices = 24))
    val sculptedTorsoMasc = MeshBuffer(buildSculptedTorso(feminine = false, rings = 18, slices = 24))
    val sculptedPelvis = MeshBuffer(buildSculptedPelvis(rings = 14, slices = 22))
    val anatomicalLimb = MeshBuffer(buildAnatomicalLimb(rings = 14, slices = 18))
    val sculptedHand = MeshBuffer(buildSculptedHand())
    val sculptedShoe = MeshBuffer(buildSculptedShoe())
    val hairCurtainWave = MeshBuffer(buildHairCurtainWave(rings = 18, slices = 24))
    val hairLock = MeshBuffer(buildHairLock(rings = 12, slices = 12))
    val wideLegPant = MeshBuffer(buildWideLegPant(rings = 14, slices = 20))
    val openCardigan = MeshBuffer(buildOpenCardigan(rings = 14, slices = 22))
    val pleatedSkirt = MeshBuffer(buildPleatedSkirt(rings = 10, slices = 28))
    val crossbodyBag = MeshBuffer(buildCrossbodyBag())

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
        sculptedHead.uploadToGpu()
        sculptedJaw.uploadToGpu()
        sculptedNeck.uploadToGpu()
        sculptedTorsoFem.uploadToGpu()
        sculptedTorsoMasc.uploadToGpu()
        sculptedPelvis.uploadToGpu()
        anatomicalLimb.uploadToGpu()
        sculptedHand.uploadToGpu()
        sculptedShoe.uploadToGpu()
        hairCurtainWave.uploadToGpu()
        hairLock.uploadToGpu()
        wideLegPant.uploadToGpu()
        openCardigan.uploadToGpu()
        pleatedSkirt.uploadToGpu()
        crossbodyBag.uploadToGpu()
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

private data class Vec3(val x: Float, val y: Float, val z: Float)

/**
 * Builds a closed smooth-normal parametric surface from (u in [0..1], v in [0..1])
 * where v wraps smoothly around 2*PI. Uses area-weighted smooth vertex normals.
 */
private fun buildSmoothParametricClosed(
    stacks: Int,
    slices: Int,
    eval: (u: Float, theta: Float) -> Vec3
): FloatArray {
    val rows = stacks + 1
    val cols = slices
    val pos = Array(rows) { r ->
        val u = r.toFloat() / stacks
        Array(cols) { c ->
            val theta = (2.0 * PI * c / cols).toFloat()
            eval(u, theta)
        }
    }
    val accNorm = Array(rows) { Array(cols) { FloatArray(3) } }

    fun addFaceNorm(r0: Int, c0: Int, r1: Int, c1: Int, r2: Int, c2: Int) {
        val a = pos[r0][c0]
        val b = pos[r1][c1]
        val d = pos[r2][c2]
        val ux = b.x - a.x; val uy = b.y - a.y; val uz = b.z - a.z
        val vx = d.x - a.x; val vy = d.y - a.y; val vz = d.z - a.z
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        accNorm[r0][c0][0] += nx; accNorm[r0][c0][1] += ny; accNorm[r0][c0][2] += nz
        accNorm[r1][c1][0] += nx; accNorm[r1][c1][1] += ny; accNorm[r1][c1][2] += nz
        accNorm[r2][c2][0] += nx; accNorm[r2][c2][1] += ny; accNorm[r2][c2][2] += nz
    }

    for (r in 0 until stacks) {
        for (c in 0 until cols) {
            val cn = (c + 1) % cols
            // Outward CCW winding when u increases downward (+Y -> -Y) and theta increases +X -> +Z
            addFaceNorm(r, c, r + 1, cn, r + 1, c)
            addFaceNorm(r, c, r, cn, r + 1, cn)
        }
    }

    // Average pole normals cleanly across all slices
    for (poleR in intArrayOf(0, stacks)) {
        var sx = 0f; var sy = 0f; var sz = 0f
        for (c in 0 until cols) {
            sx += accNorm[poleR][c][0]
            sy += accNorm[poleR][c][1]
            sz += accNorm[poleR][c][2]
        }
        for (c in 0 until cols) {
            accNorm[poleR][c][0] = sx
            accNorm[poleR][c][1] = sy
            accNorm[poleR][c][2] = sz
        }
    }

    val out = ArrayList<Float>(stacks * cols * 6 * 6)
    fun pushIdx(r: Int, c: Int) {
        val p = pos[r][c]
        val n = accNorm[r][c]
        val len = sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]).coerceAtLeast(1e-6f)
        out.pushV(p.x, p.y, p.z, n[0] / len, n[1] / len, n[2] / len)
    }

    for (r in 0 until stacks) {
        for (c in 0 until cols) {
            val cn = (c + 1) % cols
            pushIdx(r, c); pushIdx(r + 1, cn); pushIdx(r + 1, c)
            pushIdx(r, c); pushIdx(r, cn); pushIdx(r + 1, cn)
        }
    }
    return out.toFloatArray()
}

private fun gauss(x: Float, center: Float, width: Float): Float {
    val d = (x - center) / width
    return exp((-d * d).toDouble()).toFloat()
}

/**
 * Anatomically sculpted adult human head mesh in normalized [-0.5..0.5] bounds,
 * front face pointing +Z: cranium dome, brow ridge, subtle orbital socket recess,
 * sculpted zygomatic cheekbones, tapered cheek hollows, defined jawline & chin.
 */
private fun buildSculptedHead(stacks: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(stacks, slices) { u, theta ->
        // u=0 top (+Y), u=1 chin (-Y). theta=0 -> +X, theta=PI/2 -> +Z (face)
        val phi = (u * PI).toFloat()
        val sp = sin(phi)
        val cp = cos(phi)
        val cx = cos(theta)
        val sz = sin(theta)

        var rx = 0.45f
        var rz = 0.49f
        // Narrower lower jaw/chin vs upper cranial vault
        if (cp < 0f) {
            val lower = (-cp).coerceIn(0f, 1f)
            rx *= (1f - 0.34f * lower * lower)
            rz *= (1f - 0.24f * lower * lower)
        } else {
            // Slight temple narrowing toward crown
            rx *= (1f - 0.08f * cp * cp)
        }

        var x = sp * cx * rx
        var y = cp * 0.50f
        var z = sp * sz * rz

        // Occipital fullness in back of skull (-Z)
        if (sz < 0f) {
            z -= (-sz) * gauss(cp, 0.12f, 0.45f) * 0.06f
        }
        // Facial plane sculpting (+Z hemisphere)
        if (sz > 0f) {
            // Brow ridge projection
            z += sz * gauss(cp, 0.24f, 0.16f) * (1f - abs(cx) * 0.65f) * 0.045f
            // Subtle eye socket depression just below brow
            val eyePair = gauss(abs(cx), 0.36f, 0.22f)
            z -= sz * eyePair * gauss(cp, 0.06f, 0.13f) * 0.032f
            // Zygomatic cheekbone fullness
            val cheekPair = gauss(abs(cx), 0.55f, 0.26f)
            val cheekY = gauss(cp, -0.14f, 0.18f)
            z += sz * cheekPair * cheekY * 0.045f
            x += cx * cheekPair * cheekY * 0.024f
            // Midface / maxilla support
            z += sz * gauss(abs(cx), 0.0f, 0.32f) * gauss(cp, -0.22f, 0.20f) * 0.035f
            // Chin projection & jawline taper
            val chinMask = gauss(abs(cx), 0.0f, 0.38f) * gauss(cp, -0.74f, 0.22f)
            z += sz * chinMask * 0.065f
            y -= chinMask * 0.025f
        }

        Vec3(x, y, z)
    }
}

private fun buildSculptedJaw(stacks: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(stacks, slices) { u, theta ->
        val phi = (u * PI).toFloat()
        val sp = sin(phi)
        val cp = cos(phi)
        val cx = cos(theta)
        val sz = sin(theta)
        val taper = if (cp < 0f) 1f - 0.28f * (-cp) else 1f
        val x = sp * cx * 0.48f * taper
        val y = cp * 0.46f
        val z = sp * sz * 0.48f * (if (sz > 0f) 1.06f else 0.90f)
        Vec3(x, y, z)
    }
}

private fun buildSculptedNeck(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.08f -> sin((u / 0.08f) * (PI.toFloat() * 0.5f))
            u > 0.92f -> sin(((1f - u) / 0.08f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        // Flared base into clavicles/traps + slight forward tilt curve
        val baseFlare = 1f + 0.32f * u * u
        val r = 0.36f * cap * baseFlare
        val cx = cos(theta)
        val sz = sin(theta)
        val zShift = (0.5f - u) * 0.05f
        Vec3(cx * r * 0.96f, y, sz * r * 0.92f + zShift)
    }
}

private fun buildSculptedTorso(feminine: Boolean, rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        // u=0 top (collarbone, y=+0.5), u=1 bottom (waist/pelvis join, y=-0.5)
        val y = 0.50f - u
        val cap = when {
            u < 0.06f -> sin((u / 0.06f) * (PI.toFloat() * 0.5f))
            u > 0.94f -> sin(((1f - u) / 0.06f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val cx = cos(theta)
        val sz = sin(theta)

        // Anatomical width & depth profile along torso height
        val shoulderBand = gauss(u, 0.14f, 0.16f)
        val chestBand = gauss(u, 0.34f, 0.18f)
        val waistBand = gauss(u, 0.74f, 0.22f)
        val lowerHipStart = gauss(u, 0.96f, 0.14f)

        val widthFactor = if (feminine) {
            0.38f + 0.12f * shoulderBand + 0.05f * chestBand - 0.11f * waistBand + 0.05f * lowerHipStart
        } else {
            0.42f + 0.15f * shoulderBand + 0.08f * chestBand - 0.07f * waistBand + 0.02f * lowerHipStart
        }

        var depthFactor = if (feminine) {
            0.27f + 0.05f * chestBand - 0.04f * waistBand + 0.02f * lowerHipStart
        } else {
            0.30f + 0.07f * chestBand - 0.03f * waistBand + 0.01f * lowerHipStart
        }

        // Front chest/bust or pectoral sculpting (+Z)
        var frontMod = 0f
        if (sz > 0f) {
            if (feminine) {
                val bustSide = gauss(abs(cx), 0.34f, 0.30f)
                frontMod = sz * gauss(u, 0.38f, 0.16f) * bustSide * 0.11f
            } else {
                val pecSide = gauss(abs(cx), 0.34f, 0.32f)
                frontMod = sz * gauss(u, 0.30f, 0.16f) * pecSide * 0.06f
            }
        }
        // Subtle spinal curve along back (-Z)
        val backCurve = if (sz < 0f) (-sz) * gauss(u, 0.68f, 0.25f) * 0.04f else 0f

        val x = cx * widthFactor * cap
        val z = sz * depthFactor * cap + frontMod + backCurve
        Vec3(x, y, z)
    }
}

private fun buildSculptedPelvis(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.08f -> sin((u / 0.08f) * (PI.toFloat() * 0.5f))
            u > 0.92f -> sin(((1f - u) / 0.08f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val cx = cos(theta)
        val sz = sin(theta)
        val hipFull = gauss(u, 0.52f, 0.34f)
        val rx = (0.36f + 0.15f * hipFull) * cap
        var rz = (0.28f + 0.12f * hipFull) * cap
        // Natural anatomical gluteal curve in back (-Z)
        val glute = if (sz < 0f) (-sz) * gauss(u, 0.58f, 0.28f) * 0.085f else 0f
        Vec3(cx * rx, y, sz * rz - glute)
    }
}

/**
 * Muscle-contoured anatomical limb (for thighs, calves, upper arms, forearms).
 * Top is fuller, mid-upper has natural muscle belly, tapers cleanly to wrist/ankle.
 */
private fun buildAnatomicalLimb(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.08f -> sin((u / 0.08f) * (PI.toFloat() * 0.5f))
            u > 0.92f -> sin(((1f - u) / 0.08f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val muscleBelly = gauss(u, 0.30f, 0.28f) * 0.10f
        val taper = (0.50f - 0.17f * u + muscleBelly) * cap
        val cx = cos(theta)
        val sz = sin(theta)
        // Slight front-to-back anatomical cross-section (not a pure cylinder)
        val backMuscle = if (sz < 0f) (-sz) * gauss(u, 0.34f, 0.22f) * 0.05f else 0f
        Vec3(cx * taper * 0.96f, y, sz * taper * 1.04f - backMuscle)
    }
}

/**
 * Sculpted anatomical hand with tapered palm + thumb + grouped 4-finger silhouette.
 */
private fun buildSculptedHand(): FloatArray {
    val v = mutableListOf<Float>()
    fun addBox(cx: Float, cy: Float, cz: Float, sx: Float, sy: Float, sz: Float, rotZDeg: Float = 0f, rotXDeg: Float = 0f) {
        val rz = (rotZDeg * PI / 180.0).toFloat()
        val rx = (rotXDeg * PI / 180.0).toFloat()
        val czr = cos(rz); val szr = sin(rz)
        val cxr = cos(rx); val sxr = sin(rx)
        fun xform(lx: Float, ly: Float, lz: Float): Vec3 {
            val px = lx * sx
            val py = ly * sy
            val pz = lz * sz
            // rotate X then Z
            val y1 = py * cxr - pz * sxr
            val z1 = py * sxr + pz * cxr
            val x2 = px * czr - y1 * szr
            val y2 = px * szr + y1 * czr
            return Vec3(x2 + cx, y2 + cy, z1 + cz)
        }
        val h = 0.5f
        val corners = arrayOf(
            xform(-h, -h, h), xform(h, -h, h), xform(h, h, h), xform(-h, h, h),
            xform(-h, -h, -h), xform(h, -h, -h), xform(h, h, -h), xform(-h, h, -h)
        )
        fun q(a: Int, b: Int, c: Int, d: Int) {
            v.pushQuadFlat(
                corners[a].x, corners[a].y, corners[a].z,
                corners[b].x, corners[b].y, corners[b].z,
                corners[c].x, corners[c].y, corners[c].z,
                corners[d].x, corners[d].y, corners[d].z
            )
        }
        q(0, 1, 2, 3); q(5, 4, 7, 6); q(1, 5, 6, 2); q(4, 0, 3, 7); q(3, 2, 6, 7); q(4, 5, 1, 0)
    }
    // Palm (centered slightly below wrist)
    addBox(0f, -0.10f, 0f, 0.44f, 0.46f, 0.20f)
    // 4 sculpted fingers with natural lengths (index, middle, ring, pinky)
    addBox(-0.155f, -0.44f, 0.025f, 0.095f, 0.34f, 0.105f, rotXDeg = 8f)
    addBox(-0.052f, -0.47f, 0.028f, 0.098f, 0.38f, 0.108f, rotXDeg = 10f)
    addBox(0.052f, -0.45f, 0.025f, 0.095f, 0.35f, 0.105f, rotXDeg = 10f)
    addBox(0.152f, -0.40f, 0.020f, 0.085f, 0.28f, 0.095f, rotXDeg = 12f)
    // Anatomical thumb angled gently forward/outward
    addBox(-0.26f, -0.18f, 0.09f, 0.105f, 0.27f, 0.115f, rotZDeg = -28f, rotXDeg = 18f)
    return v.toFloatArray()
}

/**
 * Sculpted modern shoe / sneaker silhouette with rounded toe box, raised tongue/vamp, and heel counter.
 */
private fun buildSculptedShoe(): FloatArray {
    return buildSmoothParametricClosed(12, 20) { u, theta ->
        // u=0 top collar, u=1 sole bottom
        val phi = (u * PI).toFloat()
        val sp = sin(phi)
        val cp = cos(phi)
        val cx = cos(theta)
        val sz = sin(theta)

        var x = sp * cx * 0.40f
        var y = cp * 0.42f
        var z = sp * sz * 0.48f

        // Flatten sole cleanly on bottom (cp < -0.4)
        if (y < -0.18f) {
            y = -0.18f + (y + 0.18f) * 0.25f
        }
        // Elongate toe box forward (+Z) and narrow heel (-Z)
        if (sz > 0f) {
            z *= 1.18f
            // Taper toe tip height smoothly
            if (y > 0f) y *= (1f - 0.38f * sz * sz)
        } else {
            x *= 0.86f
        }
        Vec3(x, y, z)
    }
}

/**
 * Flowing wavy curtain hair panel (ideal for back hair & long layered waves with S-curve movement).
 */
private fun buildHairCurtainWave(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.06f -> sin((u / 0.06f) * (PI.toFloat() * 0.5f))
            u > 0.86f -> sin(((1f - u) / 0.14f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val cx = cos(theta)
        val sz = sin(theta)
        val wave = sin(u * 13.5f + cx * 2.2f) * 0.036f * u
        val flare = 1f + 0.14f * sin(u * PI.toFloat() * 0.7f)
        val rx = (0.46f * flare + wave) * cap
        val rz = (0.34f * flare + wave * 0.75f) * cap
        // Slight backward drape at bottom
        val drapeZ = -0.08f * u * u
        Vec3(cx * rx, y, sz * rz + drapeZ)
    }
}

/**
 * Tapered wavy lock / face-framing strand / braid segment.
 */
private fun buildHairLock(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val taper = (1f - 0.52f * u * u) * when {
            u < 0.08f -> sin((u / 0.08f) * (PI.toFloat() * 0.5f))
            u > 0.90f -> sin(((1f - u) / 0.10f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val cx = cos(theta)
        val sz = sin(theta)
        val waveX = sin(u * 10.5f) * 0.11f * u
        val waveZ = cos(u * 8.5f) * 0.07f * u
        Vec3(cx * 0.42f * taper + waveX, y, sz * 0.38f * taper + waveZ)
    }
}

/**
 * Relaxed wide-leg denim / trouser leg with gentle hip fit and flared hem drape.
 */
private fun buildWideLegPant(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.05f -> sin((u / 0.05f) * (PI.toFloat() * 0.5f))
            u > 0.95f -> sin(((1f - u) / 0.05f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val cx = cos(theta)
        val sz = sin(theta)
        val flare = 0.43f + 0.17f * u + sin(u * 18f) * 0.012f * u
        Vec3(cx * flare * cap, y, sz * flare * 1.04f * cap)
    }
}

/**
 * Draped open knit cardigan / coat body leaving the front center open so a crop top/shirt shows underneath!
 */
private fun buildOpenCardigan(rings: Int, slices: Int): FloatArray {
    val v = mutableListOf<Float>()
    // Arc from +65 deg (front right edge) around back (-Z) to +115 deg? Wait:
    // Front is +Z (theta = PI/2). So back is 3*PI/2.
    // Sweep theta from 0.64*PI around back to 2.36*PI (leaves a 0.28*PI front V/U gap at +Z!).
    val startTheta = (0.66 * PI).toFloat()
    val endTheta = (2.34 * PI).toFloat()

    fun eval(u: Float, s: Float, thick: Float): Vec3 {
        val y = 0.50f - u
        val theta = startTheta + (endTheta - startTheta) * s
        val cx = cos(theta)
        val sz = sin(theta)
        val drape = 1f + 0.08f * u * u
        val r = (0.49f * drape) + thick
        return Vec3(cx * r * 1.05f, y, sz * r * 0.72f)
    }

    for (r in 0 until rings) {
        val u1 = r.toFloat() / rings
        val u2 = (r + 1).toFloat() / rings
        for (c in 0 until slices) {
            val s1 = c.toFloat() / slices
            val s2 = (c + 1).toFloat() / slices
            // Outer shell (CCW outward)
            val a = eval(u1, s1, 0.03f); val b = eval(u2, s1, 0.03f)
            val d = eval(u2, s2, 0.03f); val e = eval(u1, s2, 0.03f)
            v.pushQuadFlat(a.x, a.y, a.z, e.x, e.y, e.z, d.x, d.y, d.z, b.x, b.y, b.z)
            // Inner lining (CCW inward toward body)
            val ai = eval(u1, s1, -0.02f); val bi = eval(u2, s1, -0.02f)
            val di = eval(u2, s2, -0.02f); val ei = eval(u1, s2, -0.02f)
            v.pushQuadFlat(ai.x, ai.y, ai.z, bi.x, bi.y, bi.z, di.x, di.y, di.z, ei.x, ei.y, ei.z)
        }
        // Cap front vertical opening edges (s=0 and s=1) so cardigan looks thick & solid
        val l0o = eval(u1, 0f, 0.03f); val l1o = eval(u2, 0f, 0.03f)
        val l0i = eval(u1, 0f, -0.02f); val l1i = eval(u2, 0f, -0.02f)
        v.pushQuadFlat(l0o.x, l0o.y, l0o.z, l1o.x, l1o.y, l1o.z, l1i.x, l1i.y, l1i.z, l0i.x, l0i.y, l0i.z)
        val r0o = eval(u1, 1f, 0.03f); val r1o = eval(u2, 1f, 0.03f)
        val r0i = eval(u1, 1f, -0.02f); val r1i = eval(u2, 1f, -0.02f)
        v.pushQuadFlat(r0i.x, r0i.y, r0i.z, r1i.x, r1i.y, r1i.z, r1o.x, r1o.y, r1o.z, r0o.x, r0o.y, r0o.z)
    }
    // Cap top collar & bottom hem edges
    for (c in 0 until slices) {
        val s1 = c.toFloat() / slices
        val s2 = (c + 1).toFloat() / slices
        val t1o = eval(0f, s1, 0.03f); val t2o = eval(0f, s2, 0.03f)
        val t1i = eval(0f, s1, -0.02f); val t2i = eval(0f, s2, -0.02f)
        v.pushQuadFlat(t1o.x, t1o.y, t1o.z, t1i.x, t1i.y, t1i.z, t2i.x, t2i.y, t2i.z, t2o.x, t2o.y, t2o.z)
        val b1o = eval(1f, s1, 0.03f); val b2o = eval(1f, s2, 0.03f)
        val b1i = eval(1f, s1, -0.02f); val b2i = eval(1f, s2, -0.02f)
        v.pushQuadFlat(b1o.x, b1o.y, b1o.z, b2o.x, b2o.y, b2o.z, b2i.x, b2i.y, b2i.z, b1i.x, b1i.y, b1i.z)
    }
    return v.toFloatArray()
}

private fun buildPleatedSkirt(rings: Int, slices: Int): FloatArray {
    return buildSmoothParametricClosed(rings, slices) { u, theta ->
        val y = 0.50f - u
        val cap = when {
            u < 0.05f -> sin((u / 0.05f) * (PI.toFloat() * 0.5f))
            u > 0.94f -> sin(((1f - u) / 0.06f) * (PI.toFloat() * 0.5f))
            else -> 1f
        }
        val pleat = sin(theta * 14f) * 0.028f * u
        val flare = (0.36f + 0.24f * u + pleat) * cap
        Vec3(cos(theta) * flare, y, sin(theta) * flare * 0.95f)
    }
}

private fun buildCrossbodyBag(): FloatArray {
    return buildSmoothParametricClosed(10, 16) { u, theta ->
        val phi = (u * PI).toFloat()
        val sp = sin(phi); val cp = cos(phi)
        val cx = cos(theta); val sz = sin(theta)
        val rx = 0.45f * (1f + 0.08f * max(0f, -cp))
        val ry = 0.42f
        val rz = 0.24f
        Vec3(sp * cx * rx, cp * ry, sp * sz * rz)
    }
}

private fun buildCube(): FloatArray {
    val v = mutableListOf<Float>()
    val h = 0.5f
    v.pushQuadFlat(-h, -h, h, h, -h, h, h, h, h, -h, h, h)
    v.pushQuadFlat(h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h)
    v.pushQuadFlat(h, -h, h, h, -h, -h, h, h, -h, h, h, h)
    v.pushQuadFlat(-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h)
    v.pushQuadFlat(-h, h, h, h, h, h, h, h, -h, -h, h, -h)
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
            v.pushV(n3x * r, n3y * r, n3z * r, n3x, n3y, n3z)
            v.pushV(n2x * r, n2y * r, n2z * r, n2x, n2y, n2z)

            v.pushV(n1x * r, n1y * r, n1z * r, n1x, n1y, n1z)
            v.pushV(n4x * r, n4y * r, n4z * r, n4x, n4y, n4z)
            v.pushV(n3x * r, n3y * r, n3z * r, n3x, n3y, n3z)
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

        v.pushV(c1 * r, -h, s1 * r, c1, 0f, s1)
        v.pushV(c1 * r, h, s1 * r, c1, 0f, s1)
        v.pushV(c2 * r, h, s2 * r, c2, 0f, s2)

        v.pushV(c1 * r, -h, s1 * r, c1, 0f, s1)
        v.pushV(c2 * r, h, s2 * r, c2, 0f, s2)
        v.pushV(c2 * r, -h, s2 * r, c2, 0f, s2)

        v.pushV(0f, h, 0f, 0f, 1f, 0f)
        v.pushV(c2 * r, h, s2 * r, 0f, 1f, 0f)
        v.pushV(c1 * r, h, s1 * r, 0f, 1f, 0f)

        v.pushV(0f, -h, 0f, 0f, -1f, 0f)
        v.pushV(c1 * r, -h, s1 * r, 0f, -1f, 0f)
        v.pushV(c2 * r, -h, s2 * r, 0f, -1f, 0f)
    }
    return v.toFloatArray()
}

private fun buildTaperedLimb(topR: Float, botR: Float, segments: Int): FloatArray {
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
            v.pushV(p3[0], p3[1], p3[2], p3[3], p3[4], p3[5])
            v.pushV(p2[0], p2[1], p2[2], p2[3], p2[4], p2[5])
            v.pushV(p1[0], p1[1], p1[2], p1[3], p1[4], p1[5])
            v.pushV(p4[0], p4[1], p4[2], p4[3], p4[4], p4[5])
            v.pushV(p3[0], p3[1], p3[2], p3[3], p3[4], p3[5])
        }
    }
    return v.toFloatArray()
}
