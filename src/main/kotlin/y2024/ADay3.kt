package y2024

import lines
import kotlin.io.path.Path

private sealed interface MulParseState {
    fun processState(ch: Char): MulParseState

    data object ExpectM : MulParseState {
        override fun processState(ch: Char): MulParseState = if (ch == 'm') ExpectU else ExpectM
    }

    data object ExpectU : MulParseState {
        override fun processState(ch: Char): MulParseState = when (ch) {
            'u' -> ExpectL
            'm' -> ExpectU
            else -> ExpectM
        }
    }

    data object ExpectL : MulParseState {
        override fun processState(ch: Char): MulParseState = when (ch) {
            'l' -> ExpectOpenParen
            'm' -> ExpectU
            else -> ExpectM
        }
    }

    data object ExpectOpenParen : MulParseState {
        override fun processState(ch: Char): MulParseState = when (ch) {
            '(' -> ExpectFirstDigit
            'm' -> ExpectU
            else -> ExpectM
        }
    }

    data object ExpectFirstDigit : MulParseState {
        override fun processState(ch: Char): MulParseState = when {
            ch.isDigit() -> ExpectMoreFirstOrComma(firstNum = ch.digitToInt().toLong())
            ch == 'm' -> ExpectU
            else -> ExpectM
        }
    }

    data class ExpectMoreFirstOrComma(val firstNum: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState = when {
            ch.isDigit() -> ExpectMoreFirstOrComma(firstNum * 10L + ch.digitToInt().toLong())
            ch == ',' -> ExpectSecondDigit(firstNum)
            ch == 'm' -> ExpectU
            else -> ExpectM
        }
    }

    data class ExpectSecondDigit(val firstNum: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState = when {
            ch.isDigit() -> ExpectMoreSecondOrClose(firstNum, ch.digitToInt().toLong())
            ch == 'm' -> ExpectU
            else -> ExpectM
        }
    }

    data class ExpectMoreSecondOrClose(
        val firstNum: Long,
        val secondNum: Long
    ) : MulParseState {
        override fun processState(ch: Char): MulParseState = when {
            ch.isDigit() -> ExpectMoreSecondOrClose(firstNum, secondNum * 10L + ch.digitToInt().toLong())
            ch == ')' -> Finished(result = firstNum * secondNum)
            ch == 'm' -> ExpectU
            else -> ExpectM
        }
    }

    data class Finished(val result: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState =
            if (ch == 'm') ExpectU else ExpectM
    }
}

fun parseMulSum(str: String, allowSpaces: Boolean = false): Long {
    var totalSum = 0L
    var state: MulParseState = MulParseState.ExpectM

    for (i in str.indices) {
        val nextState = state.processState(str[i])
        if (nextState is MulParseState.Finished) {
            totalSum += nextState.result
            state = MulParseState.ExpectM
        }
        else state = nextState
    }

    return totalSum
}

fun main() {
    val input = lines(Path("src/main/kotlin/y2024/input_day3.txt"))

    var totalSum = 0L
    for (line in input) totalSum += parseMulSum(line)
    println("Total sum of valid mul statements is $totalSum")
}