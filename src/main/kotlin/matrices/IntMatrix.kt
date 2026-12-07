package matrices

import kotlin.math.min
import kotlin.math.max

class IntMatrix private constructor(private val data: Array<IntArray>) : Iterable<Int> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val shape: Pair<Int, Int> = rows to cols
    val rowIndices = data.indices
    val colIndices = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    operator fun get(row: Int, col: Int): Int = data[row][col]
    operator fun get(row: Int): IntArray = data[row]
    operator fun get(rowCol: Pair<Int, Int>): Int = data[rowCol.first][rowCol.second]
    fun getOrNull(row: Int, col: Int): Int? = data.getOrNull(row)?.getOrNull(col)
    fun getOrElse(row: Int, col: Int, fallback: Int): Int = data.getOrNull(row)?.getOrNull(col) ?: fallback

    fun indexOf(n: Int): Pair<Int, Int>? {
        for (row in rowIndices) for (col in colIndices) if (this[row, col] == n) return row to col
        return null
    }

    fun row(n: Int): IntArray = data[n]
    fun col(n: Int): IntArray = IntArray(rows) { this[it, n] }

    operator fun contains(n: Int): Boolean {
        for (i in this) if (n == i) return true
        return false
    }

    fun count(predicate: (Int) -> Boolean): Int {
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

    fun flatten(): IntArray = IntArray(rows * cols) { this[it / rows, it % cols] }

    fun reshape(newRows: Int, newCols: Int): IntMatrix {
        require(newRows > 0) { "newRows must be positive, was $newRows" }
        require(newCols > 0) { "newCols must be positive, was $newCols" }
        require(newRows * newCols == rows * cols) {
            "Cannot reshape matrix of shape ${this.shape} into ($newRows, $newCols)"
        }

        return fromArraySkipValidation(
            Array(newRows) { row ->
                IntArray(newCols) { col ->
                    val linIdx = row * newCols + col
                    this[linIdx / cols, linIdx % cols]
                }
            }
        )
    }

    fun getDiagonal(n: Int = 0): IntArray {
        val startRow = max(0, -n)
        val startCol = max(0, n)
        val diagSize = max(0, min(rows - startRow, cols - startCol))

        val diagArray = IntArray(diagSize)
        var step = 0
        while (step < diagSize) {
            diagArray[step] = this[startRow + step, startCol + step]
            step += 1
        }
        return diagArray
    }

    fun transpose(): IntMatrix = IntMatrix(Array(cols) { col -> IntArray(rows) { row -> this[row, col] } })

    fun mirrorHorizontally(): IntMatrix = IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, cols - 1 - col] } })
    fun mirrorVertically(): IntMatrix = IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[rows - 1 - row, col] } })

    fun rotate90Clockwise(): IntMatrix = IntMatrix(Array(cols) { col -> IntArray(rows) { row -> this[rows - 1 - row, col] } })
    fun rotate90CounterClockwise(): IntMatrix = IntMatrix(Array(cols) { col -> IntArray(rows) { row -> this[row, cols - 1 - col] } })

    inline fun all(predicate: (Int) -> Boolean): Boolean {
        for (value in this) if (!predicate(value)) return false
        return true
    }

    inline fun any(predicate: (Int) -> Boolean): Boolean {
        for (value in this) if (predicate(value)) return true
        return false
    }

    inline fun none(predicate: (Int) -> Boolean): Boolean {
        for (value in this) if (predicate(value)) return false
        return true
    }

    inline fun mapToBool(predicate: (Int) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col]) } })

    inline fun mapIndexedToBool(predicate: (item: Int, row: Int, col: Int) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col], row, col) } })

    inline fun mapToInt(f: (Int) -> Int): IntMatrix =
        fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> f(this[row, col]) } })

    inline fun mapIndexedToInt(f: (item: Int, row: Int, col: Int) -> Int): IntMatrix =
        fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> f(this[row, col], row, col) } })

    inline fun mapToChar(f: (Int) -> Char): CharMatrix =
        CharMatrix.fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> f(this[row, col]) } })

    inline fun mapIndexedToChar(f: (item: Int, row: Int, col: Int) -> Char): CharMatrix =
        CharMatrix.fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> f(this[row, col], row, col) } })

    fun clamp(min: Int? = null, max: Int? = null): IntMatrix =
        when {
            min == null && max == null -> this
            min != null && max != null && min <= max -> throw IllegalArgumentException("min ($min) must not be greater than max ($max)")
            else -> IntMatrix(Array(rows) { row ->
                IntArray(cols) { col ->
                    val value = this[row, col]
                    if (min != null && value < min) min
                    else if (max != null && value > max) max
                    else value
                }
            })
        }

    fun clamp(range: IntRange): IntMatrix = if (range.isEmpty()) this else clamp(range.first, range.last)

    operator fun plus(other: IntMatrix): IntMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] + other[row, col] } })

    operator fun plus(n: Int): IntMatrix =
        IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] + n } })

    operator fun unaryPlus(): IntMatrix = this

    operator fun minus(other: IntMatrix): IntMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] - other[row, col] } })

    operator fun minus(n: Int): IntMatrix =
        IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] - n } })

    operator fun unaryMinus(): IntMatrix =
        IntMatrix(Array(rows) { row -> IntArray(cols) { col -> -this[row, col] } })

    operator fun times(other: IntMatrix): IntMatrix =
        if (rows != other.rows || cols != other.cols) throw IllegalArgumentException("Incompatible shapes ${this.shape} != ${other.shape}")
        else IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] * other[row, col] } })

    operator fun times(n: Int): IntMatrix =
        IntMatrix(Array(rows) { row -> IntArray(cols) { col -> this[row, col] * n } })

    fun matmul(other: IntMatrix): IntMatrix =
        if (cols != other.rows) throw IllegalArgumentException("Incompatible shapes for matmul: ${this.shape} and ${other.shape}")
        else IntMatrix(Array(rows) { row -> IntArray(other.cols) { col ->
            var sum = 0
            for (k in colIndices) sum += this[row, k] * other[k, col]
            sum
        } })

    fun min(): Int {
        var minValue = Int.MAX_VALUE
        for (n in this) if (n < minValue) minValue = n
        return minValue
    }

    fun max(): Int {
        var maxValue = Int.MIN_VALUE
        for (n in this) if (n > maxValue) maxValue = n
        return maxValue
    }

    fun rows(): Iterable<IntArray> = Iterable { data.iterator() }

    fun cols(): Iterable<IntArray> = Iterable {
        object : Iterator<IntArray> {
            private var currentCol = 0

            override fun hasNext(): Boolean = currentCol < cols

            override fun next(): IntArray {
                if (!hasNext()) throw NoSuchElementException()
                return col(currentCol++)
            }
        }
    }

    override fun iterator(): IntIterator = object : IntIterator() {
        private var row = 0
        private var col = 0

        override fun hasNext(): Boolean = row < rows && col < cols

        override fun nextInt(): Int {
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

    fun prettyString(
        separator: String = " ",
        rowPrefix: String = "",
        rowSuffix: String = ""
    ): String {
        if (rows == 0 || cols == 0) return ""

        val colWidths = IntArray(cols) { col ->
            var maxWidth = 1
            for (row in rowIndices) {
                val width = this[row, col].toString().length
                if (width > maxWidth) maxWidth = width
            }
            maxWidth
        }

        return buildString(rows * (cols * 5 + rowPrefix.length + rowSuffix.length + 1)) {
            for (row in rowIndices) {
                if (row > 0) append('\n')
                append(rowPrefix)
                for (col in colIndices) {
                    if (col > 0) append(separator)
                    append(this@IntMatrix[row, col].toString().padStart(colWidths[col]))
                }
                append(rowSuffix)
            }
        }
    }

    companion object {
        fun zeros(rows: Int, cols: Int): IntMatrix =
            IntMatrix(Array(rows) { IntArray(cols) /* { 0 } */ })

        fun ones(rows: Int, cols: Int): IntMatrix =
            IntMatrix(Array(rows) { IntArray(cols) { 1 } })

        fun full(rows: Int, cols: Int, value: Int): IntMatrix =
            IntMatrix(Array(rows) { IntArray(cols) { value } })

        fun diagonal(side: Int, value: Int): IntMatrix =
            IntMatrix(Array(side) { row -> IntArray(side) { col -> if (row == col) value else 0 } })

        fun identity(size: Int): IntMatrix = diagonal(size, 1)

        fun fromArray(data: Array<IntArray>, copy: Boolean = false): IntMatrix {
            val cols = data.firstOrNull()?.size ?: throw IllegalArgumentException("No data was given")

            for (i in data.indices)
                require(data[i].size == cols) { "Row $i has size ${data[i].size}, when $cols was expected." }

            return if (copy) IntMatrix(Array(data.size) { row -> IntArray(cols) { col -> data[row][col] } })
            else IntMatrix(data)
        }

        @PublishedApi
        internal fun fromArraySkipValidation(data: Array<IntArray>): IntMatrix = IntMatrix(data)
    }
}