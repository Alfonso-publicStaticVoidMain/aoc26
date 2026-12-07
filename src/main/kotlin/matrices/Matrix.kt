package matrices

import kotlin.math.max
import kotlin.math.min

class Matrix<T : Any> private constructor(private val data: Array<Array<T>>) : Iterable<T> {
    val rows: Int = data.size
    val cols: Int = data.firstOrNull()?.size ?: throw IllegalArgumentException("This matrix contains no data")
    val shape: Pair<Int, Int> = rows to cols
    val rowIndices: IntRange = data.indices
    val colIndices: IntRange = data.firstOrNull()?.indices ?: throw IllegalArgumentException("This matrix contains no data")

    operator fun get(row: Int, col: Int): T = data[row][col]
    operator fun get(row: Int): Array<T> = data[row]
    operator fun get(rowCol: Pair<Int, Int>): T = data[rowCol.first][rowCol.second]
    fun getOrNull(row: Int, col: Int): T? = data.getOrNull(row)?.getOrNull(col)
    fun getOrElse(row: Int, col: Int, fallback: T): T = data.getOrNull(row)?.getOrNull(col) ?: fallback

    fun indexOf(item: T): Pair<Int, Int>? {
        for (row in rowIndices) for (col in colIndices) if (this[row, col] == item) return row to col
        return null
    }

    fun row(n: Int): Array<T> = data[n]
    fun col(n: Int): Array<T> = allocateArray(rows) { this[it, n] }

    operator fun contains(element: T): Boolean {
        for (item in this) if (element == item) return true
        return false
    }

    fun count(predicate: (T) -> Boolean): Int {
        var total = 0
        for (item in this) if (predicate(item)) total += 1
        return total
    }

    fun isSquare(): Boolean = rows == cols

    fun isSymmetric(): Boolean {
        if (!isSquare()) return false
        for (row in rowIndices) {
            for (col in (row + 1) until cols) {
                if (this[row, col] != this[col, row]) return false
            }
        }
        return true
    }

    fun flatten(): Array<T> = allocateArray(rows * cols) { this[it / cols, it % cols] }

    fun reshape(newRows: Int, newCols: Int): Matrix<T> {
        require(newRows > 0) { "newRows must be positive, was $newRows" }
        require(newCols > 0) { "newCols must be positive, was $newCols" }
        require(newRows * newCols == rows * cols) {
            "Cannot reshape matrix of shape ${this.shape} into ($newRows, $newCols)"
        }

        return fromArraySkipValidation(
            allocateMatrixArray(newRows, newCols) { row, col ->
                val linearIndex = row * newCols + col
                this[linearIndex / cols, linearIndex % cols]
            }
        )
    }

    fun getDiagonal(n: Int = 0): Array<T> {
        val startRow = max(0, -n)
        val startCol = max(0, n)
        val diagSize = max(0, min(rows - startRow, cols - startCol))

        return allocateArray(diagSize) { step -> this[startRow + step, startCol + step] }
    }

    fun transpose(): Matrix<T> =
        fromArraySkipValidation(allocateMatrixArray(cols, rows) { col, row -> this[row, col] })

    fun mirrorHorizontally(): Matrix<T> =
        fromArraySkipValidation(allocateMatrixArray(rows, cols) { row, col -> this[row, cols - 1 - col] })

    fun mirrorVertically(): Matrix<T> =
        fromArraySkipValidation(allocateMatrixArray(rows, cols) { row, col -> this[rows - 1 - row, col] })

    fun rotate90Clockwise(): Matrix<T> =
        fromArraySkipValidation(allocateMatrixArray(cols, rows) { row, col -> this[rows - 1 - row, col] })

    fun rotate90CounterClockwise(): Matrix<T> =
        fromArraySkipValidation(allocateMatrixArray(cols, rows) { row, col -> this[row, cols - 1 - col] })

    inline fun all(predicate: (T) -> Boolean): Boolean {
        for (value in this) if (!predicate(value)) return false
        return true
    }

    inline fun any(predicate: (T) -> Boolean): Boolean {
        for (value in this) if (predicate(value)) return true
        return false
    }

    inline fun none(predicate: (T) -> Boolean): Boolean {
        for (value in this) if (predicate(value)) return false
        return true
    }

    inline fun <R : Any> map(crossinline f: (T) -> R): Matrix<R> =
        fromArraySkipValidation(allocateMatrixArray(rows, cols) { row, col -> f(this[row, col]) })

    inline fun <R : Any> mapIndexed(crossinline f: (item: T, row: Int, col: Int) -> R): Matrix<R> =
        fromArraySkipValidation(allocateMatrixArray(rows, cols) { row, col -> f(this[row, col], row, col) })

    inline fun mapToBool(predicate: (T) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col]) } })

    inline fun mapIndexedToBool(predicate: (item: T, row: Int, col: Int) -> Boolean): BoolMatrix =
        BoolMatrix.fromArraySkipValidation(Array(rows) { row -> BooleanArray(cols) { col -> predicate(this[row, col], row, col) } })

    inline fun mapToInt(transform: (T) -> Int): IntMatrix =
        IntMatrix.fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> transform(this[row, col]) } })

    inline fun mapIndexedToInt(transform: (item: T, row: Int, col: Int) -> Int): IntMatrix =
        IntMatrix.fromArraySkipValidation(Array(rows) { row -> IntArray(cols) { col -> transform(this[row, col], row, col) } })

    inline fun mapToChar(transform: (T) -> Char): CharMatrix =
        CharMatrix.fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> transform(this[row, col]) } })

    inline fun mapIndexedToChar(transform: (item: T, row: Int, col: Int) -> Char): CharMatrix =
        CharMatrix.fromArraySkipValidation(Array(rows) { row -> CharArray(cols) { col -> transform(this[row, col], row, col) } })

    fun rows(): Iterable<Array<T>> = Iterable { data.iterator() }

    fun cols(): Iterable<Array<T>> = Iterable {
        object : Iterator<Array<T>> {
            private var currentCol = 0

            override fun hasNext(): Boolean = currentCol < cols

            override fun next(): Array<T> {
                if (!hasNext()) throw NoSuchElementException()
                return col(currentCol++)
            }
        }
    }

    override fun iterator(): Iterator<T> = object : Iterator<T> {
        private var row = 0
        private var col = 0

        override fun hasNext(): Boolean = row < rows && col < cols

        override fun next(): T {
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
        @Suppress("UNCHECKED_CAST")
        @PublishedApi
        internal fun <T> allocateArray(size: Int, init: (Int) -> T): Array<T> {
            val result = arrayOfNulls<Any>(size)
            for (index in 0 until size) result[index] = init(index)
            return result as Array<T>
        }

        @PublishedApi
        internal fun <T> allocateMatrixArray(rows: Int, cols: Int, init: (row: Int, col: Int) -> T): Array<Array<T>> =
            allocateArray(rows) { row -> allocateArray(cols) { col -> init(row, col) } }

        fun <T : Any> full(rows: Int, cols: Int, value: T): Matrix<T> {
            require(rows > 0) { "rows must be positive, was $rows" }
            require(cols > 0) { "cols must be positive, was $cols" }
            return Matrix(allocateMatrixArray(rows, cols) { _, _ -> value })
        }

        fun <T : Any> fromArray(data: Array<Array<T>>, copy: Boolean = false): Matrix<T> {
            val cols = data.firstOrNull()?.size ?: throw IllegalArgumentException("No data was given")

            for (rowIndex in data.indices) {
                require(data[rowIndex].size == cols) {
                    "Row $rowIndex has size ${data[rowIndex].size}, when $cols was expected."
                }
            }

            return if (copy) Matrix(allocateMatrixArray(data.size, cols) { row, col -> data[row][col] })
            else Matrix(data)
        }

        @PublishedApi
        internal fun <T : Any> fromArraySkipValidation(data: Array<Array<T>>): Matrix<T> = Matrix(data)
    }
}