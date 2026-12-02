package day2

sealed class Color(val index: Int) {
    abstract fun next(): Color

    object Red : Color(0) {
        override fun toString(): String = "Red"
        override fun next(): Color = Orange
    }

    object Orange : Color(1) {
        override fun toString(): String = "Orange"
        override fun next(): Color = Yellow
    }

    object Yellow : Color(2) {
        override fun toString(): String = "Yellow"
        override fun next(): Color = Green
    }

    object Green : Color(3) {
        override fun toString(): String = "Green"
        override fun next(): Color = Blue
    }

    object Blue : Color(4) {
        override fun toString(): String = "Blue"
        override fun next(): Color = Violet
    }

    object Violet : Color(5) {
        override fun toString(): String = "Violet"
        override fun next(): Color = Red
    }

    companion object {
        val ALL: List<Color> = listOf(Red, Orange, Yellow, Green, Blue, Violet)
        val numberOfColors: Int = ALL.size

        fun fromString(str: String): Color? =
            if (str.isEmpty()) null
            else when (str.first().lowercase()) {
                "r" -> Red
                "o" -> Orange
                "y" -> Yellow
                "g" -> Green
                "b" -> Blue
                "v" -> Violet
                else -> null
            }

        fun fromChar(ch: Char): Color? =
            when (ch) {
                'r' -> Red
                'o' -> Orange
                'y' -> Yellow
                'g' -> Green
                'b' -> Blue
                'v' -> Violet
                else -> null
            }

        fun distance(c1: Color, c2: Color): Int {
            if (c1 === c2) return numberOfColors

            val indexC1 = c1.index
            val indexC2 = c2.index

            return if (indexC2 > indexC1) indexC2 - indexC1 else indexC2 - indexC1 + numberOfColors
        }
    }

    fun distanceTo(other: Color): Int = distance(this, other)

}
