package year2026

import aok.PuzDSL
import aok.Warmup
import aoksp.AoKSolution

@AoKSolution
object Day04 : PuzDSL({
    fun String.instructions(): Int {
        instructions@ for (instructions in 1..<length) {
            for (offset in 0..<instructions) {
                var instruction = '?'
                for (idx in offset..<length step instructions)
                    when (val ch = this[idx]) {
                        '?', instruction -> {}
                        else if instruction == '?' -> instruction = ch
                        else -> continue@instructions
                    }
            }
            return instructions
        }
        return length
    }

    part1 { lines.sumOf { it.instructions() } }
    part2 { lines.joinToString("").instructions() }
})

fun main() = solveDay(4, runs = 50000)
