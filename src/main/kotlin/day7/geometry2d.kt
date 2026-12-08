package day7

import div
import gcd
import minus
import mult
import plus

typealias Point2D = Pair<Int, Int>

fun segmentIntersection(name: String, s1: Segment, s2: Segment): Point2D? =
    s1.pointSet.intersect(s2.pointSet).singleOrNull()

fun segmentIntersection(name: String, segments: List<Segment>): Point2D? =
    if (segments.isEmpty()) null
    else segments
        .map { it.pointSet }
        .reduce { acc, points -> acc.intersect(points) }
        .singleOrNull()

data class Segment(val from: Point2D, val to: Point2D) : Iterable<Point2D> {
    val deltaVector: Point2D = to minus from
    val steps: Int = Int.gcd(deltaVector.first, deltaVector.second)
    val stepVector: Point2D = if (steps == 0) 0 to 0 else (deltaVector.first / steps) to (deltaVector.second / steps)

    val middlePoint: Point2D = (from plus to) div 2

    val pointList: List<Point2D> =
        if (steps == 0) listOf(from)
        else (0..steps).mapTo(ArrayList(steps + 1)) { k -> from plus (stepVector mult k) }

    val pointSet: Set<Point2D> =
        if (steps == 0) setOf(from)
        else (0..steps).mapTo(HashSet(steps + 1)) { k -> from plus (stepVector mult k) }

    override fun iterator(): Iterator<Pair<Int, Int>> = object : Iterator<Pair<Int, Int>> {
        private var k = 0

        override fun hasNext(): Boolean = k <= steps

        override fun next(): Pair<Int, Int> =
            if (!hasNext()) throw NoSuchElementException()
            else (from plus (stepVector mult k)).also { k += 1 }
    }

}
