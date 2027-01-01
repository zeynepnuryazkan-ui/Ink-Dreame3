package com.example.ui.gl

import android.graphics.Color
import android.opengl.Matrix
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class Ray3D(
    val ox: Float,
    val oy: Float,
    val oz: Float,
    val dx: Float,
    val dy: Float,
    val dz: Float
)

object GlMath {
    fun parseHexToRgba(hex: String, alpha: Float = 1f, fallback: Int = 0xFFA84A35.toInt()): FloatArray {
        val parsed = try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            fallback
        }
        return floatArrayOf(
            Color.red(parsed) / 255f,
            Color.green(parsed) / 255f,
            Color.blue(parsed) / 255f,
            alpha
        )
    }

    fun shadeRgba(rgba: FloatArray, factor: Float, out: FloatArray = FloatArray(4)): FloatArray {
        out[0] = (rgba[0] * factor).coerceIn(0f, 1f)
        out[1] = (rgba[1] * factor).coerceIn(0f, 1f)
        out[2] = (rgba[2] * factor).coerceIn(0f, 1f)
        out[3] = rgba[3]
        return out
    }

    fun unprojectRay(
        screenX: Float,
        screenY: Float,
        viewWidth: Int,
        viewHeight: Int,
        invVpMatrix: FloatArray
    ): Ray3D? {
        if (viewWidth <= 0 || viewHeight <= 0) return null
        val ndcX = (2f * screenX / viewWidth.toFloat()) - 1f
        val ndcY = 1f - (2f * screenY / viewHeight.toFloat())

        val nearClip = floatArrayOf(ndcX, ndcY, -1f, 1f)
        val farClip = floatArrayOf(ndcX, ndcY, 1f, 1f)
        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)

        Matrix.multiplyMV(nearWorld, 0, invVpMatrix, 0, nearClip, 0)
        Matrix.multiplyMV(farWorld, 0, invVpMatrix, 0, farClip, 0)

        if (kotlin.math.abs(nearWorld[3]) < 1e-6f || kotlin.math.abs(farWorld[3]) < 1e-6f) return null

        val nx = nearWorld[0] / nearWorld[3]
        val ny = nearWorld[1] / nearWorld[3]
        val nz = nearWorld[2] / nearWorld[3]

        val fx = farWorld[0] / farWorld[3]
        val fy = farWorld[1] / farWorld[3]
        val fz = farWorld[2] / farWorld[3]

        var dx = fx - nx
        var dy = fy - ny
        var dz = fz - nz
        val len = sqrt(dx * dx + dy * dy + dz * dz)
        if (len < 1e-6f) return null
        dx /= len
        dy /= len
        dz /= len

        return Ray3D(nx, ny, nz, dx, dy, dz)
    }

    fun rayIntersectGround(ray: Ray3D, yPlane: Float = 0f): Pair<Float, Float>? {
        if (kotlin.math.abs(ray.dy) < 1e-5f) return null
        val t = (yPlane - ray.oy) / ray.dy
        if (t <= 0.1f) return null
        return (ray.ox + ray.dx * t) to (ray.oz + ray.dz * t)
    }

    fun rayIntersectBox(
        ray: Ray3D,
        minX: Float,
        minY: Float,
        minZ: Float,
        maxX: Float,
        maxY: Float,
        maxZ: Float
    ): Float? {
        var tMin = Float.NEGATIVE_INFINITY
        var tMax = Float.POSITIVE_INFINITY

        val origins = floatArrayOf(ray.ox, ray.oy, ray.oz)
        val dirs = floatArrayOf(ray.dx, ray.dy, ray.dz)
        val mins = floatArrayOf(minX, minY, minZ)
        val maxs = floatArrayOf(maxX, maxY, maxZ)

        for (i in 0 until 3) {
            val d = dirs[i]
            if (kotlin.math.abs(d) < 1e-6f) {
                if (origins[i] < mins[i] || origins[i] > maxs[i]) return null
            } else {
                var t1 = (mins[i] - origins[i]) / d
                var t2 = (maxs[i] - origins[i]) / d
                if (t1 > t2) {
                    val tmp = t1
                    t1 = t2
                    t2 = tmp
                }
                tMin = max(tMin, t1)
                tMax = min(tMax, t2)
                if (tMin > tMax) return null
            }
        }
        return if (tMax > 0f) max(0f, tMin) else null
    }
}
