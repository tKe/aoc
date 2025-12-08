package year2025

import aok.Parser
import aok.PuzzleInput
import aok.lines
import aoksp.AoKSolution

@AoKSolution
object Day07 {
    @JvmInline
    value class CharGrid(val lines: List<CharArray>) {
        companion object : Parser<CharGrid> {
            override fun PuzzleInput.parse() = CharGrid(lines.windowed(1, step = 2) { it[0].toCharArray() })
        }
    }

    context(_: PuzzleInput)
    fun part1(): Int = CharGrid { grid ->
        var splits = 0
        grid.lines.zipWithNext { a, b ->
            for ((x, c) in a.withIndex()) {
                if (c == '|' || c == 'S') {
                    if (b[x] == '^') {
                        splits++
                        b[x - 1] = '|'
                        b[x + 1] = '|'
                    } else {
                        b[x] = '|'
                    }
                }
            }
        }
        splits
    }

    context(_: PuzzleInput)
    fun part2() = LongArray(lines[0].length) { 1L }.apply {
        val splitLines = lines.windowed(1, step = 2) { it[0] }
        for (line in splitLines.asReversed())
            for (i in 1..<line.lastIndex)
                if (line[i] == '^') set(i, get(i - 1) + get(i + 1))
    }[lines[0].indexOf('S')]
}

fun main() = solveDay(7, warmup = aok.Warmup.auto(20), runs = 300)
//{ _, _ ->
//    PuzzleInput.of(
//        """
//        .......S.......
//        ...............
//        .......^.......
//        ...............
//        ......^.^......
//        ...............
//        .....^.^.^.....
//        ...............
//        ....^.^...^....
//        ...............
//        ...^.^...^.^...
//        ...............
//        ..^...^.....^..
//        ...............
//        .^.^.^.^.^...^.
//        ...............
//        """.trimIndent()
//    )
//}
