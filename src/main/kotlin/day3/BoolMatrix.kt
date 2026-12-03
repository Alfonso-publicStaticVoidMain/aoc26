package day3

import kotlin.math.min
import kotlin.math.max

class BoolMatrix(val data: Array<BooleanArray> = arrayOf()) {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw RuntimeException("This matrix contains no data")
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw RuntimeException("This matrix contains no data")

    init {
        for (i in rowIndices)
            require(data[i].size == cols) { "Row $i has size ${data[i].size}, when $cols was expected." }
    }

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

    companion object {
        fun zeros(rows: Int, cols: Int): BoolMatrix =
            BoolMatrix(Array(rows) { BooleanArray(cols) { false } })

        fun ones(rows: Int, cols: Int): BoolMatrix =
            BoolMatrix(Array(rows) { BooleanArray(cols) { true } })

        fun diagonal(side: Int): BoolMatrix =
            BoolMatrix(Array(side) { row -> BooleanArray(side) { col -> row == col } })

        fun fromStrings(strings: List<String>, trueChar: Char = '#', falseChar: Char = '.'): BoolMatrix {
            val rows = strings.size
            val cols = strings.firstOrNull()?.length ?: throw RuntimeException("The string list contains no data.")

            val dataArray = Array(rows) { BooleanArray(cols) }

            for (row in strings.indices)
                for (col in (0 until cols))
                    dataArray[row][col] = when (strings[row][col]) {
                        trueChar -> true
                        falseChar -> false
                        else -> throw RuntimeException("Unknown character ${strings[row][col]}")
                    }

            return BoolMatrix(dataArray)
        }
    }

}