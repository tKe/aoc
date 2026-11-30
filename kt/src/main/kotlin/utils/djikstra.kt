package utils

import java.util.*

inline fun <T: Any, C: Comparable<C>> dijkstra(
    start: T,
    isEnd: (T) -> Boolean,
    crossinline cost: (T) -> C,
    crossinline choices: (T) -> Iterable<T>
): T {
    val bests = mutableMapOf<T, C>()
    val pending = PriorityQueue<T>(compareBy { cost(it) })
    pending += start
    while(pending.isNotEmpty()) {
        val current = pending.poll()
        if(isEnd(current)) return current
        for(next in choices(current)) {
            val c = cost(next)
            if(next !in bests || bests[next]!! > c){
                bests[next] = c
                pending += next
            }
        }
    }
    error("no route")
}
