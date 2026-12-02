import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.awaitAll
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.stream.Stream
import kotlin.io.path.bufferedReader
import kotlin.io.path.readLines

fun lineStream(path: Path): Stream<String> = Files.lines(path, StandardCharsets.UTF_8)

fun lines(path: Path): List<String> = path.readLines(Charsets.UTF_8)

fun chars(path: Path): List<Char> =
    path.bufferedReader(StandardCharsets.UTF_8).use { reader ->
        buildList {
            var code = reader.read()
            while (code != -1) {
                add(code.toChar())
                code = reader.read()
            }
        }
    }

suspend fun <T, R> List<T>.mapChunksParallel(
    chunkSize: Int,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    transform: suspend (List<T>) -> R
): List<R> {
    require(chunkSize > 0) { "chunkSize must be positive, was $chunkSize" }

    return coroutineScope {
        chunked(chunkSize)
            .map { chunk -> async(dispatcher) { transform(chunk) } }
            .awaitAll()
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
