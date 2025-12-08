package year2025

import aok.InputProvider
import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.Scope
import org.openjdk.jmh.annotations.State

@State(Scope.Benchmark)
open class BenchDay03 {
    private val input = InputProvider.forPuzzle(2025, 3)

    @Benchmark
    fun part1() = run { with(input) { Day03.part1() } }

    @Benchmark
    fun part2() = run { with(input) { Day03.part2() } }

    @Benchmark
    fun tailrecPart1() = run { with(input) { Day03Tailrec.part1() } }

    @Benchmark
    fun tailrecPart2() = run { with(input) { Day03Tailrec.part2() } }

    @Benchmark
    fun scanningPart1() = run { with(input) { Day03Scanning.part1() } }

    @Benchmark
    fun scanningPart2() = run { with(input) { Day03Scanning.part2() } }
}
