package year2026

import aok.PuzDSL
import aok.Warmup
import aoksp.AoKSolution
import kotlin.time.Duration.Companion.seconds

@AoKSolution
object Day01 : PuzDSL({
    part1 {
        lines.groupingBy { it.toInt() }.eachCount().entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1L) { acc, (it, _) -> acc * it }
    }
    part2 {
        lines.groupingBy { it.toInt() }.eachCount().entries
            .sortedBy { it.value }
            .take(3)
            .fold(1L) { acc, (it, _) -> acc * it }
    }
})

fun main() = solveDay(1)
