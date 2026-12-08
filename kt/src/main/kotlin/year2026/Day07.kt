package year2026

import aok.PuzzleInput
import aok.Warmup
import aok.lines
import aoksp.AoKSolution
import com.microsoft.z3.Context
import com.microsoft.z3.Status

@AoKSolution
object Day07 {
    data class Point(val x: Int, val y: Int) {
        override fun toString(): String = "$x,$y"
        operator fun plus(other: Point) = Point(x + other.x, y + other.y)
        operator fun div(const: Int) = Point(x / const, y / const)
    }

    sealed interface Instruction
    data class At(val location: Point) : Instruction
    data class Between(val a: String, val b: String) : Instruction
    data class Relative(val reference: String, val offset: Point) : Instruction

    fun parseInstruction(line: String) =
        when {
            " is at " in line -> line.split(" is at ", ",")
                .let { (it, x, y) -> it to At(Point(x.toInt(), y.toInt())) }

            " from " in line -> line.split(" is ", ",", " from ")
                .let { (it, dx, dy, ref) -> it to Relative(ref, Point(dx.toInt(), dy.toInt())) }

            " is between " in line -> line.split(" is between ", " and ")
                .let { (it, a, b) -> it to Between(a, b) }

            else -> error("unknown instruction: $line")
        }

    context(_: PuzzleInput)
    fun part1() = run {
        val instructions = lines.associate(::parseInstruction)
        fun eval(name: String): Point = when (val instruction = instructions.getValue(name)) {
            is At -> instruction.location
            is Relative -> eval(instruction.reference) + instruction.offset
            is Between -> (eval(instruction.a) + eval(instruction.b)) / 2
        }
        eval("SHOVEL")
    }

    context(_: PuzzleInput)
    fun part2() = run {
        val instructions = lines.associate(::parseInstruction)
        fun solve(axis: Point.() -> Int) = Context().run {
            with(mkSolver()) {
                operator fun String.not() = mkRealConst(this)
                for ((name, instruction) in instructions) instruction.apply {
                    when (this) {
                        is At -> mkEq(!name, mkInt(location.axis()))
                        is Between -> mkEq(mkMul(mkInt(2), !name), mkAdd(!a, !b))
                        is Relative -> mkEq(!name, mkAdd(!reference, mkInt(offset.axis())))
                    }.also { add(it) }
                }
                check(check() == Status.SATISFIABLE)
                model.eval(!"X", true).toString()
            }
        }
        "${solve(Point::x)},${solve(Point::y)}"
    }
}

private val example = """
    A is at 10606,13707
    B is +17,-161 from A
    C is -91,+60 from D
    E is at 10379,13888
    G is +0,-0 from H
    SHOVEL is between F and C
    F is at 9960,13817
    D is between E and B
""".trimIndent().let(PuzzleInput::of)

fun main() = solveDay(7, warmup = Warmup.auto())// { _, _ -> example }
