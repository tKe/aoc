package utils

operator fun <T> ((T) -> Boolean).contains(t: T) = this(t)
