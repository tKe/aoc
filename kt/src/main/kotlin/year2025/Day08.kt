package year2025

import aok.InputProvider
import aok.LineParser
import aok.PuzzleInput
import aok.lines
import aoksp.AoKSolution
import utils.combinations
import java.util.*

@AoKSolution
object Day08 {
    private val Int.sq get() = toLong() * this

    private data class Int3(val x: Int, val y: Int, val z: Int) {
        infix fun distanceTo(other: Int3) = (x - other.x).sq + (y - other.y).sq + (z - other.z).sq
    }

    private val junctions = LineParser {
        it.split(",").let { (x, y, z) -> Int3(x.toInt(), y.toInt(), z.toInt()) }
    }

    context(_: PuzzleInput)
    fun part1() = junctions { junctions ->
        val circuits = buildList<MutableList<Int3>> {
            val pairs = junctions.combinations(2)
                .sortedBy { (a, b) -> a distanceTo b }
                .take(if (lines.size < 1000) 10 else 1000)
            for ((a, b) in pairs) {
                val ca = find { a in it }
                val cb = find { b in it }
                when {
                    ca == null && cb == null -> add(mutableListOf(a, b))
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
        buildList<MutableList<Int3>> {
            val pairs = junctions.combinations(2)
                .sortedBy { (a, b) -> a distanceTo b }
            for ((a, b) in pairs) {
                val ca = find { a in it }
                val cb = find { b in it }
                when {
                    ca == null && cb == null -> add(mutableListOf(a, b))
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

@AoKSolution
object Day08PriorityQueue {
    private val Int.sq get() = toLong() * this

    private data class Int3(val x: Int, val y: Int, val z: Int) {
        infix fun distanceSq(other: Int3) = (x - other.x).sq + (y - other.y).sq + (z - other.z).sq
    }

    private data class Connection(val a: Int3, val b: Int3) {
        val distanceSq = a distanceSq b
    }

    private fun List<Int3>.connections(limit: Int = Int.MAX_VALUE): Sequence<Connection> {
        val pq = PriorityQueue(compareBy(Connection::distanceSq))
        forEachIndexed { idx, a -> subList(idx + 1, size).forEach { pq += Connection(a, it) } }
        return pq.toList().asSequence().take(limit)
    }

    private val junctions = LineParser {
        it.split(",").let { (x, y, z) -> Int3(x.toInt(), y.toInt(), z.toInt()) }
    }

    private inline fun List<Int3>.connectCircuits(
        maxConnections: Int = Int.MAX_VALUE,
        onLastConnection: (Connection) -> Unit = { }
    ) = buildList<MutableList<Int3>> {
        for (connection in connections(maxConnections)) {
            val ca = find { connection.a in it }
            val cb = find { connection.b in it }
            when {
                ca == null && cb == null -> add(mutableListOf(connection.a, connection.b))
                ca == null && cb != null -> cb += connection.a
                ca != null && cb == null -> ca += connection.b
                ca != null && cb != null && ca != cb -> {
                    remove(cb)
                    ca += cb
                    if (ca.size == this@connectCircuits.size) onLastConnection(connection)
                }
            }
        }
    }

    context(_: PuzzleInput)
    fun part1(): Int = junctions()
        .connectCircuits(if (lines.size < 1000) 10 else 1000)
        .map { it.size }.sortedDescending()
        .let { (a, b, c) -> a * b * c }

    context(_: PuzzleInput)
    fun part2(): Int {
        junctions().connectCircuits { (a, b) -> return a.x * b.x }
        error("not enough connections for single circuit")
    }

    context(_: PuzzleInput)
    val d get() = junctions().connections().map { (a, b) -> "$a->$b" }
}

@AoKSolution
object Day08SplitPriorityQueue {
    context(_: PuzzleInput)
    val d get() = junctions().connections().map { (a, b) -> "$a->$b" }

    private val Int.sq get() = toLong() * this

    private data class Int3(val x: Int, val y: Int, val z: Int) {
        infix fun distanceSq(other: Int3) = (x - other.x).sq + (y - other.y).sq + (z - other.z).sq
    }

    private data class Connection(val a: Int3, val b: Int3) {
        val distanceSq = b distanceSq a
    }

    private fun List<Int3>.connections(limit: Int = Int.MAX_VALUE) =
        mapIndexedNotNullTo(PriorityQueue(compareBy { it.peek().distanceSq })) { i, a ->
            subList(i + 1, size).mapTo(PriorityQueue(compareBy(Connection::distanceSq))) { Connection(a, it) }
                .ifEmpty { null }
        }.merge().take(limit)

    private fun <T : Any> PriorityQueue<PriorityQueue<T>>.merge() = sequence {
        while (isNotEmpty()) {
            val next = poll()
            if (next.isNotEmpty()) yield(next.poll())
            if (next.isNotEmpty()) add(next)
        }
    }

    private val junctions = LineParser {
        it.split(",").let { (x, y, z) -> Int3(x.toInt(), y.toInt(), z.toInt()) }
    }

    private inline fun List<Int3>.connectCircuits(
        maxConnections: Int = Int.MAX_VALUE,
        onLastConnection: (Connection) -> Unit = { }
    ) = buildList<MutableList<Int3>> {
        for (connection in connections(maxConnections)) {
            val ca = find { connection.a in it }
            val cb = find { connection.b in it }
            when {
                ca == null && cb == null -> add(mutableListOf(connection.a, connection.b))
                ca == null && cb != null -> cb += connection.a
                ca != null && cb == null -> ca += connection.b
                ca != null && cb != null && ca != cb -> {
                    remove(cb)
                    ca += cb
                    if (ca.size == this@connectCircuits.size) onLastConnection(connection)
                }
            }
        }
    }

    context(_: PuzzleInput)
    fun part1(): Int = junctions()
        .connectCircuits(if (lines.size < 1000) 10 else 1000)
        .map { it.size }.sortedDescending()
        .let { (a, b, c) -> a * b * c }

    context(_: PuzzleInput)
    fun part2(): Int {
        junctions().connectCircuits { (a, b) -> return a.x * b.x }
        error("not enough connections for single circuit")
    }
}

fun main() {
    context(test.forPuzzle(2025, 8)) {
        val a = Day08PriorityQueue.d.toList()
        val b = Day08SplitPriorityQueue.d.toList()
        a.zip(b) { a, b -> check(a == b) { "$a != $b" } }
    }
}

//    solveDay(
//    8,
//    warmup = aok.Warmup.auto(), runs = 10
//)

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
