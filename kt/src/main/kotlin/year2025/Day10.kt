@file:OptIn(ExperimentalUnsignedTypes::class)
@file:Suppress("DuplicatedCode")

package year2025

import aok.LineParser
import aok.PuzzleInput
import aoksp.AoKSolution
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.IntNum
import com.microsoft.z3.IntSort
import com.microsoft.z3.Optimize
import com.microsoft.z3.Status
import utils.IntBitSet
import utils.bfs
import utils.dijkstra
import utils.splitInts
import year2023.CachedDeepRecursiveFunction
import year2025.Day10.Joltages
import year2025.Day10.Lights

fun main() = solveDay(
    10,
//    warmup = aok.Warmup.auto(),
)// { _ , _ -> PuzzleInput.of("[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}") }

@AoKSolution
object Day10 {
    data class Machine(
        val lights: Lights,
        val buttons: List<Lights>,
        val joltages: Joltages,
    ) {
        fun lightShow(lit: (lights: Lights, pressed: List<Lights>) -> Unit) {
            fun visit(lights: Lights = Lights(0), pressed: List<Lights> = emptyList(), idx: Int = 0) {
                if (idx == buttons.size) lit(lights, pressed)
                else {
                    val button = buttons[idx]
                    visit(lights, pressed, idx + 1)
                    visit(lights xor button, pressed + button, idx + 1)
                }
            }
            visit()
        }

        fun lightShow() = buildList { lightShow { lights, pressed -> add(pressed to lights) } }
    }

    class Joltages(val values: IntArray) {
        inline val size: Int get() = values.size
        operator fun divAssign(value: Int) {
            for (index in values.indices) values[index] /= value
        }

        operator fun minusAssign(other: Joltages) {
            for (it in values.indices) values[it] = values[it] - other.values[it]
        }

        override fun equals(other: Any?): Boolean = other is Joltages && values.contentEquals(other.values)
        override fun hashCode(): Int = values.contentHashCode()
    }


    @JvmInline
    value class Lights(val lit: IntBitSet) {
        infix fun xor(other: Lights) = Lights(lit xor other.lit)
        inline val count get() = lit.size

        companion object {
            operator fun invoke(value: Int) = Lights(IntBitSet(value))
            operator fun invoke(elements: Iterable<Int>) = Lights(IntBitSet(elements))
        }
    }

    val machines = LineParser { line ->
        val (lights, buttons, joltages) = line.split(" ")
            .let { Triple(it.first(), it.subList(1, it.lastIndex), it.last()) }
        fun CharSequence.indices(predicate: (Char) -> Boolean) =
            mapIndexedNotNull { index, t -> index.takeIf { predicate(t) } }

        Machine(
            lights = Lights(lights.removeSurrounding("[", "]").indices { it == '#' }),
            buttons = buttons.map<String, Lights> { s -> Lights(s.removeSurrounding("(", ")").splitInts(',')) },
            joltages = Joltages(joltages.removeSurrounding("{", "}").splitInts(',').toIntArray()),
        )
    }

    context(_: PuzzleInput)
    fun part1() =
        machines().sumOf { machine ->
            var min = Int.SIZE_BITS
            machine.lightShow { lit, pressed ->
                if (lit == machine.lights && pressed.size < min) min = pressed.size
            }
            min
        }

    context(_: PuzzleInput)
    fun part2() = machines().sumOf { machine ->
        // map of how to reach each light pattern by possible button combinations
        val presses: Map<Lights, List<Pair<Int, Joltages>>> = buildMap<_, MutableList<Pair<Int, Joltages>>> {
            machine.lightShow { lights, pressed ->
                val buttonCount = pressed.size
                val joltage = Joltages(IntArray(machine.joltages.size) { idx ->
                    pressed.count { idx in it.lit }
                })
                getOrPut(lights, ::mutableListOf).add(buttonCount to joltage)
            }
        }

        DeepRecursiveFunction<Joltages, Int?> { rem ->
            if (rem.values.all { it == 0 }) 0 else {
                var odds = IntBitSet(0)
                rem.values.forEachIndexed { index, i -> if (i and 1 == 1) odds += index }
                presses[Lights(odds)]?.mapNotNull { (buttonPresses, joltageImpact) ->
                    val next = Joltages(rem.values.copyOf())
                    // press the buttons
                    next -= joltageImpact
                    if (next.values.any { it < 0 }) return@mapNotNull null // not possible
                    // after pressing the buttons we've removed any odd joltages
                    // so we can safely halve all joltages
                    next /= 2
                    callRecursive(next)?.let { 2 * it + buttonPresses }
                }?.minOrNull()
            }
        }(machine.joltages) ?: error("no solution for $machine")
    }
}

@AoKSolution
object Day10Dijkstra {
    context(_: PuzzleInput)
    fun part1() = Day10.machines().sumOf { machine ->
        machine.lightShow()
            .filter { (_, lights) -> lights == machine.lights }
            .minOf { (pressed, _) -> pressed.size }
    }

    context(_: PuzzleInput)
    fun part2() = Day10.machines().sumOf { machine ->
        val lightMap: Map<Lights, List<Pair<Int, Joltages>>> = buildMap<_, MutableList<Pair<Int, Joltages>>> {
            machine.lightShow { lights, pressed ->
                val buttonCount = pressed.size
                val joltage = Joltages(IntArray(machine.joltages.size) { idx ->
                    pressed.count { idx in it.lit }
                })
                getOrPut(lights, ::mutableListOf).add(buttonCount to joltage)
            }
        }

        data class SearchState(
            val dist: Int = 0,
            val factor: Int = 1,
            val values: IntArray = machine.joltages.values.copyOf()
        ) {
            override fun equals(other: Any?): Boolean {
                if (this === other) return true
                if (javaClass != other?.javaClass) return false

                other as SearchState

                if (dist != other.dist) return false
                if (factor != other.factor) return false
                if (!values.contentEquals(other.values)) return false

                return true
            }

            override fun hashCode(): Int {
                var result = dist
                result = 31 * result + factor
                result = 31 * result + values.contentHashCode()
                return result
            }

        }
        dijkstra(SearchState(), { it.values.all { v -> v == 0 } }, { it.dist }) { (dist, factor, joltages) ->
            println(joltages.contentToString())
            var odds = IntBitSet(0)
            joltages.forEachIndexed { index, i -> if (i and 1 == 1) odds += index }

            lightMap[Lights(odds)].orEmpty().mapNotNull { (count, impact) ->
                SearchState(dist + count, factor * 2,
                    IntArray(joltages.size) { (joltages[it] - impact.values[it]) / 2 })
                    .takeUnless { it.values.any { v -> v < 0 } }
            }
        }.let { it.factor * it.dist }
    }
}

@AoKSolution
object Day10Z3 {
    private val machines = LineParser { line ->
        val parts = line.split(" ")
        val lights = parts.first().removeSurrounding("[", "]").reversed()
            .fold(0) { acc, ch -> acc shl 1 or if (ch == '#') 1 else 0 }
        val buttons = parts.subList(1, parts.lastIndex)
            .map { s -> s.removeSurrounding("(", ")").splitInts(',').fold(0) { acc, i -> acc or (1 shl i) } }
        val joltage = parts.last().removeSurrounding("{", "}").splitInts(',')
        Triple(lights, buttons, joltage)
    }

    context(_: PuzzleInput)
    fun part1() =
        machines().sumOf { (lights, buttons) ->
            bfs(0, lights::equals) { buttons.map(it::xor) }
        }

    context(_: PuzzleInput)
    fun part2() =
        machines().sumOf { (_, buttons, joltages) ->
            withZ3 {
                val buttonPresses = buttons.withIndex().associate { (idx, button) -> button to mkIntConst("p$idx") }
                val totalPresses = mkAdd(*buttonPresses.values.toTypedArray())
                fun sumPresses(idx: Int) =
                    mkAdd(*buttonPresses.filterKeys { it ushr idx and 1 == 1 }.values.toTypedArray())

                minimizeInt(totalPresses) {
                    // such that each joltage is the sum of presses of matching buttons
                    for ((i, joltage) in joltages.withIndex()) Add(mkEq(sumPresses(i), mkInt(joltage)))
                    // and that all presses are non-negative
                    for (it in buttonPresses) Add(mkLe(mkInt(0), it.value))
                }
            }
        }

    inline fun <A> withZ3(f: Context.() -> A): A = Context().use { f(it) }
    inline fun Context.minimizeInt(target: Expr<IntSort>, constraints: Optimize.() -> Unit): Int = with(mkOptimize()) {
        val result = MkMinimize(target)
        constraints()
        check(Check() == Status.SATISFIABLE) { "constraints not satisfiable" }
        (result.value as IntNum).int
    }
}
