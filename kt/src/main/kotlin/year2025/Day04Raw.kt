package year2025

import java.util.*
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.time.measureTimedValue

fun partOneAndTwo(input: String): Pair<Int, Int> {
    val width = input.indexOf('\n') + 1
    val rolls = BitSet().apply {
        for ((i, char) in input.withIndex()) if (char == '@') set(i + width + 1)
    }

    val removed = BitSet().apply {
        for (roll in rolls) if (rolls.countNeighbours(roll, width) < 4) set(roll)
    }
    rolls -= removed

    val part1 = removed.cardinality()
    var part2 = part1
    while (!removed.isEmpty) {
        var next = removed.nextSetBit(0)
        while (next >= 0) {
            removed.clear(next)
            rolls.visitNeighbours(next, width) { roll ->
                if (rolls.countNeighbours(roll, width) < 4) {
                    rolls.clear(roll)
                    removed.set(roll)
                    next = roll
                    part2++
                }
            }
            next = removed.nextSetBit(next)
        }
    }
    return part1 to part2
}

inline fun BitSet.visitNeighbours(at: Int, width: Int, f: (Int) -> Unit) {
    var it = at - width - 1
    if (this[it]) f(it)
    if (this[++it]) f(it)
    if (this[++it]) f(it)
    it += width
    if (this[it]) f(it)
    it -= 2
    if (this[it]) f(it)
    it += width
    if (this[it]) f(it)
    if (this[++it]) f(it)
    if (this[++it]) f(it)
}

fun BitSet.countNeighbours(at: Int, width: Int): Int {
    var c = 0
    visitNeighbours(at, width) { c++ }
    return c
}

operator fun BitSet.iterator() = object : IntIterator() {
    var at = nextSetBit(0)
    override fun nextInt(): Int = at.also { at = nextSetBit(it + 1) }
    override fun hasNext(): Boolean = at >= 0
}

operator fun BitSet.minusAssign(other: BitSet) = andNot(other)

fun readInput(name: String = "input") = Path("inputs/year-2025/day-04/$name.txt").readText().trim()

fun main() {
    val testResult = partOneAndTwo(readInput("test"))
    val expectedResult = 13 to 43
    check(testResult == expectedResult) { "expected $expectedResult was $testResult" }

    val input = readInput()
//    println(bench { partOneAndTwo(input) })
    val (result, time) = List(100) { measureTimedValue { partOneAndTwo(input) } }.minBy { it.duration }
    println("Part 1: ${result.first}")
    println("Part 2: ${result.second}")
    println("Time: $time")
}
