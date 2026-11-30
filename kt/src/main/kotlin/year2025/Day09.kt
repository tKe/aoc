package year2025

import aok.PuzzleInput
import aok.lines
import aoksp.AoKSolution

@AoKSolution
object Day09 {
    data class Pt(val x: Long, val y: Long) {
        constructor(s: String) : this(s.substringBefore(',').toLong(), s.substringAfter(',').toLong())
    }

    data class Rect(val l: Long, val r: Long, val t: Long, val b: Long) {
        constructor(a: Pt, b: Pt) : this(minOf(a.x, b.x), maxOf(a.x, b.x), minOf(a.y, b.y), maxOf(a.y, b.y))
        val area = (r - l + 1) * (b - t + 1)
        fun overlapsMiddle(other: Rect) =
            r > other.l && l < other.r && b > other.t && t < other.b
    }

    inline fun <T, R> List<T>.mapPairs(transform: (T, T) -> R) = let { src ->
        buildList { src.forEachIndexed { i, a -> src.subList(0, i).mapTo(this) { transform(a, it) } } }
    }

    context(_: PuzzleInput)
    fun part1() = lines.map(::Pt).mapPairs(::Rect).maxOf(Rect::area)

    context(_: PuzzleInput)
    fun part2() = run {
        val redTiles = lines.map(::Pt)
        val edgeRectangles = redTiles.plusElement(redTiles.first()).zipWithNext(::Rect)
        redTiles.mapPairs(::Rect)
            .sortedByDescending(Rect::area)
            .first { it -> edgeRectangles.none { other -> other.overlapsMiddle(it) } }
            .area
    }
}

fun main() =
    solveDay(9, warmup = aok.Warmup.auto(), runs = 10)
