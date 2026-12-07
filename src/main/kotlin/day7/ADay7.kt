package day7

import lines
import plus
import kotlin.text.split

data class DeltaRef(val reference: String, val delta: Pair<Int, Int>)

data class SegmentRef(val fromRef: String, val toRef: String)

fun parseCoords(str: String): Pair<Int, Int> =
    str.split(',')
        .also { if (it.size != 2) throw RuntimeException("Invalid coordinates $str, which contain ${it.size} coordinates when 2 were expected") }
        .let { it[0].toInt() to it[1].toInt() }

fun main() {
    val input = lines("src/main/kotlin/day7/input_day7.txt")

    val expectedPointNames: MutableSet<String> = HashSet(input.size)
    val pointRegistry: MutableMap<String, Point> = HashMap(input.size)
    val deferredDeltaDefinitions: MutableMap<String, DeltaRef> = HashMap(input.size)
    val deferredSegmentDefinitions = HashMap<String, List<SegmentRef>>().withDefault { ArrayList() }

    input.forEach { line -> when {
        line.contains(" is at ") -> {
            // A is at 10606,13707
            val split = line
                .trim()
                .split(" is at ")
                .also { if (it.size != 2) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 2 were expected") }
            // ["A", "10606,13707"]
            val name = split[0]
            val coords = parseCoords(split[1])
            expectedPointNames.add(name)
            pointRegistry[name] = Point(name, coords)
        }

        line.contains(" is ") && line.contains(" from ") -> {
            // B is +17,-161 from A
            val split = line
                .trim()
                .split(" is ", " from ")
                .also { if (it.size != 3) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 3 were expected") }

            // ["B", "+17,-161", "A"]
            val name = split[0]
            val reference = split[2]
            val delta = parseCoords(split[1])
            expectedPointNames.add(name)
            deferredDeltaDefinitions[name] = DeltaRef(reference, delta)
        }

        line.contains(" is between ") && line.contains(" and ") -> {
            // D is between E and B
            val split = line
                .trim()
                .split(" is between ", " and ")
                .also { if (it.size != 3) throw RuntimeException("Invalid line $line, which is split in ${it.size} chunks when 3 were expected") }

            // ["D", "E", "B"]
            val name = split[0]
            val fromRef = split[1]
            val toRef = split[2]
            expectedPointNames.add(name)
            deferredSegmentDefinitions.merge(name, listOf(SegmentRef(fromRef, toRef))) { l1, l2 -> l1 + l2 }
        }

        else -> println("Line '$line' (${input.indexOf(line)}) doesn't satisfy the expected syntax. Skipping it.")
    } }

    var iteration = 0
    while (pointRegistry.keys.size < expectedPointNames.size) {
        println("\n--------------------------------------------------------------------------------\n")
        println("Iteration: ${++iteration}\nPoints in the registry: ${pointRegistry.keys.size} / ${expectedPointNames.size}\n")

        println("Processing delta statements (${deferredDeltaDefinitions.keys.filter { it !in pointRegistry.keys }.size})")
        for ((name, deltaStmt) in deferredDeltaDefinitions) {
            if (name in pointRegistry.keys) continue
            println("Processing delta stmt: $name -> ${deltaStmt.reference} + ${deltaStmt.delta}")
            pointRegistry[deltaStmt.reference]
                ?.also { pointRegistry[name] = Point(name, it.coords plus deltaStmt.delta) }
                .also {
                    if (it == null) println("Point ${deltaStmt.reference} not found in the registry still.\n")
                    else println("Point ${deltaStmt.reference} processed correctly\n")
                }
        }

        println("**********************************************************************************\n")
        println("Processing segment statements (${deferredSegmentDefinitions.keys.filter { it !in pointRegistry.keys }.size})")
        seg_stmt@ for ((name, segRefList) in deferredSegmentDefinitions) {
            if (name in pointRegistry.keys) continue
            println("Processing the segment list stmt $name -> $segRefList")
            val segments = segRefList.map { (fromRef, toRef) ->
                val from = pointRegistry[fromRef]

                if (from == null) {
                    println("Point $fromRef not found in the registry still.\n")
                    continue@seg_stmt
                }

                val to = pointRegistry[toRef]

                if (to == null) {
                    println("Point $toRef not found in the registry still.\n")
                    continue@seg_stmt
                }

                println("Segment $from -> $to created correctly.")
                Segment(from, to)
            }

            val newPoint = Point.segmentIntersection(name, segments)

            if (newPoint == null) {
                println("Point $name cannot be explicitly determined within the segments $segments")
                continue@seg_stmt
            }

            pointRegistry[name] = newPoint
        }

    }

    val shovelLocation = pointRegistry["SHOVEL"]
    println("Shovel location is: $shovelLocation")

}