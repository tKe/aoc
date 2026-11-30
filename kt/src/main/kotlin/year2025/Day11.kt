package year2025

import aok.PuzzleInput
import aok.solveAll
import aok.warmup
import aoksp.AoKSolution

@AoKSolution
object Day11 {
    context(input: PuzzleInput)
    fun graph(): Map<String, List<String>> =
        input.lines.associate { it.substringBefore(':') to it.substringAfter(' ').split(' ') }

    fun Map<String, List<String>>.countPaths(
        start: String, end: String,
        cache: MutableMap<String, Long> = mutableMapOf()
    ): Long = when {
        start == end -> 1
        else -> cache.getOrPut(start) {
            get(start)?.sumOf { countPaths(it, end, cache) } ?: 0
        }
    }

    context(_: PuzzleInput)
    fun part1() = graph().countPaths("you", "out")

    context(_: PuzzleInput)
    fun part2() = with(graph()) {
        countPaths("svr", "fft") * countPaths("dac", "out") * countPaths("fft", "dac")
    }
}

@AoKSolution
object Day11Pruned {
    context(input: PuzzleInput)
    fun graph(): Map<String, List<String>> =
        input.lines.associate { it.substringBefore(':') to it.substringAfter(' ').split(' ') }


    fun Map<String, List<String>>.countPaths(
        start: String, end: String,
        cache: MutableMap<String, Long> = mutableMapOf()
    ): Long = when {
        start == end -> 1
        else -> cache.getOrPut(start) {
            get(start)?.sumOf { countPaths(it, end, cache) } ?: 0
        }
    }

    context(_: PuzzleInput)
    fun part1() = graph().countPaths("you", "out")

    context(_: PuzzleInput)
    fun part2() = with(graph()) {
        val cache = mutableMapOf<String, Long>()
        val dacToOut = countPaths("dac", "out", cache)
        cache.replaceAll { _, _ -> 0 }
        val fftToDac = countPaths("fft", "dac", cache)
        cache.replaceAll { _, _ -> 0 }
        val svrToFft = countPaths("svr", "fft", cache)
        dacToOut * fftToDac * svrToFft
    }
}

@AoKSolution
object Day11TrackedVisits {
    context(input: PuzzleInput)
    fun graph(): Map<String, List<String>> =
        input.lines.associate { it.substringBefore(':') to it.substringAfter(' ').split(' ') }


    fun Map<String, List<String>>.countPaths(
        start: String, end: String,
        mustVisit: Set<String> = emptySet(),
        unvisited: Int = mustVisit.size,
        cache: MutableMap<Pair<String, Int>, Long> = mutableMapOf()
    ): Long = cache.getOrPut(start to unvisited) {
        if (start == end && unvisited == 0) 1
        else get(start).orEmpty().sumOf {
            countPaths(it, end, mustVisit, if (it in mustVisit) unvisited - 1 else unvisited, cache)
        }
    }

    context(_: PuzzleInput)
    fun part1() = graph().countPaths("you", "out")

    context(_: PuzzleInput)
    fun part2() = graph().countPaths("svr", "out", setOf("fft", "dac"))
}

@AoKSolution
object Day11Int {
    inline val CharSequence.id get() = fold(0) { acc, c -> 26 * acc + (c - 'a') }
    fun <A> String.splitMap(c: Char, f: (CharSequence) -> A) {
        var i = 0
        while (i < length) when (val end = indexOf(c, startIndex = i)) {
            -1 -> f(subSequence(i, length)).also { break }
            else -> f(subSequence(i, end)).also { i = end + 1 }
        }
    }

    context(input: PuzzleInput)
    fun graph(): Pair<IntArray, Int> = run {
        val lim = 26
        val arr = IntArray(lim * "zzz".id)
        var ofs = 0
        for (line in input.lines) {
            line.splitMap(' ') {
                when (it.last()) {
                    ':' -> ofs = lim * it.dropLast(1).id.dec()
                    else -> arr[ofs++] = it.id
                }
            }
        }
        arr to lim
    }

    fun Pair<IntArray, Int>.countPaths(
        start: Int, end: Int,
        cache: LongArray = LongArray(first.size / second + 1) { -1L }
    ): Long =
        if (start == end) 1
        else cache[start].let { cached ->
            if (cached >= 0) cached
            else {
                var s = 0L
                for (i in start.dec() * second..start * second) {
                    val n = first[i]
                    if (n == 0) break
                    s += countPaths(n, end, cache)
                }
                s
            }.also { cache[start] = it }
        }

    context(_: PuzzleInput)
    fun part1() = graph().countPaths("you".id, "out".id)

    context(_: PuzzleInput)
    fun part2() = with(graph()) {
        val cache = LongArray(first.size / second + 1) { -1 }
        val c = countPaths("dac".id, "out".id, cache)
        cache.forEachIndexed { idx, v -> if (v > 0) cache[idx] = 0 }
        val b = countPaths("fft".id, "dac".id, cache)
        cache.forEachIndexed { idx, v -> if (v > 0) cache[idx] = 0 }
        val a = countPaths("svr".id, "fft".id, cache)
        a * b * c
    }
}

fun main() = queryDay(11).warmup().solveAll(100)
