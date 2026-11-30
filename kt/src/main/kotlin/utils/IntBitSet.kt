package utils

@JvmInline
value class IntBitSet(private val set: Int) : Set<Int> {
    constructor(elements: Iterable<Int>) : this(elements.fold(IntBitSet(0), IntBitSet::plus).set)

    override val size: Int get() = set.countOneBits()

    override fun isEmpty(): Boolean = set == 0

    override fun contains(element: Int): Boolean = element in 0..<Int.SIZE_BITS && 1 shl element and set != 0

    override fun iterator(): IntIterator = IntBitIterator(set)

    override fun containsAll(elements: Collection<Int>): Boolean =
        elements.all { contains(it) }

    operator fun plus(element: Int): IntBitSet {
        require(element in 0..<Int.SIZE_BITS) { "element out of range for IntBitSet" }
        return IntBitSet(1 shl element or set)
    }

    operator fun minus(element: Int) = IntBitSet((1 shl element).inv() and set)

    infix fun xor(other: IntBitSet) = IntBitSet(set xor other.set)
    infix fun plus(other: IntBitSet) = IntBitSet(set or other.set)
    infix fun minus(other: IntBitSet) = IntBitSet(set and other.set.inv())
}

class IntBitIterator(bits: Int) : IntIterator() {
    var at = bits.countTrailingZeroBits()
    var rem = bits ushr at
    override fun hasNext(): Boolean = rem != 0
    override fun nextInt(): Int = at.also {
        val shift = (rem ushr 1).countTrailingZeroBits() + 1
        at += shift
        rem = rem ushr shift
    }
}

class LongBitIterator(bits: Long) : IntIterator() {
    var rem = bits
    var at = rem.countTrailingZeroBits()
    override fun hasNext(): Boolean = rem != 0L
    override fun nextInt(): Int = at.also {
        val shift = (rem ushr 1).countTrailingZeroBits() + 1
        at += shift
        rem = rem ushr shift
    }
}

fun main() {
    val set = IntBitSet(0b101100)
    set.onEach(::println)
    (0..53).filter(set::contains).forEach(::println)
}
