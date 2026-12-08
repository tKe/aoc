package year2026

import aok.PuzDSL
import aoksp.AoKSolution
import utils.bfs

@AoKSolution
object Day06 : PuzDSL({
    val parser = parser {
        val wires = lines.flatMap {
            val (from, tos) = it.split("-")
            tos.split(",").map { to -> from.toInt() to to.toInt() }
        }
        (wires + wires.map { it.second to it.first })
            .distinct()
            .groupBy({ it.first }, { it.second })
    }

    fun Map<Int, List<Int>>.dist(a: Int, b: Int) = bfs(a, b::equals, moves = ::getValue)

    part1(parser) { connections ->
        val corners = connections.filterValues { it.size == 2 }.keys
        val size = corners.drop(1).minOf { connections.dist(it, corners.first()) }

        connections.keys.single { corners.all { c -> connections.dist(c, it) == size } }
    }

    part2(parser) { connections ->
        val corners = connections.filterValues { it.size == 2 }.keys
        val size = corners.drop(1).minOf { connections.dist(it, corners.first()) }

        val sides = connections.filterValues { it.size == 3 }.keys.groupBy { edge ->
            for (a in corners) for (b in corners) if (a != b) {
                if (connections.dist(a, edge) + connections.dist(edge, b) == size) {
                    return@groupBy minOf(a, b) to maxOf(a, b)
                }
            }
            error("no corner pair found for edge")
        }.values

        fun findCoordinate(label: Int, vararg knownValues: Pair<Int, Int>): Int {
            for (side in sides) {
                fun coordinate(n: Int) = side.minOf { connections.dist(n, it) }
                fun Pair<Int, Int>.offset() = let { (label, coordinate) -> coordinate - coordinate(label) }
                var offset = knownValues.first().offset()
                if (knownValues.all { it.offset() == offset }) return coordinate(label) + offset
            }
            error("no edge found matching known coordinates")
        }

        val x = findCoordinate(2026, 1 to 47, 2 to 29, 3 to 56)
        val y = findCoordinate(2026, 1 to 30, 2 to 59, 3 to 35)
        "$x,$y"
    }
})

fun main() = solveDay(6, warmup = aok.Warmup.auto())
