package y2024

import lines
import kotlin.io.path.Path

private sealed interface DoDontParseState {
    fun processState(ch: Char): DoDontParseState

    data object ExpectD : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState = if (ch == 'd') ExpectO else ExpectD
    }

    data object ExpectO : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                'o' -> ExpectNOrParenthesis
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectNOrParenthesis : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                '(' -> ExpectDoCloseParenthesis
                'n' -> ExpectApostrophe
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectDoCloseParenthesis : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                ')' -> FinishedDo
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectApostrophe : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                '\'' -> ExpectT
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectT : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                't' -> ExpectDontParenthesis
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectDontParenthesis : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                '(' -> ExpectDontCloseParenthesis
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object ExpectDontCloseParenthesis : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState =
            when (ch) {
                ')' -> FinishedDont
                'd' -> ExpectO
                else -> ExpectD
            }
    }

    data object FinishedDo : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState = if (ch == 'd') ExpectO else ExpectD
    }

    data object FinishedDont : DoDontParseState {
        override fun processState(ch: Char): DoDontParseState = if (ch == 'd') ExpectO else ExpectD
    }
}

private sealed interface MulParseState {
    fun processState(ch: Char): MulParseState

    data object ExpectM : MulParseState {
        override fun processState(ch: Char): MulParseState = if (ch == 'm') ExpectU else ExpectM
    }

    data object ExpectU : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when (ch) {
                'u' -> ExpectL
                'm' -> ExpectU
                else -> ExpectM
            }
    }

    data object ExpectL : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when (ch) {
                'l' -> ExpectOpenParen
                'm' -> ExpectU
                else -> ExpectM
            }
    }

    data object ExpectOpenParen : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when (ch) {
                '(' -> ExpectFirstDigit
                'm' -> ExpectU
                else -> ExpectM
            }
    }

    data object ExpectFirstDigit : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when {
                ch.isDigit() -> ExpectMoreFirstOrComma(firstNum = ch.digitToInt().toLong())
                ch == 'm' -> ExpectU
                else -> ExpectM
            }
    }

    data class ExpectMoreFirstOrComma(val firstNum: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when {
                ch.isDigit() -> ExpectMoreFirstOrComma(firstNum * 10L + ch.digitToInt().toLong())
                ch == ',' -> ExpectSecondDigit(firstNum)
                ch == 'm' -> ExpectU
                else -> ExpectM
            }
    }

    data class ExpectSecondDigit(val firstNum: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when {
                ch.isDigit() -> ExpectMoreSecondOrClose(firstNum, ch.digitToInt().toLong())
                ch == 'm' -> ExpectU
                else -> ExpectM
            }
    }

    data class ExpectMoreSecondOrClose(
        val firstNum: Long,
        val secondNum: Long
    ) : MulParseState {
        override fun processState(ch: Char): MulParseState =
            when {
                ch.isDigit() -> ExpectMoreSecondOrClose(firstNum, secondNum * 10L + ch.digitToInt().toLong())
                ch == ')' -> Finished(firstNum * secondNum)
                ch == 'm' -> ExpectU
                else -> ExpectM
            }
    }

    data class Finished(val result: Long) : MulParseState {
        override fun processState(ch: Char): MulParseState = if (ch == 'm') ExpectU else ExpectM
    }
}

fun parseMulSum(str: String): Long {
    var totalSum = 0L
    var state: MulParseState = MulParseState.ExpectM

    for (ch in str)
        when (val nextState = state.processState(ch)) {
            is MulParseState.Finished -> {
                totalSum += nextState.result
                state = MulParseState.ExpectM
            }
            else -> state = nextState
        }

    return totalSum
}

fun parseDoMulSum(str: String): Long {
    var totalSum = 0L
    var mulState: MulParseState = MulParseState.ExpectM
    var doState: DoDontParseState = DoDontParseState.ExpectD
    var mulEnabled = true

    for (ch in str) {
        when (val nextDoState = doState.processState(ch)) {
            is DoDontParseState.FinishedDo -> {
                mulEnabled = true
                doState = DoDontParseState.ExpectD
            }
            is DoDontParseState.FinishedDont -> {
                mulEnabled = false
                doState = DoDontParseState.ExpectD
            }
            else -> doState = nextDoState
        }

        when (val nextMulState = mulState.processState(ch)) {
            is MulParseState.Finished -> {
                if (mulEnabled) totalSum += nextMulState.result
                mulState = MulParseState.ExpectM
            }
            else -> mulState = nextMulState
        }
    }

    return totalSum
}

fun main() {
    val input = lines(Path("src/main/kotlin/y2024/input_day3.txt"))

    val totalRegularSum = input.sumOf { parseMulSum(it) }
    val totalDoSum = parseDoMulSum(input.joinToString(""))
    println("Total sum of valid mul statements is $totalRegularSum")
    println("Total sum of enabled mul statements is $totalDoSum")
}