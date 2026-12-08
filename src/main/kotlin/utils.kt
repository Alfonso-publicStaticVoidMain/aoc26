import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.awaitAll
import java.nio.charset.Charset
import java.nio.file.Files
import java.util.stream.Stream
import kotlin.collections.forEachIndexed
import kotlin.io.path.bufferedReader
import kotlin.io.path.readLines
import kotlin.io.path.Path
import kotlin.math.abs

val ONE_OR_MORE_WHITESPACE_REGEX = Regex("\\s+")

/** Gets a [Stream] containing each line on the given path. */
fun lineStream(path: String, charset: Charset = Charsets.UTF_8): Stream<String> = Files.lines(Path(path), charset)

/** Gets a List containing each line on the given path. */
fun lines(path: String, charset: Charset = Charsets.UTF_8): List<String> = Path(path).readLines(charset)

/** Gets a List containing each character on the given path. */
fun chars(path: String, charset: Charset = Charsets.UTF_8): List<Char> =
    Path(path).bufferedReader(charset).use { reader ->
        buildList {
            var code = reader.read()
            while (code != -1) {
                add(code.toChar())
                code = reader.read()
            }
        }
    }

/**
 * Splits the Collection into equally sized chunks (possibly except the last one), then processes each chunk in parallel
 * using the transform function, and yields a List containing each of the results.
 */
suspend fun <T, R> Collection<T>.mapChunksParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (List<T>) -> R
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        chunked(chunkSize)
            .map { chunk -> async(dispatcher) { transform(chunk) } }
            .awaitAll()
    }
}

/**
 * Splits the list into equally sized chunks (possibly except the last one), then processes each chunk in parallel
 * using the transform function, and yields a list containing each of the results.
 */
suspend fun <T, R> List<T>.mapChunksParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (List<T>) -> R
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        (0 until workerCount)
            .map { worker ->
                async(dispatcher) {
                    val start = worker * chunkSize
                    val end = minOf(start + chunkSize, size)
                    transform(subList(start, end))
                }
            }
            .awaitAll()
    }
}

/** Maps each value in the Collection in parallel. */
suspend fun <T, R> Collection<T>.mapParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (T) -> R
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        chunked(chunkSize)
            .map { chunk ->
                async(dispatcher) {
                    ArrayList<R>(chunk.size).also { for (item in chunk) it.add(transform(item)) }
                }
            }
            .awaitAll()
            .flatten()
    }
}

/** Maps each value in the List in parallel. */
suspend fun <T, R> List<T>.mapParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (T) -> R
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        (0 until workerCount)
            .map { worker ->
                async(dispatcher) {
                    val start = worker * chunkSize
                    val end = minOf(start + chunkSize, size)
                    val slice = subList(start, end)
                    ArrayList<R>(slice.size).also { for (item in slice) it.add(transform(item)) }
                }
            }
            .awaitAll()
            .flatten()
    }
}

/** Maps and then flattens each value in the Collection in parallel. */
suspend fun <T, R> Collection<T>.flatMapParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (T) -> Iterable<R>
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        chunked(chunkSize)
            .map { chunk ->
                async(dispatcher) {
                    ArrayList<R>(chunk.size).also { for (item in chunk) it.addAll(transform(item)) }
                }
            }
            .awaitAll()
            .flatten()
    }
}

/** Maps and then flattens each value in the List in parallel. */
suspend fun <T, R> List<T>.flatMapParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (T) -> Iterable<R>
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (isEmpty()) return emptyList()

    val workerCount = minOf(workers, size)
    val chunkSize = (size + workerCount - 1) / workerCount

    return coroutineScope {
        (0 until workerCount)
            .map { worker ->
                async(dispatcher) {
                    val start = worker * chunkSize
                    val end = minOf(start + chunkSize, size)
                    val slice = subList(start, end)
                    ArrayList<R>(slice.size).also { for (item in slice) it.addAll(transform(item)) }
                }
            }
            .awaitAll()
            .flatten()
    }
}

/** Transforms each pair of consecutive elements in the List using the transform function, in parallel. */
suspend fun <T, R> List<T>.mapConsecutiveParallel(
    workers: Int = Runtime.getRuntime().availableProcessors(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (T, T) -> R
): List<R> {
    require(workers > 0) { "workers must be positive, was $workers" }

    if (size < 2) return emptyList()

    val stepCount = size - 1
    val workerCount = minOf(workers, stepCount)
    val chunkSize = (stepCount + workerCount - 1) / workerCount

    return coroutineScope {
        (0 until workerCount)
            .map { worker ->
                async(dispatcher) {
                    val start = worker * chunkSize
                    val end = minOf(start + chunkSize, stepCount)
                    ArrayList<R>(end - start).also {
                        for (position in start until end)
                            it.add(transform(this@mapConsecutiveParallel[position], this@mapConsecutiveParallel[position + 1]))
                    }
                }
            }
            .awaitAll()
            .flatten()
    }
}

/**
 * Merges all Maps with Int values in this Iterable by reductively applying the combinator function whenever a key is
 * present in multiple of them.
 */
inline fun <T> Iterable<Map<T, Int>>.mergeMapsToInt(
    combinator: (Int, Int) -> Int = { x, y -> x + y }
): Map<T, Int> =
    if (this is Collection && isEmpty()) mapOf()
    else buildMap {
        for (map in this@mergeMapsToInt)
            for ((key, value) in map)
                if (containsKey(key)) put(key, combinator(get(key)!!, value))
                else put(key, value)
    }

/**
 * Merges all Maps with Double values in this Iterable by reductively applying the combinator function whenever a key is
 * present in multiple of them.
 */
inline fun <T> Iterable<Map<T, Double>>.mergeMapsToDouble(
    combinator: (Double, Double) -> Double = { x, y -> x + y }
): Map<T, Double> =
    if (this is Collection && isEmpty()) mapOf()
    else buildMap {
        for (map in this@mergeMapsToDouble)
            for ((key, value) in map)
                if (containsKey(key)) put(key, combinator(get(key)!!, value))
                else put(key, value)
    }

/** Combines two Maps with Int values by applying the combinator function whenever a key is present in both. */
inline fun <T> combineMapsToInt(
    first: Map<T, Int>,
    second: Map<T, Int>,
    combinator: (Int, Int) -> Int = { x, y -> x + y }
): Map<T, Int> =
    buildMap {
        putAll(first)
        for ((key, value) in second)
            if (containsKey(key)) put(key, combinator(get(key)!!, value))
            else put(key, value)
    }

/** Combines two Maps with Double values by applying the combinator function whenever a key is present in both. */
inline fun <T> combineMapToDouble(
    first: Map<T, Double>,
    second: Map<T, Double>,
    combinator: (Double, Double) -> Double = { x, y -> x + y }
): Map<T, Double> =
    buildMap {
        putAll(first)
        for ((key, value) in second)
            if (containsKey(key)) put(key, combinator(get(key)!!, value))
            else put(key, value)
    }

/**
 * Prints the inputs and the expected outputs in the map, plus the actual output obtained when applying the function to
 * the input.
 * @param T Type of the inputs.
 * @param R Type of the outputs.
 */
inline fun <T, R> printInputsOutputs(inputsOutputs: Map<T, R>, f: (T) -> R) {
    inputsOutputs.entries.forEachIndexed { i, (input, expectedOutput) ->
        println("$i:\nInput=$input\nOutput=${f(input)}\nExpected=$expectedOutput\n------------------------------")
    }
}

/** Repeats each element of the receiver List indefinitely and then takes n. */
fun <T> List<T>.repeatAndTake(n: Int): List<T> {
    require(n >= 0) { "Length taken must be non-negative, got $n" }
    if (n == 0) return emptyList()
    require(isNotEmpty()) { "Cannot repeat an empty list indefinitely" }
    return List(n) { this[it % size] }
}

infix operator fun Pair<Int, Int>.plus(other: Pair<Int, Int>): Pair<Int, Int> = Pair(first + other.first, second + other.second)
infix operator fun Pair<Int, Int>.plus(scalar: Int): Pair<Int, Int> = Pair(first + scalar, second + scalar)
infix operator fun Int.plus(vector: Pair<Int, Int>): Pair<Int, Int> = Pair(this + vector.first, this + vector.second)

infix operator fun Pair<Int, Int>.minus(other: Pair<Int, Int>): Pair<Int, Int> = Pair(first - other.first, second - other.second)
infix operator fun Pair<Int, Int>.minus(scalar: Int): Pair<Int, Int> = Pair(first - scalar, second - scalar)
operator fun Pair<Int, Int>.unaryMinus(): Pair<Int, Int> = Pair(-first, -second)

infix operator fun Pair<Int, Int>.times(other: Pair<Int, Int>): Pair<Int, Int> = Pair(first * other.first, second * other.second)
infix operator fun Pair<Int, Int>.times(scalar: Int): Pair<Int, Int> = Pair(first * scalar, second * scalar)
infix operator fun Int.times(vector: Pair<Int, Int>): Pair<Int, Int> = Pair(this * vector.first, this * vector.second)

infix operator fun Pair<Int, Int>.div(scalar: Int): Pair<Int, Int>? =
    if (scalar == 0 || first % scalar != 0 || second % scalar != 0) null
    else Pair(first / scalar, second / scalar)

fun Int.Companion.gcd(a: Int, b: Int): Int = if (b == 0) abs(a) else gcd(b, a % b)
infix fun Int.gcd(other: Int): Int = if (other == 0) abs(this) else other.gcd(this % other)
