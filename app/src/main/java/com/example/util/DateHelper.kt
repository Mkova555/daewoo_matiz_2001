package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateHelper {
    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    fun todayIso(): String {
        return isoFormat().format(Calendar.getInstance().time)
    }

    fun addDays(iso: String, days: Int): String {
        val cal = parseNoonCalendar(iso) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat().format(cal.time)
    }

    fun daysBetween(fromIso: String, toIso: String): Int {
        val from = parseNoonCalendar(fromIso) ?: return 0
        val to = parseNoonCalendar(toIso) ?: return 0
        val diffMillis = to.timeInMillis - from.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()
    }

    fun formatHrDate(iso: String): String {
        val parts = iso.split("-")
        if (parts.size != 3) return iso
        return "${parts[2]}.${parts[1]}.${parts[0]}."
    }

    private fun parseNoonCalendar(iso: String): Calendar? {
        return try {
            val date = isoFormat().parse(iso.trim()) ?: return null
            Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }
}
