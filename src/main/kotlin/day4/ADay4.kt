package day4

import day2.Color
import day2.combineWith
import day2.equalTo
import day2.toColorList
import lines
import printInputsOutputs
import repeatAndTake

fun minInstr(colors: List<Color>): Int {
    if (colors.isEmpty()) return 0

    val candidates = ArrayList<Color>(colors.size)

    for (color in colors) {
        candidates.add(color)
        if (candidates.repeatAndTake(colors.size).equalTo(colors)) return candidates.size
    }

    return colors.size
}

fun minInstrIllegibleColors(colors: List<Color?>): Int =
    when {
        colors.isEmpty() -> 0
        colors.size == 1 -> 1
        else -> (1 until colors.size).firstOrNull { chunkSize ->
            (colors.indices step chunkSize)
                .map { start -> colors.subList(start, minOf(start + chunkSize, colors.size)) }
                .reduce { acc, slice -> acc.combineWith(slice) ?: return@firstOrNull false }
            true
        } ?: colors.size
    }

fun main() {
    val strInput1 = "rgbrgbrgbr"
    val n = minInstr(strInput1.toColorList().map { it!! })
    val m = minInstrIllegibleColors(strInput1.toColorList())

    println(strInput1)
    println("$n $m")

    val inputsOutputsIllegibleColors = mapOf(
        "?rv" to 2,
        "vrv" to 2,
        "o??v???y" to 5,
        "ovyvoovy" to 5,
        "??bg?v??" to 4,
        "bvbgbvbg" to 4,
        "??b?????" to 1,
        "bbbbbbbb" to 1,
        "???" to 1,
        "rrr" to 1,
    )

    val funcMinInstrIllColor: (String) -> Int = { minInstrIllegibleColors(it.toColorList()) }

    printInputsOutputs(inputsOutputsIllegibleColors, funcMinInstrIllColor)

    val combineInputsOutputs = mapOf(
        ("r" to "r") to "r".toColorList(),
        ("ry" to "ry") to "ry".toColorList(),
        ("?r" to "y?") to "yr".toColorList(),
        ("rgb" to "rgb") to "rgb".toColorList(),
        ("r??" to "?g?") to "rg?".toColorList()
    )

    val funcCombineWith: (Pair<String, String>) -> List<Color?>? = { (str1, str2) -> str1.toColorList().combineWith(str2.toColorList()) }

    printInputsOutputs(combineInputsOutputs, funcCombineWith)

    val input = lines("src/main/kotlin/day4/input_day4.txt")

    val fewestInstr = input.sumOf { barCode -> minInstrIllegibleColors(barCode.toColorList()) }
    println("The fewest number of instructions to print every bar code is $fewestInstr")

    val inputOneBarcode = input.joinToString("")
    println("The fewest number of instructions to print the one huge barcode (${inputOneBarcode.length} size) is ${minInstrIllegibleColors(inputOneBarcode.toColorList())}")
}