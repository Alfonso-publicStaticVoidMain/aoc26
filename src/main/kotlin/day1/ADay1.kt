package day1

import openLineSequence
import mapChunksParallel
import mergeMapsToInt
import kotlin.io.path.Path

suspend fun main() {
    val inputSequence: Sequence<Int> = openLineSequence(Path("src/main/kotlin/day1/input_day1.txt"))
        .mapNotNull { it.toIntOrNull() }

    val numbersToOccurrences: List<Pair<Int, Int>> = inputSequence
        .mapChunksParallel(4) { numberList ->
            buildMap {
                for (number in numberList) {
                    val current = get(number)
                    if (current == null) put(number, 1)
                    else put(number, current + 1)
                }
            }
        }
        .mergeMapsToInt()
        .map { (key, value) -> key to value }

    val topThree: List<Int> = numbersToOccurrences
        .sortedByDescending { (_, occurrences) -> occurrences }
        .take(3)
        .map { it.first }

    val bottomThree: List<Int> = numbersToOccurrences
        .sortedBy { (_, occurrences) -> occurrences }
        .take(3)
        .map { it.first }

    println("Top three values are: $topThree")
    println("Their product is ${topThree.reduce { acc, i -> acc * i }}")
    println("----------------------------------------------------------")
    println("Bottom three values are: $bottomThree")
    println("Their product is ${bottomThree.reduce { acc, i -> acc * i }}")
}