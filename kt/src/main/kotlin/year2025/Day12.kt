package year2025

import aok.PuzzleInput
import aoksp.AoKSolution
import utils.subList
import java.io.BufferedReader

@AoKSolution
object Day12 {
    context(input: PuzzleInput)
    fun trees() =
        input.lines.mapNotNull {
            if (it.indexOf('x') != 2) return@mapNotNull null
            val dims = it.substringBefore(':').split('x').let { (a, b) -> a.toInt() to b.toInt() }
            val presents = it.split(' ').subList(1).map(String::toInt)
            dims to presents
        }

    context(_: PuzzleInput)
    fun part1() = trees().count { (dims, presents) -> presents.sum() * 9 <= dims.first * dims.second }
}

fun main() = solveDay(12)

fun golfed() = println(generateSequence(::readLine).count {
    it.split(Regex("\\D")).mapNotNull(String::toIntOrNull)
        .run { size == 8 && let { (a, b) -> a * b / 9 >= sum() - a - b } }
})
