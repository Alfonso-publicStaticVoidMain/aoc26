package day6

import lines
import matrices.IntMatrix
import minus
import plus

fun buildFullNeighborMap(partialConnections: Map<Int, Iterable<Int>>): Map<Int, Set<Int>> {
    val result = HashMap<Int, MutableSet<Int>>()

    for ((node, neighbors) in partialConnections) {
        val resultNeighbors = result.getOrPut(node) { HashSet() }
        for (neighbor in neighbors) {
            resultNeighbors.add(neighbor)
            result.getOrPut(neighbor) { HashSet() }.add(node)
        }
    }

    return result
}

fun buildLayerMap(fullConnections: Map<Int, Collection<Int>>): Map<Int, Set<Int>> {
    // Maps each degree to a set of nodes on that layer.
    // Layer 0 are the corners and borders, layer 1 are the edges connected to them inwards, and so on.
    val layerMap = HashMap<Int, HashSet<Int>>()

    val visited = fullConnections
        .filterValues { it.size == 2 || it.size == 3 }
        .keys
        .toHashSet()
        .also { layerMap[0] = it }

    var targetLayer = 0

    while (true) {
        val newNeighbors = layerMap[targetLayer]!!
            .flatMap { fullConnections[it] ?: throw RuntimeException("Node $it not found on connections map") }
            .filter { it !in visited }
            .toHashSet()

        if (newNeighbors.isNotEmpty()) {
            visited.addAll(newNeighbors)
            layerMap[++targetLayer] = newNeighbors
        }
        else return layerMap
    }
}

fun buildIntMatrix(fullConnections: Map<Int, Collection<Int>>): IntMatrix {
    val side = kotlin.math.sqrt(fullConnections.keys.size.toDouble()).toInt()
    val grid = Array(side) { IntArray(side) { -1 } }
    val placedNodes = HashSet<Int>(side * side)

    val corner = fullConnections.entries.first { it.value.size == 2 }.key
    val (rightNeighbor, downNeighbor) = fullConnections.getValue(corner).toList()

    grid[0][0] = corner
    grid[0][1] = rightNeighbor
    grid[1][0] = downNeighbor
    placedNodes += setOf(corner, rightNeighbor, downNeighbor)

    for (k in 2 until side) {
        val leftId = grid[0][k - 1]
        val nextColId = fullConnections.getValue(leftId).single {
            it !in placedNodes && fullConnections.getValue(it).size in 2..3
        }
        grid[0][k] = nextColId
        placedNodes.add(nextColId)

        val topId = grid[k - 1][0]
        val nextRowId = fullConnections.getValue(topId).single {
            it !in placedNodes && fullConnections.getValue(it).size in 2..3
        }
        grid[k][0] = nextRowId
        placedNodes.add(nextRowId)
    }

    for (r in 1 until side) {
        for (c in 1 until side) {
            val topNeighbors = fullConnections.getValue(grid[r - 1][c])
            val leftNeighbors = fullConnections.getValue(grid[r][c - 1])
            val nextId = topNeighbors.single { it in leftNeighbors && it !in placedNodes }
            grid[r][c] = nextId
            placedNodes.add(nextId)
        }
    }

    return IntMatrix.fromArray(grid)
}

fun main() {
    val input = lines("src/main/kotlin/day6/input_day6.txt")

    val partialConnections = input
        .map { it.split('-').also { strList -> if (strList.size != 2) throw RuntimeException("Damn, $strList has size ${strList.size}") } }
        .associate { it[0].toInt() to it[1].split(',').map { str -> str.trim().toInt() } }

    val fullNeighborMap = buildFullNeighborMap(partialConnections)
    fullNeighborMap.forEach { (i, ints) ->
        println("$i -> $ints")
    }

    println("Number of keys: ${fullNeighborMap.keys.count()}")
    println("Min key: ${fullNeighborMap.keys.min()}\nMax key: ${fullNeighborMap.keys.max()}")

    val layerMap = buildLayerMap(fullNeighborMap)
    val centerElement = layerMap.maxBy { (layer, _) -> layer }.value.first()
    println("The center element is: $centerElement")
    println("--------------------------------------")
    val matrix = buildIntMatrix(fullNeighborMap)
    println(matrix.prettyString())
    println("--------------------------------------")

    val indexOf1 = matrix.indexOf(1)!!
    val indexOf2 = matrix.indexOf(2)!!
    val indexOf3 = matrix.indexOf(3)!!
    println("Index 1 at $indexOf1\nIndex 2 at $indexOf2\nIndex 3 at $indexOf3")

    val expectedIndex1 = 47 to 30
    val expectedIndex2 = 29 to 59
    val expectedIndex3 = 56 to 35

    val expectedDelta1to2 = expectedIndex2 minus expectedIndex1
    val expectedDelta1to3 = expectedIndex3 minus expectedIndex1

    for (orientation in allOrientations(matrix)) {
        val pos1 = orientation.indexOf(1) ?: throw RuntimeException()
        val pos2 = orientation.indexOf(2) ?: throw RuntimeException()
        val pos3 = orientation.indexOf(3) ?: throw RuntimeException()

        val delta1to2 = pos2 minus pos1
        val delta1to3 = pos3 minus pos1

        if (delta1to2 == expectedDelta1to2 && delta1to3 == expectedDelta1to3) {
            val target2026 = orientation.indexOf(2026) ?: throw RuntimeException()
            val offset = expectedIndex1 minus pos1
            val actualTarget = target2026 plus offset
            println("2026 must be in position: $actualTarget")
            break
        }
    }

}

fun allOrientations(base: IntMatrix): List<IntMatrix> {
    val rotations = ArrayList<IntMatrix>(4)
    var current = base
    repeat(4) {
        rotations.add(current)
        current = current.rotate90Clockwise()
    }
    return rotations + rotations.map { it.mirrorHorizontally() }
}
