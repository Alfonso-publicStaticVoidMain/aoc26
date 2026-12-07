package matrices

import kotlin.math.max
import kotlin.math.min

class CharMatrix private constructor(private val data: Array<CharArray>) : Iterable<Char> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val shape: Pair<Int, Int> = rows to cols
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    operator fun get(row: Int, col: Int): Char = data[row][col]
    operator fun get(row: Int): CharArray = data[row]
    operator fun get(rowCol: Pair<Int, Int>): Char = data[rowCol.first][rowCol.second]
    fun getOrNull(row: Int, col: Int): Char? = data.getOrNull(row)?.getOrNull(col)
    fun getOrElse(row: Int, col: Int, fallback: Char): Char = data.getOrNull(row)?.getOrNull(col) ?: fallback

    fun indexOf(ch: Char): Pair<Int, Int>? {
        for (row in rowIndices) for (col in colIndices) if (this[row, col] == ch) return row to col
        return null
    }

    fun row(n: Int): CharArray = data[n]
    fun col(n: Int): CharArray = CharArray(rows) { this[it, n] }

    fun contains(ch: Char): Boolean {
        for (i in this) if (ch == i) return true
        return false
    }

    fun count(predicate: (Char) -> Boolean): Int {
        var count = 0
        for (i in this) if (predicate(i)) ++count
        return count
    }

    fun isSquare(): Boolean = rows == cols
    fun isSymmetric(): Boolean {
        if (!isSquare()) return false
        for (row in rowIndices) for (col in colIndices) if (this[row, col] != this[col, row]) return false
        return true
    }

    fun flatten(): CharArray = CharArray(rows * cols) { this[it / rows, it % cols] }

    fun reshape(newRows: Int, newCols: Int): CharMatrix {
        require(newRows > 0) { "newRows must be positive, was $newRows" }
        require(newCols > 0) { "newCols must be positive, was $newCols" }
        require(newRows * newCols == rows * cols) {
            "Cannot reshape matrix of shape ${this.shape} into ($newRows, $newCols)"
        }

        return fromArraySkipValidation(
            Array(newRows) { row ->
                CharArray(newCols) { col ->
                    val linIdx = row * newCols + col
                    this[linIdx / cols, linIdx % cols]
                }
            }
        )
    }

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

    fun transpose(): CharMatrix = CharMatrix(Array(cols) { col -> CharArray(rows) { row -> this[row, col] } })

    fun mirrorHorizontally(): CharMatrix = CharMatrix(Array(rows) { row -> CharArray(cols) { col -> this[row, cols - 1 - col] } })
    fun mirrorVertically(): CharMatrix = CharMatrix(Array(rows) { row -> CharArray(cols) { col -> this[rows - 1 - row, col] } })

    fun rotate90Clockwise(): CharMatrix = CharMatrix(Array(cols) { col -> CharArray(rows) { row -> this[rows - 1 - row, col] } })
    fun rotate90CounterClockwise(): CharMatrix = CharMatrix(Array(cols) { col -> CharArray(rows) { row -> this[row, cols - 1 - col] } })

    inline fun all(predicate: (Char) -> Boolean): Boolean {
        for (ch in this) if (!predicate(ch)) return false
        return true
    }

    inline fun any(predicate: (Char) -> Boolean): Boolean {
        for (ch in this) if (predicate(ch)) return true
        return false
    }

    inline fun none(predicate: (Char) -> Boolean): Boolean {
        for (ch in this) if (predicate(ch)) return false
        return true
    }

    inline fun mapToBool(predicate: (Char) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col]) } })

    inline fun mapIndexedToBool(predicate: (item: Char, row: Int, col: Int) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col], row, col) } })

    inline fun mapToInt(f: (Char) -> Int): IntMatrix =
        IntMatrix.fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> f(this[row, col]) } })

    inline fun mapIndexedToInt(f: (item: Char, row: Int, col: Int) -> Int): IntMatrix =
        IntMatrix.fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> f(this[row, col], row, col) } })

    inline fun mapToChar(f: (Char) -> Char): CharMatrix =
        fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> f(this[row, col]) } })

    inline fun mapIndexedToChar(f: (item: Char, row: Int, col: Int) -> Char): CharMatrix =
        fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> f(this[row, col], row, col) } })

    fun toUppercase(): CharMatrix =
        CharMatrix(Array(rows) { row -> CharArray(cols) { col -> this[row, col].uppercaseChar() } })

    fun toLowercase(): CharMatrix =
        CharMatrix(Array(rows) { row -> CharArray(cols) { col -> this[row, col].lowercaseChar() } })

    fun rows(): Iterable<CharArray> = Iterable { data.iterator() }

    fun cols(): Iterable<CharArray> = Iterable {
        object : Iterator<CharArray> {
            private var currentCol = 0

            override fun hasNext(): Boolean = currentCol < cols

            override fun next(): CharArray {
                if (!hasNext()) throw NoSuchElementException()
                return col(currentCol++)
            }
        }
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

        @PublishedApi
        internal fun fromArraySkipValidation(data: Array<CharArray>): CharMatrix = CharMatrix(data)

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