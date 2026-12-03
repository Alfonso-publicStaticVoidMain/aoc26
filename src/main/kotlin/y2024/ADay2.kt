package y2024

import ONE_OR_MORE_WHITESPACE_REGEX
import lines
import kotlin.io.path.Path
import kotlin.math.abs

fun isReportSafe(report: List<Int>): Boolean {
    if (report.size <= 1) return true

    val isDescending = report[0] > report[1]

    return report.zipWithNext { a, b ->
        if (isDescending != a < b) false
        else abs(a - b).let { absDiff -> absDiff != 0 && absDiff <= 3 }
    }.all { it }
}

fun parseLine(str: String): List<Int> = str.split(ONE_OR_MORE_WHITESPACE_REGEX).mapNotNull { it.toIntOrNull() }

fun main() {
    val input = lines(Path("src/main/kotlin/y2024/input_day2.txt")).map { parseLine(it) }
    val safeReports = input.count { isReportSafe(it) }
    println("Number of safe reports: $safeReports") // TODO: Not working properly
}