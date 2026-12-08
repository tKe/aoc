package year2026

import aok.InputProvider
import aok.PuzDSL
import aoksp.AoKSolution

@AoKSolution
object Day02 : PuzDSL({
    val waypoints = "roygbv"
    part1 {
        var ofs = 0
        var len = 0
        input.forEach {
            val next = waypoints.indexOf(it, ofs + 1)
            if (next == -1) {
                len += (6 - ofs)
                ofs = waypoints.indexOf(it)
                len += ofs
            } else {
                len += next - ofs
                ofs = next
            }
        }
        len
    }

    fun String.dist(a: Char, b: Char): Int =
        (indexOf(b) - indexOf(a)).let { if (it > 0) it else it + length }

    part1 { input.fold('r' to 0) { (at, dist), next -> next to dist + waypoints.dist(at, next) }.second }
    part2 {
        val counts = input.groupingBy { it }.eachCount()
        val order = waypoints.first() + waypoints.drop(1).reversed()
        order.fold('r' to 0) { (at, dist), next ->
            when (next) {
                in counts -> next to dist + (waypoints.dist(at, next) + (counts.getValue(next) - 1) * 6)
                else -> at to dist
            }
        }.second
    }
})

@AoKSolution
object Day02Test : PuzDSL ({
  part2 { input.trim().length * 6 - 5 }
})

fun main() = solveDay(
    2,
    input = InputProvider.raw("groovyyoyo"),
)
