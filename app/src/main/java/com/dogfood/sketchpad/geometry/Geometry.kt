package com.dogfood.sketchpad.geometry

import com.dogfood.sketchpad.model.Pt
import kotlin.math.abs
import kotlin.math.hypot

/** Geometry helpers for stroke processing. Pure, framework-free. */
object Geometry {

    /** Perpendicular distance from point [p] to the line through [a]-[b]. */
    fun perpendicularDistance(p: Pt, a: Pt, b: Pt): Float {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val length = hypot(dx, dy)
        if (length == 0f) return hypot(p.x - a.x, p.y - a.y)
        val cross = abs(dy * p.x - dx * p.y + b.x * a.y - b.y * a.x)
        return cross / length
    }

    /**
     * Ramer-Douglas-Peucker simplification: drops points that lie within [epsilon] of the
     * line between the kept endpoints. Reduces the point count of a freehand stroke before
     * it is committed, so the document stays small.
     */
    fun simplify(points: List<Pt>, epsilon: Float): List<Pt> {
        if (points.size < 3) return points
        var maxDistance = 0f
        var index = 0
        for (i in 1 until points.lastIndex) {
            val d = perpendicularDistance(points[i], points.first(), points.last())
            if (d > maxDistance) {
                maxDistance = d
                index = i
            }
        }
        return if (maxDistance > epsilon) {
            val left = simplify(points.subList(0, index + 1), epsilon)
            val right = simplify(points.subList(index, points.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(points.first(), points.last())
        }
    }

    fun bounds(points: List<Pt>): Bounds? {
        if (points.isEmpty()) return null
        var minX = points[0].x
        var minY = points[0].y
        var maxX = points[0].x
        var maxY = points[0].y
        for (p in points) {
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
        }
        return Bounds(minX, minY, maxX, maxY)
    }

    data class Bounds(val minX: Float, val minY: Float, val maxX: Float, val maxY: Float)
}
