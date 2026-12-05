package day5

sealed interface MWButton {

    fun pressClamped(current: String, clamp: Int): String =
        press(current).let { if (it.length > clamp) current else it }

    fun press(current: String): String

    /** Appends the number to the current. Matches `[n]` */
    data class N(val number: Int) : MWButton {
        override fun press(current: String): String = current + number
        override fun toString(): String = "[$number]"
    }

    /** Multiples by the number. Matches `[*n]` */
    data class Star(val number: Int) : MWButton {
        override fun press(current: String): String = (current.toFancyInt() * number).toFancyStr()
        override fun toString(): String = "[*$number]"
    }

    /** Divides (rounds down) by the number. Matches `[/n]` */
    data class Slash(val number: Int) : MWButton {
        override fun press(current: String): String = (current.toFancyInt() / number).toFancyStr()
        override fun toString(): String = "[/$number]"
    }

    /** Replaces each appearance of a with b. Marches `[a->b]` */
    data class Arrow(val a: String, val b: String) : MWButton {
        override fun press(current: String): String = if (current == "" && a == "0") b else current.replace(a, b)
        override fun toString(): String = "[$a->$b]"
    }

    /** Changes to octal representation. Matches `[oct]` */
    data object Octal : MWButton {
        override fun press(current: String): String = current.toFancyInt().toString(8).let { if (it == "0") "" else it }
        override fun toString(): String = "[oct]"
    }

    /** Deletes the last character. Matches `[bksp]`*/
    data object BKSP : MWButton {
        override fun press(current: String): String = current.dropLast(1)
        override fun toString(): String = "[bksp]"
    }

    companion object {
        fun fromString(str: String): MWButton? =
            when {
                !str.startsWith('[') || !str.endsWith(']') -> null
                str.startsWith("[*") -> Star(str.substring(2, str.length - 1).toIntOrNull() ?: return null)
                str.startsWith("[/") -> Slash(str.substring(2, str.length - 1).toIntOrNull() ?: return null)
                str.contains("->") -> str.substring(1, str.length - 1) // eliminates bounding '[' and ']'
                    .split("->")
                    .also { if (it.size != 2) return null }
                    .let { Arrow(it[0], it[1]) }
                str == "[oct]" -> Octal
                str == "[bksp]" -> BKSP
                else -> str.substring(1, str.length - 1).toIntOrNull()?.let { N(it) }
            }
    }

}

fun Int.toFancyStr(): String = when (this) {
    0 -> ""
    else -> toString()
}

fun String.toFancyInt(): Int = when (this) {
    "" -> 0
    else -> toInt()
}

fun Iterable<MWButton>.execute(initialState: String = "", clamp: Int? = null): Int =
    if (clamp == null) fold(initialState) { acc, button -> button.press(acc) }.toFancyInt()
    else fold(initialState) { acc, button -> button.pressClamped(acc, 4) }.toFancyInt()
