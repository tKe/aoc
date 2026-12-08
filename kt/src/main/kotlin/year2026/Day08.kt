package year2026

import aok.PuzzleInput
import aok.input
import aoksp.AoKSolution
import kotlin.math.roundToLong
import kotlin.math.sqrt

@AoKSolution
object Day08 {
    fun parse(input: String) = input.lines().map { it.substringAfterLast(' ') }
        .let { (seed, start, length) -> Triple(seed, start.toInt(), length.toInt()) }

    fun String.expand(minLength: Int) =
        buildString {
            append(this@expand)

            var offset = 0
            while (this.length < minLength) {
                append(substring(offset, 2 * offset + 1).reversed())
                offset++
            }
        }

    context(_: PuzzleInput)
    fun part1() = parse(input).let { (seed, start, length) ->
        seed.expand(start + length).substring(start - 1, start - 1 + length)
    }

    context(_: PuzzleInput)
    fun part2() = parse(input).let { (seed, start, length) ->
        val deepStart = start + 100000000000000L
        val range = deepStart - 1 until deepStart - 1 + length

        val seen = mutableSetOf<Long>()
        tailrec fun charAt(idx: Long): Char {
            if (idx in seed.indices) return seed[idx.toInt()]

            var iter = 0L
            var lastIndex = seed.lastIndex.toLong()
            while (lastIndex < idx) lastIndex += ++iter
            seen += iter

            val iterationStart = lastIndex - iter + 1
            // ofs into this iteration
            val iterOfs = idx - iterationStart

            // this iteration was sourced from
            // (iter-1)..<(2*(iter-1)) reversed
            // so our original index is iterOfs back from the end of that range
            val sourceEnd = 2 * (iter - 1)
            return charAt(sourceEnd - iterOfs)
        }

        buildString { for (idx in range) append(charAt(idx)) }.also {
            println(seen)
        }
    }
}

@AoKSolution
object Day08alt {
    fun parse(input: String) = input.lines().map { it.substringAfterLast(' ') }
        .let { (seed, start, length) -> Triple(seed, start.toInt(), length.toInt()) }

    tailrec fun String.expandedCharAt(idx: Long): Char {
        if (idx < length) return get(idx.toInt())

        fun triangle(n: Long): Long = (n * (n - 1)) / 2
        fun invTriangle(v: Long): Long = ((sqrt(8 * v + 1.0)) / 2).roundToLong()

        val iter = invTriangle(idx - length)
        val iterIdx = length + triangle(iter)
        val offset = idx - iterIdx

        // this iteration was sourced from (iter-1)..<(2*(iter-1)) reversed
        // so our original index is iterOfs back from the end of that range
        val sourceEnd = 2 * (iter - 1)
        return expandedCharAt(sourceEnd - offset)
    }

    context(_: PuzzleInput)
    fun part1() = parse(input).let { (seed, start, length) ->
        String(CharArray(length) { seed.expandedCharAt(start - 1L + it) })
    }

    context(_: PuzzleInput)
    fun part2() = parse(input).let { (seed, start, length) ->
        String(CharArray(length) { seed.expandedCharAt(start - 1L + it + 100000000000000L) })
    }
}

@AoKSolution
object Day08Answer {
    fun part1() = "qvbdtwnjwqjdtwqv"
    fun part2() = "vbwtwnjvbdtqwnjv"
}

private val example = """
    Seed: abcde
    Password start: 60
    Password length: 8
""".trimIndent().let(PuzzleInput::of)

fun main() = solveDay(8)//, warmup = aok.Warmup.auto(history = 13), runs = 30)
//{ _, _ -> example }
