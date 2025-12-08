package year2025

import aok.InputProvider
import aok.LineParser
import aok.PuzzleInput
import aok.lines
import aoksp.AoKSolution
import utils.combinations

@AoKSolution
object Day08 {
    private val Int.sq get() = toDouble() * this

    data class Int3(val x: Int, val y: Int, val z: Int) {
        operator fun plus(other: Int3) = Int3(x + other.x, y + other.y, z + other.z)
        infix fun distanceTo(other: Int3) = (x - other.x).sq + (y - other.y).sq + (z - other.z).sq
    }

    val junctions = LineParser {
        it.split(",").let { (x, y, z) -> Int3(x.toInt(), y.toInt(), z.toInt()) }
    }

    context(_: PuzzleInput)
    fun part1() = junctions { junctions ->
        val circuits = buildList<MutableSet<Int3>> {
            val pairs = junctions.combinations(2)
                .sortedBy { (a, b) -> a distanceTo b }
                .take(if (lines.size < 1000) 10 else 1000)
            for ((a, b) in pairs) {
                val ca = find { a in it }
                val cb = find { b in it }
                when {
                    ca == null && cb == null -> add(mutableSetOf(a, b))
                    ca == null && cb != null -> cb.add(a)
                    ca != null && cb == null -> ca.add(b)
                    ca != null && cb != null && ca != cb -> {
                        remove(cb)
                        ca += cb
                    }
                }
            }
        }
        circuits.map { it.size }.sortedDescending().take(3).reduce(Int::times)
    }

    context(_: PuzzleInput)
    fun part2() = junctions { junctions ->
        buildList<MutableSet<Int3>> {
            val pairs = junctions.combinations(2)
                .sortedBy { (a, b) -> a distanceTo b }
            for ((a, b) in pairs) {
                val ca = find { a in it }
                val cb = find { b in it }
                when {
                    ca == null && cb == null -> add(mutableSetOf(a, b))
                    ca == null && cb != null -> cb.add(a)
                    ca != null && cb == null -> ca.add(b)
                    ca != null && cb != null && ca != cb -> {
                        remove(cb)
                        ca += cb
                        if (ca.size == junctions.size) return@junctions a.x * b.x
                    }
                }
            }
        }
    }
}

fun main() = solveDay(
    8,
    warmup = aok.Warmup.auto(), runs = 10
)

val test = InputProvider { _, _ ->
    PuzzleInput.of(
        """
        162,817,812
        57,618,57
        906,360,560
        592,479,940
        352,342,300
        466,668,158
        542,29,236
        431,825,988
        739,650,466
        52,470,668
        216,146,977
        819,987,18
        117,168,530
        805,96,715
        346,949,466
        970,615,88
        941,993,340
        862,61,35
        984,92,344
        425,690,689
        """.trimIndent()
    )
}
