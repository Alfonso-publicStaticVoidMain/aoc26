package day5

import bfs
import ONE_OR_MORE_WHITESPACE_REGEX
import printInputsOutputs

/** Yields all the possible ways to pick 3 elements from this list, with replacing and when order matters. */
fun <T> List<T>.pickThree(): List<List<T>> {
    val results = mutableListOf<List<T>>()

    for (i in this)
        for (j in this)
            for (k in this)
                results.add(listOf(i, j, k))

    return results
}

fun main() {
    val inputsOutputsAppend3 = mapOf(
        "" to "3",
        "3" to "33",
        "1" to "13",
        "104" to "1043",
        "69" to "693"
    )

    printInputsOutputs(inputsOutputsAppend3, MWButton.fromString("[3]")!!::press)

    val inputsOutputsAppend69 = mapOf(
        "" to "69",
        "69" to "6969",
        "1" to "169",
        "20" to "2069"
    )

    printInputsOutputs(inputsOutputsAppend69, MWButton.fromString("[69]")!!::press)

    val inputsOutputsStar2 = mapOf(
        "" to "",
        "2" to "4",
        "4" to "8",
        "3" to "6",
        "10" to "20"
    )

    printInputsOutputs(inputsOutputsStar2, MWButton.fromString("[*2]")!!::press)

    val inputsOutputsSlash2 = mapOf(
        "" to "",
        "2" to "1",
        "4" to "2",
        "5" to "2",
        "6" to "3",
        "7" to "3",
        "20" to "10",
        "21" to "10"
    )

    printInputsOutputs(inputsOutputsSlash2, MWButton.fromString("[/2]")!!::press)

    val inputsOutputsArrow5to1 = mapOf(
        "" to "",
        "5" to "1",
        "1" to "1",
        "23467" to "23467",
        "100" to "100",
        "505" to "101",
        "515" to "111",
        "55" to "11"
    )

    printInputsOutputs(inputsOutputsArrow5to1, MWButton.fromString("[5->1]")!!::press)

    val inputsOutputsOctal = mapOf(
        "" to "",
        "1" to "1",
        "7" to "7",
        "8" to "10",
        "9" to "11"
    )

    printInputsOutputs(inputsOutputsOctal, MWButton.fromString("[oct]")!!::press)

    val inputsOutputsBKSP = mapOf(
        "" to "",
        "1" to "",
        "2" to "",
        "10" to "1",
        "20" to "2",
        "21" to "2",
        "145" to "14",
        "696" to "69"
    )

    printInputsOutputs(inputsOutputsBKSP, MWButton.fromString("[bksp]")!!::press)

    val testingInput: List<MWButton> = "[9] [*9] [/2] [1->9] [oct] [bksp]".split(ONE_OR_MORE_WHITESPACE_REGEX).mapNotNull { MWButton.fromString(it) }
    val actualInput: List<MWButton> = "[oct] [7] [0->5] [*7] [/3] [1->9] [*6] [bksp] [1]".split(ONE_OR_MORE_WHITESPACE_REGEX).mapNotNull { MWButton.fromString(it) }

    val sumCalcFunc: (List<MWButton>) -> Int? = { buttons ->
        buttons.pickThree()
            .map { buttons -> buttons.fold("") { acc, button -> button.press(acc) } }
            .distinct()
            .sumOf { it.toFancyInt() }
    }

    printInputsOutputs(mapOf(testingInput to 4268, actualInput to null), sumCalcFunc)

    val totalSum = actualInput.pickThree()
        .map { buttons -> buttons.fold("") { acc, button -> button.press(acc) } }
        .distinct()
        .sumOf { it.toFancyInt() }

    println("Sum of all numbers that can be found with three buttons is $totalSum")

    val reachedInputs: Set<String> = bfs("") {
        actualInput.map { button -> button.pressClamped(it, 4) }
    }

    println("You can achieve ${reachedInputs.size} different numbers when pressing any number of buttons.")

    val totalReachedSum = reachedInputs.sumOf { it.toFancyInt() }

    println("Sum of all numbers that can be found with any number of buttons (clamped length to 4): $totalReachedSum") // 42224328
}