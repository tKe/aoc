package year2025

import aok.PuzzleInput
import aok.input
import aok.lines
import aoksp.AoKSolution

@AoKSolution
object Day03 {
    fun String.joltage(batteries: Int): Long = buildString {
        var remaining = this@joltage
        while (length < batteries) {
            val available = remaining.dropLast(batteries - length - 1)
            val cell = available.max()
            append(cell)
            remaining = remaining.drop(remaining.indexOf(cell) + 1)
        }
    }.toLong()

    context(_: PuzzleInput)
    fun part1() = lines.sumOf { it.joltage(2) }
    context(_: PuzzleInput)
    fun part2() = lines.sumOf { it.joltage(12) }
}

@AoKSolution
object Day03Tailrec {
    tailrec fun String.joltage(batteries: Int, carry: Long = 0): Long {
        val max = dropLast(batteries - 1).max()
        val joltage = carry + (max - '0')
        return when (batteries) {
            1 -> joltage
            else -> drop(indexOf(max) + 1).joltage(batteries - 1, 10 * joltage)
        }
    }

    context(_: PuzzleInput)
    fun part1() = lines.sumOf { it.joltage(2) }
    context(_: PuzzleInput)
    fun part2() = lines.sumOf { it.joltage(12) }
}

@AoKSolution
object Day03Scanning {
    fun String.joltage(batteries: Int): Long {
        var offset = 0

        fun advanceToMax(limit: Int): Int {
            var best = get(offset)
            for (i in offset + 1..limit) {
                val cur = get(i)
                if (cur > best) {
                    best = cur
                    offset = i
                }
            }
            return best.digitToInt()
        }

        fun endOfLine(): Int = when (val idx = indexOf('\n', startIndex = offset)) {
            -1 -> length
            else -> idx
        }

        var joltage = 0L
        while (offset in indices) {
            val bankEnd = endOfLine()

            var acc = 0L
            for (limit in (bankEnd - batteries)..<bankEnd) {
                val best = advanceToMax(limit)
                acc = acc * 10 + best
                offset++
            }
            joltage += acc
            offset = bankEnd + 1
        }

        return joltage
    }

    context(_: PuzzleInput)
    fun part1() = input.joltage(2)
    context(_: PuzzleInput)
    fun part2() = input.joltage(12)
}

@AoKSolution
object Day03Ephemient {
    fun day3(lines: List<String>, digits: Int): Long = lines.sumOf { line ->
        if (line.length < digits) return@sumOf 0
        var startIndex = 0
        var acc = 0L
        for (i in 1..digits) {
            val c = line.substring(startIndex, line.length - digits + i).max()
            startIndex = line.indexOf(c, startIndex) + 1
            acc = 10 * acc + c.digitToInt()
        }
        acc
    }
    context(_: PuzzleInput)
    fun part1() = day3(lines, 2)
    context(_: PuzzleInput)
    fun part2() = day3(lines, 12)
}

fun main() = solveDay(
    3,
    warmup = aok.Warmup.auto(history=12, sigma = 1.2), runs = 3000
//    input = raw(
//        """
//        987654321111111
//        811111111111119
//        234234234234278
//        818181911112111
//    """.trimIndent()
//    )
)
