import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.measureTimedValue

data class Edge<T>(
    val firstVertex: T,
    val secondVertex: T,
    val weight: Int
)

data class Graph<T>(
    val vertices: Set<T>,
    val edges: Set<Edge<T>>
) {
    constructor(vertices: Iterable<T>, edges: Iterable<Edge<T>>) :
        this(
            vertices as? Set<T> ?: vertices.toSet(),
            edges as? Set<Edge<T>> ?: edges.toSet()
        )

    fun edgesByWeight(asc: Boolean = true): List<Edge<T>> =
        if (asc) edges.sortedBy { it.weight } else edges.sortedByDescending { it.weight }
}

fun <T> Kruskal(graph: Graph<T>, isMinimal: Boolean = true): Graph<T> {
    val spanningForest: MutableSet<Edge<T>> = mutableSetOf()
    val groupedVertices: MutableMap<T, MutableSet<T>> = graph.vertices.associateWith { mutableSetOf(it) }.let { it as? MutableMap<T, MutableSet<T>> ?: it.toMutableMap() }
    val sortedEdges: List<Edge<T>> = graph.edgesByWeight(isMinimal)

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

    return Graph(graph.vertices, spanningForest)
}

fun <T> Prim(graph: Graph<T>, isMinimal: Boolean = true): Graph<T> {
    val cheapestCost: MutableMap<T, Int> = mutableMapOf()
    val cheapestEdge: MutableMap<T, Edge<T>?> = mutableMapOf<T, Edge<T>?>().withDefault { null }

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

    return Graph(graph.vertices, cheapestEdge.values.toList().filterNotNull())
}

fun buildConnectedIntGraph(vertexCount: Int, extraEdgesPerVertex: Int = 3, seed: Int = 101): Graph<Int> {
    val random = Random(seed)
    val vertices = (1..vertexCount).toList()
    val edges = mutableListOf<Edge<Int>>()

    // Guarantee full connectivity
    for (i in 1 until vertexCount) edges += Edge(i, i + 1, random.nextInt(10, 100))
    if (vertexCount > 1) edges += Edge(vertexCount, 1, random.nextInt(10, 100))

    repeat(vertexCount * extraEdgesPerVertex) {
        val u = random.nextInt(1, vertexCount + 1)
        val v = random.nextInt(1, vertexCount + 1)
        if (u != v) edges += Edge(u, v, random.nextInt(1, 200))
    }

    return Graph(vertices.toSet(), edges)
}

fun <T> printMST(graph: Graph<T>, time: Duration? = null, name: String? = null) {
    println("Minimal Spanning Tree${if (name == null) "" else (" ($name) ")}:\n[\n\t${graph.edges.joinToString("\n\t")}\n]")
    if (time != null) println("In $time")
}

fun <T> printSummary(label: String, graph: Graph<T>, time: Duration) {
    val totalWeight = graph.edges.sumOf { it.weight }
    println("$label -> edges selected: ${graph.edges.size}, total weight: $totalWeight, elapsed: $time")
}

fun main() {
    val vertices = listOf(1, 2, 3, 4, 5)
    val edges = listOf(
        Edge(1, 2, 1),
        Edge(2, 3, 7),
        Edge(3, 4, 2),
        Edge(4, 5, 5),
        Edge(5, 1, 3),
        Edge(5, 2, 2),
        Edge(5, 3, 10)
    )

    val graph = Graph(vertices, edges)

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
