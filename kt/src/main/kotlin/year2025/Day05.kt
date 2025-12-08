package year2025

import aok.Parser
import aok.PuzzleInput
import aoksp.AoKSolution


@AoKSolution
object Day05 {
    val parser = Parser {
        val (freshSection, ingredientsSection) = input.split("\n\n").map(String::lines)

        val fresh = freshSection.map {
            val (a, b) = it.split('-')
            a.toLong()..b.toLong()
        }

        val ingredients = ingredientsSection.map(String::toLong)

        fresh to ingredients
    }

    context(_: PuzzleInput)
    fun part1() = parser { (fresh, ingredients) ->
        ingredients.count { fresh.any { r -> it in r } }
    }

    context(_: PuzzleInput)
    fun part2() = parser { (fresh, _) ->
        var prevEnd = 0L
        fresh.sortedBy { it.first }.sumOf { range ->
            when {
                prevEnd > range.last -> 0
                prevEnd in range -> range.last - prevEnd
                else -> range.last - range.first + 1
            }.also {
                if (prevEnd < range.last) prevEnd = range.last
            }
        }
    }
}

@AoKSolution
object Day05Merged {
    private fun List<LongRange>.merge(): List<LongRange> = buildList {
        for (current in this@merge.sortedBy { it.first }) when {
            isEmpty() || last().last < current.first -> add(current)
            current.last > last().last -> add(removeLast().first..current.last)
        }
    }

    private val parser = Day05.parser.map { (fresh, ingredients) ->
        fresh.merge() to ingredients
    }

    context(_: PuzzleInput)
    fun part1() = parser { (fresh, ingredients) ->
        ingredients.count {
            0 <= fresh.binarySearch { range ->
                when {
                    it in range -> 0
                    it > range.last -> -1
                    else -> 1
                }
            }
        }
    }

    context(_: PuzzleInput)
    fun part2() = parser { (fresh, _) -> fresh.sumOf { it.last - it.first + 1 } }
}

fun main() {
    solveDay(
        5,
        warmup = aok.Warmup.auto(history = 12), runs = 30,
//        input = aok.InputProvider.raw("""
//            3-5
//            10-14
//            16-20
//            12-18
//
//            1
//            5
//            8
//            11
//            17
//            32
//        """.trimIndent())
//    input = { _, _ ->
//        fun generateWorstCaseInput(n: Int): String = buildString {
//            for (i in 0 until n) {
//                val start = i * 10L
//                val end = start + 5
//                appendLine("$start-$end")
//            }
//            appendLine()
//            for (i in 0 until n) {
//                appendLine("${i * 5}")
//            }
//        }
//        PuzzleInput.of(generateWorstCaseInput(1_000_000))
//    }
    )
}
