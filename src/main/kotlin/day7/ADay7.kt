package day7

import div
import lines
import minus
import times
import plus
import unaryMinus
import kotlin.collections.plus
import kotlin.text.split

fun Iterable<PointDefinition>.deltas(): List<PointDefinition> = filterIsInstance<Delta>()
fun Iterable<PointDefinition>.middles(): List<PointDefinition> = filterIsInstance<MiddleSegment>()
fun Iterable<PointDefinition>.projections(): List<PointDefinition> = filterIsInstance<Projection>()

sealed interface PointDefinition

data class Delta(val reference: String, val delta: Point2D) : PointDefinition
data class MiddleSegment(val from: String, val to: String) : PointDefinition
data class Projection(val from: String, val middle: String) : PointDefinition

fun parseCoords(str: String): Pair<Int, Int> =
    str.split(',')
        .also { if (it.size != 2) throw RuntimeException("Invalid coordinates $str, which contain ${it.size} coordinates when 2 were expected") }
        .let { it[0].toInt() to it[1].toInt() }

fun parseLines(input: List<String>): Pair<MutableMap<String, Point2D>, MutableMap<String, List<PointDefinition>>> {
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
        var defsAdded = false

        for ((name, definitions) in definitionRegistry) {
            if (pointRegistry.contains(name)) continue
            for (def in definitions) when (def) {
                is Delta -> {
                    pointRegistry[def.reference]?.also { pointRegistry[name] = it + def.delta }
                    definitions
                        .mapNotNull {
                            if (it is MiddleSegment) when (def.reference) {
                                it.from -> it.to
                                it.to -> it.from
                                else -> null
                            }
                            else null
                        }
                        .forEach {
                            definitionRegistry.merge(name, listOf(Delta(it, -def.delta))) { l1, l2 -> l1 + l2 }
                            defsAdded = true
                        }
                }
                is MiddleSegment -> {
                    val fromPoint = pointRegistry[def.from] ?: continue
                    val toPoint = pointRegistry[def.to] ?: continue
                    pointRegistry[name] = ((fromPoint + toPoint) / 2) ?: continue
                    definitions
                        .mapNotNull {
                            if (it is Delta) when (it.reference) {
                                def.from -> def.to to it.delta
                                def.to -> def.from to it.delta
                                else -> null
                            }
                            else null
                        }
                        .forEach { (point, delta) ->
                            definitionRegistry.merge(name, listOf(Delta(point, -delta))) { l1, l2 -> l1 + l2 }
                            defsAdded = true
                        }
                }
                is Projection -> {
                    val fromPoint = pointRegistry[def.from] ?: continue
                    val middlePoint = pointRegistry[def.middle] ?: continue
                    pointRegistry[name] = (middlePoint * 2) - fromPoint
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

        if (previousNames == pointRegistry.size && !defsAdded) break
    }

    println("${pointRegistry.size} / ${definitionRegistry.size + pointRegistry.size} were found.")
    println("X's definitions: ${definitionRegistry["X"]}")

}