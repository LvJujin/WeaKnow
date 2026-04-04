package me.ljj.weaknow.core.extension

inline fun <T> List<T>.indexOfFirstIndexed(
    startIndex: Int,
    predicate: (T) -> Boolean
): Int {
    for (i in startIndex until size) {
        if (predicate(this[i])) {
            return i
        }
    }
    return -1
}