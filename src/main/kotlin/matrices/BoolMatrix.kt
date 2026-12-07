package matrices

import kotlin.math.min
import kotlin.math.max

class BoolMatrix internal constructor(private val data: Array<BooleanArray> = arrayOf()) : Iterable<Boolean> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val shape: Pair<Int, Int> = rows to cols
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    operator fun get(row: Int, col: Int): Boolean = data[row][col]
    operator fun get(row: Int): BooleanArray = data[row]
    operator fun get(rowCol: Pair<Int, Int>): Boolean = data[rowCol.first][rowCol.second]
    fun getOrNull(row: Int, col: Int): Boolean? = data.getOrNull(row)?.getOrNull(col)
    fun getOrElse(row: Int, col: Int, fallback: Boolean): Boolean = data.getOrNull(row)?.getOrNull(col) ?: fallback

    fun row(n: Int): BooleanArray = data[n]
    fun col(n: Int): BooleanArray = BooleanArray(rows) { this[it, n] }

    operator fun contains(bool: Boolean): Boolean {
        for (i in this) if (bool == i) return true
        return false
    }

    fun isSquare(): Boolean = rows == cols
    fun isSymmetric(): Boolean {
        if (!isSquare()) return false
        for (row in rowIndices) for (col in colIndices) if (this[row, col] != this[col, row]) return false
        return true
    }

    fun flatten(): BooleanArray = BooleanArray(rows * cols) { this[it / rows, it % cols] }

    fun reshape(newRows: Int, newCols: Int): BoolMatrix {
        require(newRows > 0) { "newRows must be positive, was $newRows" }
        require(newCols > 0) { "newCols must be positive, was $newCols" }
        require(newRows * newCols == rows * cols) {
            "Cannot reshape matrix of shape ${this.shape} into ($newRows, $newCols)"
        }

        return fromArraySkipValidation(
            Array(newRows) { row ->
                BooleanArray(newCols) { col ->
                    val linIdx = row * newCols + col
                    this[linIdx / cols, linIdx % cols]
                }
            }
        )
    }

    fun getDiagonal(n: Int = 0): BooleanArray {
        val startRow = max(0, -n)
        val startCol = max(0, n)
        val diagSize = max(0, min(rows - startRow, cols - startCol))

        val diagArray = BooleanArray(diagSize)
        var step = 0
        while (step < diagSize) {
            diagArray[step] = this[startRow + step, startCol + step]
            step += 1
        }
        return diagArray
    }

    fun transpose(): BoolMatrix =
        BoolMatrix(Array(cols) { col -> BooleanArray(rows) { row -> this[row, col] } })

    fun mirrorHorizontally(): BoolMatrix =
        BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> this[row, cols - 1 - col] } })

    fun mirrorVertically(): BoolMatrix =
        BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> this[rows - 1 - row, col] } })

    fun rotate90Clockwise(): BoolMatrix =
        BoolMatrix(Array(cols) { col -> BooleanArray(rows) { row -> this[rows - 1 - row, col] } })

    fun rotate90CounterClockwise(): BoolMatrix =
        BoolMatrix(Array(cols) { col -> BooleanArray(rows) { row -> this[row, cols - 1 - col] } })

    fun all(): Boolean {
        for (bool in this) if (!bool) return false
        return true
    }

    fun any(): Boolean {
        for (bool in this) if (bool) return true
        return false
    }

    fun none(): Boolean {
        for (bool in this) if (bool) return false
        return true
    }

    operator fun not(): BoolMatrix =
        BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> !this[row, col] } })

    infix fun and(other: BoolMatrix): BoolMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> this[row, col] && other[row, col] } })

    infix fun or(other: BoolMatrix): BoolMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> this[row, col] || other[row, col] } })

    infix fun xor(other: BoolMatrix): BoolMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else BoolMatrix(Array(rows) { row -> BooleanArray(cols) { col -> this[row, col] != other[row, col] } })

    fun asIntMatrix(trueInt: Int = 1, falseInt: Int = 0): IntMatrix = IntMatrix.fromArraySkipValidation(
        Array(rows) { row -> IntArray(cols) { col -> if (this[row, col]) trueInt else falseInt } }
    )

    fun asCharMatrix(trueChar: Char, falseChar: Char) = CharMatrix.fromArraySkipValidation(
        Array(rows) { row -> CharArray(cols) { col -> if (this[row, col]) trueChar else falseChar } }
    )

    fun countTrue(): Int = count { it }
    fun countFalse(): Int = count { !it }

    fun countSquares(countRotatedSquares: Boolean = false): Int {
        val maxSquareSide: Int = min(rows, cols)
        var squareCount = 0
        for (r in rowIndices) for (c in colIndices)
            if (this[r, c]) {
                for (side in (1 until maxSquareSide - max(r, c)))
                    if (this[r + side, c] && this[r, c + side] && this[r + side, c + side])
                        ++squareCount

                if (countRotatedSquares)
                    for (x in (1 until maxSquareSide - r)) for (y in (1 until maxSquareSide - c - x))
                        if (
                            getOrElse(r + x, c + y, false) && // Right
                            getOrElse(r - y, c + x, false) && // Left
                            getOrElse(r + x - y, c + x + y, false) // Bottom
                        ) ++squareCount
            }

        return squareCount
    }

    fun rows(): Iterable<BooleanArray> = Iterable { data.iterator() }

    fun cols(): Iterable<BooleanArray> = Iterable {
        object : Iterator<BooleanArray> {
            private var currentCol = 0

            override fun hasNext(): Boolean = currentCol < cols

            override fun next(): BooleanArray {
                if (!hasNext()) throw NoSuchElementException()
                return col(currentCol++)
            }
        }
    }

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

        @PublishedApi
        internal fun fromArraySkipValidation(data: Array<BooleanArray>): BoolMatrix = BoolMatrix(data)

        fun fromStrings(strings: List<String>, trueChar: Char = '#', falseChar: Char = '.'): BoolMatrix {
            val cols = strings.firstOrNull()?.length ?: throw IllegalArgumentException("The string list contains no data.")

            for (i in strings.indices)
                require(strings[i].length == cols) { "Row $i has size ${strings[i].length}, when $cols was expected." }

            val dataArray = Array(strings.size) { BooleanArray(cols) }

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