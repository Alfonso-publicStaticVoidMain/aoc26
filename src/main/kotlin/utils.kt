import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.awaitAll
import java.nio.file.Files
import java.nio.file.Path
import java.util.stream.Stream
import kotlin.collections.forEachIndexed
import kotlin.io.path.bufferedReader
import kotlin.io.path.readLines

val ONE_OR_MORE_WHITESPACE_REGEX = Regex("\\s+")

fun lineStream(path: Path): Stream<String> = Files.lines(path, Charsets.UTF_8)

fun lines(path: Path): List<String> = path.readLines(Charsets.UTF_8)

fun chars(path: Path): List<Char> =
    path.bufferedReader(Charsets.UTF_8).use { reader ->
        buildList {
            var code = reader.read()
            while (code != -1) {
                add(code.toChar())
                code = reader.read()
            }
        }
    }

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

inline fun <T> combineMapsToInt(first: Map<T, Int>, second: Map<T, Int>, combinator: (Int, Int) -> Int = { x, y -> x + y }): Map<T, Int> =
    buildMap {
        putAll(first)
        for ((key, value) in second)
            if (containsKey(key)) put(key, combinator(get(key)!!, value))
            else put(key, value)
    }

inline fun <T> combineMapToDouble(first: Map<T, Double>, second: Map<T, Double>, combinator: (Double, Double) -> Double = { x, y -> x + y }): Map<T, Double> =
    buildMap {
        putAll(first)
        for ((key, value) in second)
            if (containsKey(key)) put(key, combinator(get(key)!!, value))
            else put(key, value)
    }

inline fun <T, R> printInputsOutputs(inputsOutputs: Map<T, R>, f: (T) -> R) {
    inputsOutputs.entries.forEachIndexed { i, (input, expectedOutput) ->
        println("$i:\nInput=\n$input\nOutput=${f(input)}\nExpected=$expectedOutput\n------------------------------")
    }
}
