import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.measureTimedValue

abstract class Edge<T>(open val firstVertex: T, open val secondVertex: T) {
    companion object {
        fun <T> from(firstVertex: T, secondVertex: T): Edge<T> = BaseEdge(firstVertex, secondVertex)
        fun <T> from(firstVertex: T, secondVertex: T, weight: Int): WeightedEdge<T> = WeightedEdge(firstVertex, secondVertex, weight)
    }
}

@ConsistentCopyVisibility
data class BaseEdge<T> internal constructor(
    override val firstVertex: T,
    override val secondVertex: T
) : Edge<T>(firstVertex, secondVertex)

@ConsistentCopyVisibility
data class WeightedEdge<T> internal constructor(
    override val firstVertex: T,
    override val secondVertex: T,
    val weight: Int
) : Edge<T>(firstVertex, secondVertex)

abstract class Graph<T>(open val vertices: Set<T>, open val edges: Set<Edge<T>>) {
    companion object {
        fun <T> from(vertices: Iterable<T>, edges: Iterable<Edge<T>>): Graph<T> =
            BaseGraph(
                (vertices as? Set<T> ?: vertices.toSet()) + edges.vertices(),
                edges as? Set<Edge<T>> ?: edges.toSet()
            )

        fun <T> connected(edges: Iterable<Edge<T>>): Graph<T> =
            BaseGraph(edges.vertices(), edges as? Set<Edge<T>> ?: edges.toSet())

        fun <T> weightedConnected(edges: Iterable<WeightedEdge<T>>): WeightedGraph<T> =
            WeightedGraph(edges.vertices(), edges as? Set<WeightedEdge<T>> ?: edges.toSet())

        fun <T> weighted(vertices: Iterable<T>, edges: Iterable<WeightedEdge<T>>): WeightedGraph<T> =
            WeightedGraph(
                (vertices as? Set<T> ?: vertices.toSet()) + edges.vertices(),
                edges as? Set<WeightedEdge<T>> ?: edges.toSet()
            )
    }
}

fun <T> Iterable<Edge<T>>.vertices(): Set<T> =
    buildSet {
        for (edge in this@vertices) {
            add(edge.firstVertex)
            add(edge.secondVertex)
        }
    }

fun buildConnectedGraph(n: Int, weights: ((Int, Int) -> Int)? = null): Graph<Int> {
    val edges = HashSet<Edge<Int>>(n * n).also {
        if (weights == null) {
            for (i in 0..n)
                for (j in 0..n)
                    if (i != j) it.add(Edge.from(i, j))
        }
        else {
            for (i in 0..n)
                for (j in 0..n)
                    if (i != j)
                        it.add(Edge.from(i, j, weights(i, j)))
        }
    }

    return Graph.connected(edges)
}

@ConsistentCopyVisibility
data class BaseGraph<T> internal constructor(
    override val vertices: Set<T>,
    override val edges: Set<Edge<T>>
) : Graph<T>(vertices, edges)

@ConsistentCopyVisibility
data class WeightedGraph<T> internal constructor(
    override val vertices: Set<T>,
    override val edges: Set<WeightedEdge<T>>
) : Graph<T>(vertices, edges) {
    fun edgesByWeight(asc: Boolean = true): List<WeightedEdge<T>> =
        if (asc) edges.sortedBy { it.weight } else edges.sortedByDescending { it.weight }
}

fun <T> Kruskal(graph: WeightedGraph<T>, isMinimal: Boolean = true): WeightedGraph<T> {
    val spanningForest: MutableSet<WeightedEdge<T>> = mutableSetOf()
    val groupedVertices: MutableMap<T, MutableSet<T>> = graph.vertices.associateWith { mutableSetOf(it) }.let { it as? MutableMap<T, MutableSet<T>> ?: it.toMutableMap() }
    val sortedEdges: List<WeightedEdge<T>> = graph.edgesByWeight(isMinimal)

    for (edge in sortedEdges) {
        val (f, s, _) = edge
        val firstGroup = groupedVertices[f] ?: throw IllegalStateException()
        val secondGroup = groupedVertices[s] ?: throw IllegalStateException()
        if (firstGroup !== secondGroup) {
            spanningForest.add(edge)
            firstGroup.addAll(secondGroup)
            secondGroup.forEach { groupedVertices[it] = firstGroup }
        }
    }

    return WeightedGraph(graph.vertices, spanningForest)
}

fun <T> Prim(graph: WeightedGraph<T>, isMinimal: Boolean = true): WeightedGraph<T> {
    val cheapestCost: MutableMap<T, Int> = mutableMapOf()
    val cheapestEdge: MutableMap<T, WeightedEdge<T>?> = mutableMapOf<T, WeightedEdge<T>?>().withDefault { null }

    val exploredVertices = mutableSetOf<T>()
    val unexploredVertices = graph.vertices.toMutableSet()

    cheapestCost[unexploredVertices.random()] = 0

    while (unexploredVertices.isNotEmpty()) {
        val optimalVertex =
            if (isMinimal) unexploredVertices.minBy { cheapestCost.getOrDefault(it, Int.MAX_VALUE) }
            else unexploredVertices.maxBy { cheapestCost.getOrDefault(it, Int.MIN_VALUE) }

        unexploredVertices.remove(optimalVertex)
        exploredVertices.add(optimalVertex)

        for (edge in graph.edges) {
            val (first, second, weight) = edge

            if (first == optimalVertex && second in unexploredVertices && weight < cheapestCost.getOrDefault(second, Int.MAX_VALUE)) {
                cheapestCost[second] = weight
                cheapestEdge[second] = edge
            }

            if (second == optimalVertex && first in unexploredVertices && weight < cheapestCost.getOrDefault(first, Int.MAX_VALUE)) {
                cheapestCost[first] = weight
                cheapestEdge[first] = edge
            }

        }
    }

    return WeightedGraph(graph.vertices, cheapestEdge.values.filterNotNull().toSet())
}

inline fun <T> breadthFirstSearch(root: T, neighbors: (T) -> Iterable<T>): Set<T> {
    val visited = mutableSetOf(root)
    val queue = ArrayDeque<T>()
    queue.add(root)

    while (queue.isNotEmpty()) {
        val currentStr = queue.removeFirst()
        neighbors(currentStr).forEach { if (visited.add(it)) queue.add(it) }
    }

    return visited
}

private const val unvisited = 0
private const val active = 1
private const val done = 2

fun <T> detectCycles(nodes: Iterable<T>, neighbors: (T) -> Iterable<T>): List<List<T>> {
    val cycles = ArrayList<List<T>>()
    val stateMap = HashMap<T, Int>().withDefault { unvisited }
    val activePath = ArrayList<T>()

    fun explore(node: T) {
        stateMap[node] = active
        activePath.add(node)
        for (neighbor in neighbors(node))
            when (stateMap.getValue(neighbor)) {
                active -> cycles.add(activePath.subList(activePath.indexOf(neighbor), activePath.size))
                unvisited -> explore(neighbor)
                else -> {}
            }

        activePath.removeLast()
        stateMap[node] = done
    }

    nodes.forEach { explore(it) }
    return cycles
}

fun buildConnectedIntGraph(vertexCount: Int, extraEdgesPerVertex: Int = 3, seed: Int = 101): WeightedGraph<Int> {
    val random = Random(seed)
    val vertices = (1..vertexCount).toList()
    val edges = mutableSetOf<WeightedEdge<Int>>()

    // Guarantee full connectivity
    for (i in 1 until vertexCount) edges += WeightedEdge(i, i + 1, random.nextInt(10, 100))
    if (vertexCount > 1) edges += WeightedEdge(vertexCount, 1, random.nextInt(10, 100))

    repeat(vertexCount * extraEdgesPerVertex) {
        val u = random.nextInt(1, vertexCount + 1)
        val v = random.nextInt(1, vertexCount + 1)
        if (u != v) edges += WeightedEdge(u, v, random.nextInt(1, 200))
    }

    return WeightedGraph(vertices.toSet(), edges)
}

fun <T> printMST(graph: WeightedGraph<T>, time: Duration? = null, name: String? = null) {
    println("Minimal Spanning Tree${if (name == null) "" else (" ($name) ")}:\n[\n\t${graph.edges.joinToString("\n\t")}\n]")
    if (time != null) println("In $time")
}

fun <T> printSummary(label: String, graph: WeightedGraph<T>, time: Duration) {
    val totalWeight = graph.edges.sumOf { it.weight }
    println("$label -> edges selected: ${graph.edges.size}, total weight: $totalWeight, elapsed: $time")
}

fun main() {
    val vertices = setOf(1, 2, 3, 4, 5)
    val edges = setOf(
        WeightedEdge(1, 2, 1),
        WeightedEdge(2, 3, 7),
        WeightedEdge(3, 4, 2),
        WeightedEdge(4, 5, 5),
        WeightedEdge(5, 1, 3),
        WeightedEdge(5, 2, 2),
        WeightedEdge(5, 3, 10)
    )

    val graph = WeightedGraph(vertices, edges)

    val (MSTKruskal, timeKruskal) = measureTimedValue { Kruskal(graph) }
    val (MSTPrim, timePrim) = measureTimedValue { Prim(graph) }

    printMST(MSTKruskal, timeKruskal, "Kruskal")
    println("-------------------------------------")
    printMST(MSTPrim, timePrim, "Prim")

    val intGraph = buildConnectedIntGraph(vertexCount = 500, extraEdgesPerVertex = 4)
    val (mstKruskalInt, timeKruskalInt) = measureTimedValue { Kruskal(intGraph) }
    val (mstPrimInt, timePrimInt) = measureTimedValue { Prim(intGraph) }

    println("=== Int Graph (${intGraph.vertices.size} vertices, ${intGraph.edges.size} edges) ===")
    printSummary("Kruskal", mstKruskalInt, timeKruskalInt)
    printSummary("Prim", mstPrimInt, timePrimInt)

}
