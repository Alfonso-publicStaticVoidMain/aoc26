package day2

import chars
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import mapConsecutiveParallel
import kotlin.io.path.Path

fun computeTotalDistance(colors: List<Color>): Int =
    colors.zipWithNext(Color::distance).sum()

suspend fun computeTotalDistanceParallel(
    colors: List<Color>,
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): Int =
    if (colors.size < 2) 0
    else colors.mapConsecutiveParallel(workers, dispatcher, Color::distance).sum()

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
    val inputs = chars(Path("src/main/kotlin/day2/input_day2.txt")).mapNotNull(Color::fromChar)

    println("Total distance travelled is ${computeTotalDistance(inputs)}")
    println("Maximal distance that one could travel is: ${findMaximalDistance(inputs, Color.Red)}")
}