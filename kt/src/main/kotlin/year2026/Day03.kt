package year2026

import aok.PuzDSL
import aoksp.AoKSolution

@AoKSolution
object Day03 : PuzDSL({
    class Grid(input: String) {
        var grid = input.lines().map { BooleanArray(it.length) { idx -> it[idx] == '#' } }
        val w = grid.first().size
        var h = grid.size
        operator fun get(x: Int, y: Int) = y in grid.indices && grid[y].getOrElse(x) { false }
    }

    part1 {
        val grid = Grid(input)
        var c = 0
        for (y in 1..<grid.h)
            for (x in 1..<grid.w)
                if (grid[x, y])
                    for (d in 1..minOf(x, y))
                        if (grid[x - d, y - d] && grid[x, y - d] && grid[x - d, y])
                            c++
        c
    }

    part2 {
        val grid = Grid(input)
        var c = 0
        for (y in 1..<grid.h)
            for (x in 1..<grid.w)
                for (d in 1..minOf(x, y))
                    for (o in 0..<d)
                        if (
                            grid[x - o, y] && /* br */
                            grid[x - d, y - o] && /* bl */
                            grid[x - d + o, y - d] && /* tl */
                            grid[x, y - d + o] /* tr */
                        ) c++
        c
    }
})


fun main() = solveDay(
    3,
//    input = raw(
//        """
//            #.###
//            .##.#
//            ##.##
//            .#.#.
//            .##.#
//        """.trimIndent()
//    )
)
