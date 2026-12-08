package day7

import div
import lines
import minus
import mult
import plus
import unaryMinus
import kotlin.text.split

sealed interface PointDefinition

data class Delta(val reference: String, val delta: Point2D) : PointDefinition
data class MiddleSegment(val from: String, val to: String) : PointDefinition
data class Projection(val from: String, val middle: String) : PointDefinition

fun parseCoords(str: String): Pair<Int, Int> =
    str.split(',')
        .also { if (it.size != 2) throw RuntimeException("Invalid coordinates $str, which contain ${it.size} coordinates when 2 were expected") }
        .let { it[0].toInt() to it[1].toInt() }

fun parseLines(input: List<String>): Pair<MutableMap<String, Point2D>, Map<String, List<PointDefinition>>> {
    val pointRegistry: MutableMap<String, Point2D> = HashMap(input.size)
    val definitionRegistry: MutableMap<String, List<PointDefinition>> = HashMap(input.size)

    input.forEach { line -> when {
        line.contains(" is at ") -> {
            // A is at 10606,13707
            val split = line.trim()
                .split(" is at ")
                .also { if (it.size != 2) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 2 were expected") }
            // ["A", "10606,13707"]
            val name = split[0]
            val coords = parseCoords(split[1])

            pointRegistry[name] = coords
        }

        line.contains(" is ") && line.contains(" from ") -> {
            // B is +17,-161 from A
            val split = line.trim()
                .split(" is ", " from ")
                .also { if (it.size != 3) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 3 were expected") }

            // ["B", "+17,-161", "A"]
            val name = split[0]
            val reference = split[2]
            val delta = parseCoords(split[1])

            definitionRegistry.merge(name, listOf(Delta(reference, delta))) { l1, l2 -> l1 + l2 }
            definitionRegistry.merge(reference, listOf(Delta(name, -delta))) { l1, l2 -> l1 + l2 }
        }

        line.contains(" is between ") && line.contains(" and ") -> {
            // D is between E and B
            val split = line.trim()
                .split(" is between ", " and ")
                .also { if (it.size != 3) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 3 were expected") }

            // ["D", "E", "B"]
            // from <-> name <-> to
            val name = split[0]
            val from = split[1]
            val to = split[2]

            definitionRegistry.merge(name, listOf(MiddleSegment(from, to))) { l1, l2 -> l1 + l2 }
            definitionRegistry.merge(from, listOf(Projection(to, name))) { l1, l2 -> l1 + l2 }
            definitionRegistry.merge(to, listOf(Projection(from, name))) { l1, l2 -> l1 + l2 }
        }

        else -> println("Line '$line' (${input.indexOf(line)}) doesn't satisfy the expected syntax. Skipping it.")
    } }

    return pointRegistry to definitionRegistry
}

fun main() {
    val input = lines("src/main/kotlin/day7/input_day7.txt")

    val (pointRegistry, definitionRegistry) = parseLines(input)

    var shovelFound = false
    var xFound = false

    while (!shovelFound || !xFound) {
        val previousNames = pointRegistry.size

        for ((name, definitions) in definitionRegistry) {
            if (pointRegistry.contains(name)) continue
            for (def in definitions) when (def) {
                is Delta -> pointRegistry[def.reference]?.also { pointRegistry[name] = it plus def.delta }
                is MiddleSegment -> {
                    val fromPoint = pointRegistry[def.from] ?: continue
                    val toPoint = pointRegistry[def.to] ?: continue
                    pointRegistry[name] = (fromPoint plus toPoint) div 2
                }
                is Projection -> {
                    val fromPoint = pointRegistry[def.from] ?: continue
                    val middlePoint = pointRegistry[def.middle] ?: continue
                    pointRegistry[name] = (middlePoint mult 2) minus fromPoint
                    /*
                    (from + to) / 2 = middle
                    from + to = 2 * middle
                    to = 2 * middle - from
                    from = 2 * middle - to
                     */
                }
            }
        }

        if (!shovelFound && pointRegistry["SHOVEL"] != null) {
            println("Shovel is at: ${pointRegistry["SHOVEL"]}") // (16477, 15111)
            shovelFound = true
        }

        if (!xFound && pointRegistry["X"] != null) {
            println("Barrel is found: ${pointRegistry["X"]}")
            xFound = true
        }

        if (previousNames == pointRegistry.size) break
    }

    println("${pointRegistry.size} / ${definitionRegistry.size + pointRegistry.size} were found.")
    println("X's definitions: ${definitionRegistry["X"]}")

}