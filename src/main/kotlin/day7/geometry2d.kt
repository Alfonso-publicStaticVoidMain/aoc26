package day7

import gcd
import minus
import mult
import plus

data class Point(val name: String = "P", val x: Int, val y: Int) {
    constructor(name: String = "P", coordinates: Pair<Int, Int>) : this(name, coordinates.first, coordinates.second)

    val coords: Pair<Int, Int> = x to y
    override fun toString(): String = "$name($x, $y)"

    companion object {
        fun segmentIntersection(name: String, s1: Segment, s2: Segment): Point? =
            s1.pointSet.intersect(s2.pointSet)
                .singleOrNull()
                ?.let { Point(name, it) }

        fun segmentIntersection(name: String, segments: List<Segment>): Point? =
            if (segments.isEmpty()) null
            else segments
                .map { it.pointSet }
                .reduce { acc, points -> acc.intersect(points) }
                .singleOrNull()
                ?.let { Point(name, it) }
    }
}

data class Segment(val from: Point, val to: Point) : Iterable<Pair<Int, Int>> {
    val deltaVector: Pair<Int, Int> = to.coords minus from.coords
    val steps: Int = Int.gcd(deltaVector.first, deltaVector.second)
    val stepVector: Pair<Int, Int> = if (steps == 0) 0 to 0 else (deltaVector.first / steps) to (deltaVector.second / steps)

    val pointList: List<Pair<Int, Int>> =
        if (steps == 0) listOf(from.coords)
        else (0..steps).mapTo(ArrayList(steps + 1)) { k -> from.coords plus (stepVector mult k) }

    val pointSet: Set<Pair<Int, Int>> =
        if (steps == 0) setOf(from.coords)
        else (0..steps).mapTo(HashSet(steps + 1)) { k -> from.coords plus (stepVector mult k) }

    override fun iterator(): Iterator<Pair<Int, Int>> = object : Iterator<Pair<Int, Int>> {
        private var k = 0

        override fun hasNext(): Boolean = k <= steps

        override fun next(): Pair<Int, Int> =
            if (!hasNext()) throw NoSuchElementException()
            else (from.coords plus (stepVector mult k)).also { k += 1 }
    }

}
