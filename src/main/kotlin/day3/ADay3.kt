package day3

import lines
import matrices.BoolMatrix
import printInputsOutputs
import kotlin.io.path.Path

fun main() {
    val input: List<String> = lines(Path("src/main/kotlin/day3/input_day3.txt"))

    val testingInputsOutputsCountRegularSquares: Map<String, Int> = mapOf(
        """
        #...#
        .....
        .....
        .....
        #...#
        """.trimIndent() to 1,

        """
        #...#
        .....
        .....
        .....
        #...#
        """.trimIndent() to 1,

        """
        .....
        .....
        .##..
        .##..
        .....
        """.trimIndent() to 1,

        """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
        """.trimIndent() to 1,

        """
        #..#
        .##.
        .##.
        #..#
        """.trimIndent() to 2,

        """
        #...#
        .....
        ..#.#
        .....
        #.#.#
        """.trimIndent() to 2,

        """
        #...#..
        .......
        ..#...#
        .......
        #...#..
        .......
        ..#...#
        """.trimIndent() to 2,

        """
        .##..
        .##.#
        .....
        #.##.
        ..##.
        """.trimIndent() to 2,

        """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
        """.trimIndent() to 5,

        """
        #####
        #####
        #####
        #####
        #####
        """.trimIndent() to 30
    )

    val countSquares: (String) -> Int = { BoolMatrix.fromStrings(it.lines()).countSquares() }
    val countDiagonalSquares: (String) -> Int = { BoolMatrix.fromStrings(it.lines()).countSquares(true) }

    printInputsOutputs(testingInputsOutputsCountRegularSquares, countSquares)

    val testingInputsOutputsCountDiagonalSquares = mapOf(
        """
        #...#
        .....
        .....
        .....
        #...#
        """.trimIndent() to 1,

        """
        .#...
        ....#
        .....
        #....
        ...#.
        """.trimIndent() to 1,

        """
        ..#..
        .....
        #...#
        .....
        ..#..
        """.trimIndent() to 1,

        """
        ....#..
        .......
        #......
        .......
        ......#
        .......
        ..#....
        """.trimIndent() to 1,

        """
        #..#..#
        .......
        .......
        #..#..#
        .......
        .......
        #..#..#
        """.trimIndent() to 6,

        """
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
        """.trimIndent() to 6,

        """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
        """.trimIndent() to 5,

        """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
        """.trimIndent() to 196
    )

    printInputsOutputs(testingInputsOutputsCountDiagonalSquares, countDiagonalSquares)

    val boolMatrix = BoolMatrix.fromStrings(input)
    val squareCount = boolMatrix.countSquares()
    val diagonalSquareCount = boolMatrix.countSquares(true)
    println("Data contains $squareCount squares")
    println("Data contains $diagonalSquareCount squares (including diagonal)")
}