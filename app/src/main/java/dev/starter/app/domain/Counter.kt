package dev.starter.app.domain

enum class Appearance(val key: String) {
    System("system"), Light("light"), Dark("dark");

    companion object {
        fun from(key: String?) = entries.firstOrNull { it.key == key } ?: System
    }
}

data class Snapshot(
    val total: Int = 0,
    val appearance: Appearance = Appearance.System,
    val introduced: Boolean = false,
)

fun nextTotal(total: Int, delta: Int): Int =
    (total.toLong() + delta).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

fun formatTotal(total: Int, persian: Boolean): String =
    if (!persian) total.toString()
    else total.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
