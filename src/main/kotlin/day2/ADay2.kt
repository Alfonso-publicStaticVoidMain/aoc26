package day2

import Edge
import Graph
import openCharSequence
import kotlin.io.path.Path

fun computeTotalDistance(colors: Sequence<Color>): Int {
    var totalDistance = 0
    var previousColor: Color = colors.first()

    for (c in colors) {
        totalDistance += Color.distance(previousColor, c)
        previousColor = c
    }

    return totalDistance
}

fun buildConnectivityGraph(colors: List<Color>): Graph<String> {
    val vertices = colors.mapIndexed { index, color -> "${color}_$index" }
    val edges = mutableListOf<Edge<String>>()

    for (i in colors.indices) {
        val firstVertex = vertices[i]
        for (j in colors.indices) if (i != j) {
            val secondVertex = vertices[j]
            edges.add(Edge(firstVertex, secondVertex, Color.distance(colors[i], colors[j])))
            edges.add(Edge(secondVertex, firstVertex, Color.distance(colors[j], colors[i])))
        }
    }

    return Graph(vertices, edges)
}

fun findMaximalDistance(input: Sequence<Color>, startingColor: Color): Int {
    val remainingColors = input.toMutableList()
    if (remainingColors.isEmpty()) return 0
//    val result = mutableListOf<Color>()

    var totalDistance = 0
    var currentColor = startingColor

    while (remainingColors.isNotEmpty()) {
        val (bestColorNext, distanceFromCurrent) = remainingColors
            .map { it to Color.distance(currentColor, it) }
            .maxBy { it.second }

        totalDistance += distanceFromCurrent
        remainingColors.remove(bestColorNext)
//        result.add(bestColorNext)
        currentColor = bestColorNext
    }

    return totalDistance
}

fun main() {
    val inputSequence = openCharSequence(Path("src/main/kotlin/day2/input_day2.txt"))
        .mapNotNull(Color::fromChar)

    println("Total distance travelled is ${computeTotalDistance(inputSequence)}")

//    val testingInputsSequence = "groovyyoyo".split("").mapNotNull(Color::fromString).asSequence()

    println("Maximal distance that one could travel is: ${findMaximalDistance(inputSequence, Color.Red)}")
}