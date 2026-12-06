package day2

import kotlin.math.max

/** Class representing one of six colors: Red, Orange, Yellow, Green, Blue and Violet. */
sealed class Color(val index: Int) {
    /** Yields the next color in sequence. */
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
        /** List of all implemented Colors. */
        val ALL: List<Color> = listOf(Red, Orange, Yellow, Green, Blue, Violet)

        /** Number of implemented Colors. It equals ALL.size. */
        val numberOfColors: Int = ALL.size

        /** Parses a String into a nullable Color. It only checks the first character in lowercase. */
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

        /** Parses a Char into a nullable Color. Valid chars are r o y g b v, everything else will yield null. */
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

        /** Calculates the circular forward distance between two colors. */
        fun distance(c1: Color, c2: Color): Int {
            if (c1 === c2) return numberOfColors

            val indexC1 = c1.index
            val indexC2 = c2.index

            return if (indexC2 > indexC1) indexC2 - indexC1 else indexC2 - indexC1 + numberOfColors
        }
    }

}

/** Converts each Char in the String into a nullable Color. */
fun String.toColorList(): List<Color?> = toList().map { Color.fromChar(it) }

/** Two nullable Colors are equal if either is null, or if they are equal. */
fun Color?.equalTo(other: Color?): Boolean = this == null || other == null || this === other

/** A list of nullable Colors is equal to another if each of their elements on each position is equal. */
fun List<Color?>.equalTo(other: List<Color?>): Boolean = size == other.size && indices.all { this[it].equalTo(other[it]) }

/**
 * Combines two Lists of nullable Colors by matching colors in the same position, keeping the one that is non-null,
 * either if they're equal, or short-circuiting by returning null if they're different.
 */
fun List<Color?>.combineWith(other: List<Color?>): List<Color?>? =
    when {
        isEmpty() -> other
        other.isEmpty() -> this
        else -> List(max(size, other.size)) {
            val thisColor = getOrNull(it)
            val otherColor = other.getOrNull(it)

            if (thisColor != null && otherColor != null) {
                if (thisColor === otherColor) thisColor
                else return null
            }
            else thisColor ?: otherColor
        }
    }

fun main() {
    listOf<Color?>(null, Color.Red, Color.Red).combineWith(listOf<Color?>(null))
}
