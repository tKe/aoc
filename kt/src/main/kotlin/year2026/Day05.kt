package year2026

import aok.PuzDSL
import aoksp.AoKSolution

@AoKSolution
object Day05 : PuzDSL({
    fun buttons(input: String): List<(Int) -> Int> =
        input.removeSurrounding("[", "]").split("] [").map { btn ->
            when (btn.first()) {
                'o' -> ({ it.toString(8).toInt() })
                'b' -> ({ it / 10 })
                '/' -> ({ it / btn.drop(1).toInt() })
                '*' -> ({ it * btn.drop(1).toInt() })
                else if "->" in btn -> ({ it.toString().replace(btn.first(), btn.last()).toInt() })
                else -> { it -> it * 10 + btn.toInt() }
            }
        }

    part1 {
        val buttons = buttons(input)
        val seen = mutableSetOf(0)
        repeat(3) { seen += buildSet { buttons.forEach { addAll(seen.map(it)) } } }
        seen.sum()
    }

    part2 {
        val buttons = buttons(input)
        val seen = mutableSetOf(0)
        while (true) {
            val new = buildSet { buttons.forEach { addAll(seen.map(it).filter { v -> v <= 9999L }) } }
            if (seen.containsAll(new)) break
            seen += new
        }
        seen.sum()
    }
})

fun main() = solveDay(5)
