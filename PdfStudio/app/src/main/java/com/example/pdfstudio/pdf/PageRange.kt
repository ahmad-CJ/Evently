package com.example.pdfstudio.pdf

/** Parses "1-3, 5, 8-10" into a sorted set of 0-based page indices. */
object PageRange {

    class PageRangeException(val kind: Kind, val a: Int = 0, val b: Int = 0, val text: String = "") :
        IllegalArgumentException(kind.name)

    enum class Kind { EMPTY, INVALID, OUT_OF_RANGE }

    fun parse(input: String, pageCount: Int): Set<Int> {
        val parts = input.split(',', ';', ' ').map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) throw PageRangeException(Kind.EMPTY)
        val result = sortedSetOf<Int>()
        for (part in parts) {
            val bits = part.split('-').map { it.trim() }
            val (from, to) = when (bits.size) {
                1 -> (bits[0].toIntOrNull() ?: invalid(part)).let { it to it }
                2 -> (bits[0].toIntOrNull() ?: invalid(part)) to (bits[1].toIntOrNull() ?: invalid(part))
                else -> invalid(part)
            }
            if (from > to) invalid(part)
            for (p in listOf(from, to)) {
                if (p < 1 || p > pageCount) throw PageRangeException(Kind.OUT_OF_RANGE, p, pageCount)
            }
            for (p in from..to) result.add(p - 1)
        }
        return result
    }

    private fun invalid(part: String): Nothing = throw PageRangeException(Kind.INVALID, text = part)
}
