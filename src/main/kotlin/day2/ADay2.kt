package day2

import chars
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.io.path.Path

fun computeTotalDistance(colors: List<Color>): Int {
    if (colors.isEmpty()) return 0

    var totalDistance = 0
    var currentColor: Color = colors.first()

    for (c in colors) {
        totalDistance += Color.distance(currentColor, c)
        currentColor = c
    }

    return totalDistance
}

suspend fun computeTotalDistanceParallel(
    colors: List<Color>,
    chunks: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): Int {
    if (colors.size < 2) return 0
    val stepCount = colors.size - 1
    val workerCount = minOf(chunks.coerceAtLeast(1), stepCount)
    val chunkSize = (stepCount + workerCount - 1) / workerCount

    return coroutineScope {
        (0 until workerCount)
            .map { worker ->
                async(dispatcher) {
                    val start = worker * chunkSize
                    val end = minOf(start + chunkSize, stepCount)
                    var partialSum = 0
                    for (position in start until end) {
                        partialSum += Color.distance(colors[position], colors[position + 1])
                    }
                    partialSum
                }
            }
            .awaitAll()
            .sum()
    }
}

fun findMaximalDistance(colors: List<Color>, startingColor: Color): Int {
    if (colors.isEmpty()) return 0

    val remainingColors = colors.toMutableList()
    var totalDistance = 0
    var currentColor = startingColor

    while (remainingColors.isNotEmpty()) {
        val (bestColorNext, distanceFromCurrent) = remainingColors
            .map { it to Color.distance(currentColor, it) }
            .maxBy { it.second }

        totalDistance += distanceFromCurrent
        remainingColors.remove(bestColorNext)
        currentColor = bestColorNext
    }

    return totalDistance
}

fun main() {
    val inputSequence = chars(Path("src/main/kotlin/day2/input_day2.txt")).mapNotNull(Color::fromChar)

    println("Total distance travelled is ${computeTotalDistance(inputSequence)}")
    println("Maximal distance that one could travel is: ${findMaximalDistance(inputSequence, Color.Red)}")
}