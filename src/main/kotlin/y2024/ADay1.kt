package y2024

import ONE_OR_MORE_WHITESPACE_REGEX
import lines
import kotlin.io.path.Path
import kotlin.math.abs

fun listDistance(left: List<Int>, right: List<Int>): Long {
    val l1Sorted = left.toMutableList().sorted()
    val l2Sorted = right.toMutableList().sorted()

    return l1Sorted.zip(l2Sorted).sumOf { (x, y) -> abs(x.toLong() - y.toLong()) }
}

fun similarityScore(left: List<Int>, right: List<Int>): Long =
    left.sumOf { it.toLong() * right.count { rightNumber -> rightNumber == it } }

fun parseLists(input: List<String>): Pair<List<Int>, List<Int>> {
    val firstList = ArrayList<Int>(input.size)
    val secondList = ArrayList<Int>(input.size)

    input
        .map { it.split(ONE_OR_MORE_WHITESPACE_REGEX).also { chunks -> if (chunks.size != 2) throw RuntimeException("Invalid chunk $chunks") } }
        .forEach {
            firstList.add(it[0].toIntOrNull() ?: throw RuntimeException("${it[0]} is not an Int"))
            secondList.add(it[1].toIntOrNull() ?: throw RuntimeException("${it[1]} is not an Int"))
        }

    return firstList to secondList
}

fun main() {
    val input = lines(Path("src/main/kotlin/y2024/input_day1.txt"))

    val (left, right) = parseLists(input)
    val distance = listDistance(left, right)
    val similarityScore = similarityScore(left, right)

    println("The distance between the lists is $distance")
    println("The similarity score of the two lists is $similarityScore")
}