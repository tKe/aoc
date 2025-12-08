package year2025

import aok.PuzzleInput
import aok.lines
import aoksp.AoKSolution

@AoKSolution
object Day06 {
    context(_: PuzzleInput)
    fun part1() = run {
        val a = lines.map { it.trim().split(" +".toRegex()) }
        a.last().withIndex().sumOf { (idx, opStr) ->
            val operands = a.dropLast(1).map { it[idx].toLong() }
            when (opStr) {
                "*" -> operands.reduce(Long::times)
                "+" -> operands.sum()
                else -> error(opStr)
            }
        }
    }

    context(_: PuzzleInput)
    fun part2() = run {
        val width = lines.maxOf { it.lastIndex }
        val nums = lines.dropLast(1)
        val ops = lines.last()

        val operands = mutableListOf<Long>()
        (width downTo 0).sumOf { idx ->
            val col = nums.joinToString("") { "${it.getOrNull(idx) ?: ""}" }.trim()
            if (col.isEmpty()) operands.clear() else operands.add(col.toLong())
            when (ops.getOrNull(idx)) {
                '*' -> operands.reduce(Long::times)
                '+' -> operands.sum()
                else -> 0
            }
        }
    }
}

fun main() = solveDay(6, warmup = aok.Warmup.iterations(2_000), runs = 100)
//{ _, _ ->
//    PuzzleInput.of(
//        """
//        |123 328  51 64
//        | 45 64  387 23
//        |  6 98  215 314
//        |*   +   *   +
//        """.trimMargin()
//    )
//}
