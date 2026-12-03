package y2024

import ONE_OR_MORE_WHITESPACE_REGEX
import lines
import printInputsOutputs
import kotlin.io.path.Path
import kotlin.math.abs

fun isReportSafe(report: List<Int>): Boolean {
    if (report.size <= 1) return true

    //println("isReportSafe called with input: $report")

    val isDescending = report[0] > report[1]

    //println("Result: $result")

    return report
        .zipWithNext { a, b -> isDescending == a > b && abs(a - b) in 0..3 }
        .all { it }
}

fun isSafeWhenRemovingAnyMember(report: List<Int>): Boolean =
    report.indices.any { removedIndex -> isReportSafe(report.filterIndexed { index, _ -> index != removedIndex }) }

fun main() {
    val input = lines(Path("src/main/kotlin/y2024/input_day2.txt")).map { line ->
        line.split(ONE_OR_MORE_WHITESPACE_REGEX).mapNotNull { it.toIntOrNull() }
    }

    val safeReports = input.count { isReportSafe(it) }
    val safeReportsWhenRemovingOne = input.count { isSafeWhenRemovingAnyMember(it) }

    val inputsOutputsSafe = mapOf(
        listOf(7, 6, 4, 2, 1) to true,
        listOf(1, 2, 7, 8, 9) to false,
        listOf(9, 7, 6, 2, 1) to false,
        listOf(1, 3, 2, 4, 5) to false,
        listOf(8, 6, 4, 4, 1) to false,
        listOf(1, 3, 6, 7, 9) to true,
    )

    val inputsOutputsSafeWithRemoval = mapOf(
        listOf(7, 6, 4, 2, 1) to true,
        listOf(1, 2, 7, 8, 9) to false,
        listOf(9, 7, 6, 2, 1) to false,
        listOf(1, 3, 2, 4, 5) to true,
        listOf(8, 6, 4, 4, 1) to true,
        listOf(1, 3, 6, 7, 9) to true,
    )

    printInputsOutputs(inputsOutputsSafe, ::isReportSafe)
    printInputsOutputs(inputsOutputsSafeWithRemoval, ::isSafeWhenRemovingAnyMember)

    println("Number of safe reports: $safeReports")
    println("Number of safe reports when removing one member: $safeReportsWhenRemovingOne")
}