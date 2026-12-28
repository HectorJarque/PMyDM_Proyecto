package com.example.fbcv.ui.screens.clubs

// Los meses se manejan como texto "aaaa-mm": java.time pide Android 8 y la app admite Android 7.

private val MONTH_NAMES = listOf(
    "ENERO", "FEBRERO", "MARZO", "ABRIL", "MAYO", "JUNIO",
    "JULIO", "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE", "DICIEMBRE"
)

fun shiftMonth(month: String, by: Int): String {
    val (year, number) = month.split("-").map { it.toInt() }
    val total = year * 12 + (number - 1) + by
    return "%04d-%02d".format(total / 12, total % 12 + 1)
}

fun monthName(month: String): String =
    "${MONTH_NAMES[month.substring(5, 7).toInt() - 1]} ${month.substring(0, 4)}"

/** "2026-11-08" -> "08/11/2026" */
fun displayDate(date: String): String = date.split("-").reversed().joinToString("/")
