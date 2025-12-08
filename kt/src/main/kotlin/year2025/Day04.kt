package year2025

import aok.PuzzleInput
import aok.Warmup
import aok.input
import aok.lines
import aoksp.AoKSolution
import java.util.*
import kotlin.time.Duration.Companion.seconds

//@AoKSolution
object Day04 {
    @JvmInline
    value class Grid(val data: List<CharArray>) {
        constructor(lines: List<String>, m: Unit = Unit) : this(lines.map { it.toCharArray() })

        inline val cols get() = data.indices
        inline val rows get() = data[0].indices
        operator fun get(x: Int, y: Int): Char? = data.getOrNull(y)?.getOrNull(x)
        operator fun set(x: Int, y: Int, c: Char) = run { data[y][x] = c }

        fun countNeighbours(x: Int, y: Int, c: Char): Int {
            var count = 0
            for (dy in -1..1) for (dx in -1..1) if (dx != 0 || dy != 0)
                if (get(x + dx, y + dy) == c) count++
            return count
        }
    }

    context(_: PuzzleInput)
    fun part1() = Grid(lines).let { grid ->
        var c = 0
        for (y in grid.rows) {
            for (x in grid.cols) {
                if (grid[x, y] == '@') {
                    if (grid.countNeighbours(x, y, '@') < 4) c++
                }
            }
        }
        c
    }

    context(_: PuzzleInput)
    fun part2() = Grid(lines).let { grid ->
        var total = 0
        while (true) {
            val reachable = buildSet {
                for (y in grid.rows) for (x in grid.cols) if (grid[x, y] == '@') {
                    if (grid.countNeighbours(x, y, '@') < 4) add(x to y)
                }
            }
            if (reachable.isEmpty()) break
            for ((x, y) in reachable) grid[x, y] = 'x'
            total += reachable.size
        }
        total
    }
}

@AoKSolution
object Day04BitSet {
    inline fun buildBitSet(size: Int = 64, build: BitSet.() -> Unit) = BitSet(size).apply(build)
    operator fun BitSet.iterator() = object : IntIterator() {
        var at = nextSetBit(0)
        override fun nextInt(): Int = at.also { at = nextSetBit(it + 1) }
        override fun hasNext(): Boolean = at >= 0
    }

    class BitGrid(
        val rolls: BitSet,
        val width: Int
    ) {
        fun neighbours(at: Int): Int {
            var c = 0
            visitNeighbours(at) { c++ }
            return c
        }

        inline fun visitNeighbours(at: Int, f: (Int) -> Unit) {
            var it = at - width - 1
            if (rolls[it]) f(it)
            if (rolls[++it]) f(it)
            if (rolls[++it]) f(it)
            it += width
            if (rolls[it]) f(it)
            it -= 2
            if (rolls[it]) f(it)
            it += width
            if (rolls[it]) f(it)
            if (rolls[++it]) f(it)
            if (rolls[++it]) f(it)
        }

        fun removable(roll: Int) = neighbours(roll) < 4
    }

    fun parse(input: String): BitGrid {
        val width = input.indexOf('\n') + 1
        val offset = width + 1 // avoid needing to check for negatives when visiting neighbours
        val rolls = buildBitSet {
            for ((i, char) in input.withIndex()) {
                if (char == '@') set(i + offset)
            }
        }
        return BitGrid(rolls, width)
    }

    context(_: PuzzleInput)
    fun part1() = with(parse(input)) {
        var c = 0
        for (roll in rolls) if (removable(roll)) c++
        c
    }

    context(_: PuzzleInput)
    fun part2() = with(parse(input)) {
        val removed = buildBitSet {
            for (roll in rolls) if (removable(roll)) set(roll)
        }.also(rolls::andNot)

        var total = removed.cardinality()
        //val part1 = total
        while (!removed.isEmpty) {
            for (next in removed) {
                removed.clear(next)
                visitNeighbours(next) { roll ->
                    if (removable(roll)) {
                        rolls.clear(roll)
                        removed.set(roll)
                        total++
                    }
                }
            }
        }
        total
    }
}

@AoKSolution
object Day04BooleanArray {
    @JvmInline
    value class BoolSet(val bools: BooleanArray) : Iterable<Int> {
        constructor(size: Int) : this(BooleanArray(size))

        val isEmpty get() = !any { true }
        operator fun get(i: Int) = bools[i]
        operator fun set(i: Int, value: Boolean) {
            if (value) set(i) else clear(i)
        }

        fun clear(i: Int) {
            bools[i] = false
        }

        fun set(i: Int) {
            bools[i] = true
        }

        fun andNot(other: BoolSet) {
            for (i in other) bools[i] = false
        }

        fun cardinality() = count()
        override fun iterator() = object : IntIterator() {
            private var at = nextSetBit(0)
            override fun nextInt() = at.also { at = nextSetBit(at + 1) }
            override fun hasNext(): Boolean = at != -1
        }
        fun nextSetBit(i: Int): Int {
            for (n in i..bools.lastIndex) if (bools[n]) return n
            return -1
        }
    }

    inline fun buildBitSet(size: Int, build: BoolSet.() -> Unit) = BoolSet(size).apply(build)

    class BitGrid(
        val rolls: BoolSet,
        val width: Int
    ) {
        fun neighbours(at: Int): Int {
            var c = 0
            visitNeighbours(at) { c++ }
            return c
        }

        inline fun visitNeighbours(at: Int, f: (Int) -> Unit) {
            var it = at - width - 1
            if (rolls[it]) f(it)
            if (rolls[++it]) f(it)
            if (rolls[++it]) f(it)
            it += width
            if (rolls[it]) f(it)
            it -= 2
            if (rolls[it]) f(it)
            it += width
            if (rolls[it]) f(it)
            if (rolls[++it]) f(it)
            if (rolls[++it]) f(it)
        }

        fun removable(roll: Int) = neighbours(roll) < 4
    }

    fun parse(input: String): BitGrid {
        val width = input.indexOf('\n') + 1
        val offset = width + 1 // avoid needing to check for negatives when visiting neighbours
        val rolls = buildBitSet(input.length + 2 * offset) {
            for ((i, char) in input.withIndex()) {
                if (char == '@') set(i + offset)
            }
        }
        return BitGrid(rolls, width)
    }

    context(_: PuzzleInput)
    fun part1() = with(parse(input)) {
        var c = 0
        for (roll in rolls) if (removable(roll)) c++
        c
    }

    context(_: PuzzleInput)
    fun part2() = with(parse(input)) {
        val removed = buildBitSet(rolls.bools.size) {
            for (roll in rolls) if (removable(roll)) {
                set(roll)
                rolls.clear(roll)
            }
        }

        var total = removed.cardinality()
        //val part1 = total
        while (!removed.isEmpty) {
            var next = removed.nextSetBit(0)
            while(next >= 0) {
                removed.clear(next)
                visitNeighbours(next) { roll ->
                    if (removable(roll)) {
                        rolls.clear(roll)
                        removed.set(roll)
                        next = roll
                        total++
                    }
                }
                next = removed.nextSetBit(next)
            }
        }
        total
    }
}

fun main() = solveDay(
    4,
    warmup = Warmup.auto(history = 15, sigma = 1.25, timelimit = 10.seconds), runs = 300,
//    input = aok.InputProvider.raw(
//        """
//        ..@@.@@@@.
//        @@@.@.@.@@
//        @@@@@.@.@@
//        @.@@@@..@.
//        @@.@@@@.@@
//        .@@@@@@@.@
//        .@.@.@.@@@
//        @.@@@.@@@@
//        .@@@@@@@@.
//        @.@.@@@.@.
//        """.trimIndent()
//    )
)
