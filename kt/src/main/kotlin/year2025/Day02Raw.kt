package year2025

import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.math.log10
import kotlin.math.pow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlin.time.TimedValue
import kotlin.time.measureTimedValue

fun Long.digits(): Int = log10(toDouble()).inc().toInt()
val pow10 = LongArray(12) { 10.0.pow(it).toLong() }

fun LongRange.sumInvalidIds(maxChunks: Int = endInclusive.digits()): Long {
    val seen = mutableSetOf<Long>()
    var sum = 0L

    fun visitRange(start: Long, end: Long) {
        val len = start.digits()
        for (chunks in 2..maxChunks) {
            if (len % chunks != 0) continue
            val chunkLen = len / chunks
            val chunkShift = pow10[chunkLen]
            val prefixShift = pow10[len - chunkLen]

            val startPrefix = start / prefixShift
            val endPrefix = end / prefixShift
            for (chunk in startPrefix..endPrefix) {
                var invalid = chunk
                repeat(chunks - 1) {
                    invalid *= chunkShift
                    invalid += chunk
                }
                if (invalid in this && seen.add(invalid)) sum += invalid
            }
        }
    }

    var start = start
    while (start < endInclusive) {
        val end = pow10[start.digits()]
        if (end <= endInclusive) visitRange(start, end - 1)
        else visitRange(start, endInclusive)
        start = end
    }
    return sum
}

fun main() {
    val input = Path("inputs/year-2025/day-02/input.txt").readText().trim()
    fun ranges() =
        input.split(",", "-").chunked(2) { (start, end) -> (start.toLong()..end.toLong()) }

    println("Part 1:")
    println(bench { ranges().sumOf { it.sumInvalidIds(maxChunks = 2) } })

    println("Part 2:")
    println(bench { ranges().sumOf { it.sumInvalidIds() } })
}


inline fun <A> bench(
    warmup: Duration = 3.seconds,
    execution: Duration = 1.seconds,
    average: Double = 0.3,
    limit: Int = 1_000,
    f: () -> A
): TimedValue<A> {
    val warmupEnd = TimeSource.Monotonic.markNow() + warmup
    var warmupCount = 0
    while (warmupEnd.hasNotPassedNow()) {
        measureTimedValue(f)
        warmupCount++
    }
    println("Warmup count: $warmupCount")

    val executionEnd = TimeSource.Monotonic.markNow() + execution
    var executionCount = 0
    val attempts = buildList {
        while (executionEnd.hasNotPassedNow()) {
            add(measureTimedValue(f))
            sortBy { it.duration }
            executionCount++
            if (size > limit) removeLast()
        }
    }
    println("Execution count: $executionCount")
    val bestAttempts = (attempts.size * average).toInt()
    println("Taking average of best $bestAttempts attempts")

    return attempts.take(bestAttempts)
        .let {
            require(it.all { (value) -> value == it.first().value }) { "not all results are the same" }
            TimedValue(it.first().value, it.map { (_, dur) -> dur }.reduce(Duration::plus) / it.size)
        }
}
