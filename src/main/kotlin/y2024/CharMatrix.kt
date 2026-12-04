package y2024

import kotlin.math.max
import kotlin.math.min

class CharMatrix private constructor(private val data: Array<CharArray>) : Iterable<Char> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    operator fun get(row: Int, col: Int): Char = data[row][col]
    operator fun get(row: Int): CharArray = data[row]
    fun getOrNull(row: Int, col: Int): Char? = data.getOrNull(row)?.getOrNull(col)
    fun getOrElse(row: Int, col: Int, fallback: Char): Char = data.getOrNull(row)?.getOrNull(col) ?: fallback

    fun row(n: Int): CharArray = data[n]
    fun col(n: Int): CharArray = CharArray(rows) { this[it, n] }

    fun getDiagonal(n: Int = 0): CharArray {
        val startRow = max(0, -n)
        val startCol = max(0, n)
        val diagSize = max(0, min(rows - startRow, cols - startCol))

        val diagArray = CharArray(diagSize)
        var step = 0
        while (step < diagSize) {
            diagArray[step] = this[startRow + step, startCol + step]
            step += 1
        }
        return diagArray
    }

    fun findXmas(): Int {
        var xmasCount = 0
        for (n in 0..max(rows, cols)) {
            val diagonal = getDiagonal(n).contentToString()
            val row = row(n).contentToString()
            val col = col(n).contentToString()

            if (diagonal.contains("xmas")) ++xmasCount
        }

        // TODO
        return xmasCount
    }

    override fun iterator(): CharIterator = object : CharIterator() {
        private var row = 0
        private var col = 0

        override fun hasNext(): Boolean = row < rows && col < cols

        override fun nextChar(): Char {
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
        fun fromArray(data: Array<CharArray>, copy: Boolean = false): CharMatrix {
            val cols = data.firstOrNull()?.size ?: throw IllegalArgumentException("No data was given")

            for (i in data.indices)
                require(data[i].size == cols) { "Row $i has size ${data[i].size}, when $cols was expected." }

            return if (copy) CharMatrix(Array(data.size) { row -> CharArray(cols) { col -> data[row][col] } })
            else CharMatrix(data)
        }

        fun fromStrings(strings: List<String>): CharMatrix {
            val cols = strings.firstOrNull()?.length ?: throw IllegalArgumentException("The string list contains no data.")

            for (i in strings.indices)
                require(strings[i].length == cols) { "Row $i has size ${strings[i].length}, when $cols was expected." }

            val dataArray = Array(strings.size) { CharArray(cols) }

            for (row in strings.indices)
                for (col in (0 until cols))
                    dataArray[row][col] = strings[row][col]

            return CharMatrix(dataArray)
        }
    }
}