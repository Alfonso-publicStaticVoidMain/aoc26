package day3

import kotlin.math.min
import kotlin.math.max

class BoolMatrix private constructor(val data: Array<BooleanArray> = arrayOf()) : Iterable<Boolean> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    fun countSquares(countDiagonal: Boolean = false): Int {
        val maxSquareSide: Int = min(rows, cols)
        var squareCount = 0
        for (r in rowIndices) for (c in colIndices)
            if (data[r][c]) {
                for (side in (1 until maxSquareSide - max(r, c)))
                    if (data[r + side][c] && data[r][c + side] && data[r + side][c + side])
                        ++squareCount

                if (countDiagonal)
                    for (x in (1 until maxSquareSide - r)) for (y in (1 until maxSquareSide - c))
                        if (
                            (data.getOrNull(r + x)?.getOrNull(c + y) ?: false) &&
                            (data.getOrNull(r - y)?.getOrNull(c + x) ?: false) &&
                            (data.getOrNull(r + x - y)?.getOrNull(c + x + y) ?: false)
                        ) ++squareCount
            }

        return squareCount
    }

    fun rows(): Iterable<BooleanArray> = Iterable { data.iterator() }

    override fun iterator(): BooleanIterator = object : BooleanIterator() {
        private var row = 0
        private var col = 0

        override fun hasNext(): Boolean = row < rows && col < cols

        override fun nextBoolean(): Boolean {
            if (!hasNext()) throw NoSuchElementException()
            val value = data[row][col]
            col += 1
            if (col == cols) {
                col = 0
                row += 1
            }
            return value
        }
    }

    companion object {
        fun zeros(rows: Int, cols: Int): BoolMatrix =
            BoolMatrix(Array(rows) { BooleanArray(cols) { false } })

        fun ones(rows: Int, cols: Int): BoolMatrix =
            BoolMatrix(Array(rows) { BooleanArray(cols) { true } })

        fun diagonal(side: Int): BoolMatrix =
            BoolMatrix(Array(side) { row -> BooleanArray(side) { col -> row == col } })

        fun fromArray(data: Array<BooleanArray>, copy: Boolean = false): BoolMatrix {
            val cols = data.firstOrNull()?.size ?: throw IllegalArgumentException("No data was given")

            for (i in data.indices)
                require(data[i].size == cols) { "Row $i has size ${data[i].size}, when $cols was expected." }

            return if (copy) BoolMatrix(Array(data.size) { row -> BooleanArray(cols) { col -> data[row][col] } })
            else BoolMatrix(data)
        }

        fun fromStrings(strings: List<String>, trueChar: Char = '#', falseChar: Char = '.'): BoolMatrix {
            val rows = strings.size
            val cols = strings.firstOrNull()?.length ?: throw IllegalArgumentException("The string list contains no data.")

            for (i in strings.indices)
                require(strings[i].length == cols) { "Row $i has size ${strings[i].length}, when $cols was expected." }

            val dataArray = Array(rows) { BooleanArray(cols) }

            for (row in strings.indices)
                for (col in (0 until cols))
                    dataArray[row][col] = when (strings[row][col]) {
                        trueChar -> true
                        falseChar -> false
                        else -> throw IllegalArgumentException("Unknown character ${strings[row][col]}, it doesn't match $trueChar (true) or $falseChar (false)")
                    }

            return BoolMatrix(dataArray)
        }
    }

}