package com.example.expense_tracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Month bucketing helpers. The "current month" is whatever month `now` falls in,
 * so when the calendar rolls over, last month's entries automatically stop being
 * current and become history — no migration step required.
 */
object MonthUtils {

    private val labelFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val shortLabelFormat = SimpleDateFormat("MMM", Locale.getDefault())

    /** (year, 0-based month) for a timestamp. */
    fun yearMonth(timestamp: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun currentYearMonth(): Pair<Int, Int> = yearMonth(System.currentTimeMillis())

    /** A monotonically increasing index so months can be compared/sorted. */
    fun ordinal(year: Int, month: Int): Int = year * 12 + month

    fun isInCurrentMonth(timestamp: Long): Boolean = yearMonth(timestamp) == currentYearMonth()

    fun label(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return labelFormat.format(cal.time)
    }

    /** Short month name for chart axes, e.g. "Jun". */
    fun shortLabel(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return shortLabelFormat.format(cal.time)
    }
}
