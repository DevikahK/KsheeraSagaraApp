package com.dairy.ksheera.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    fun getCurrentMonth(): String {
        val cal = Calendar.getInstance()
        return String.format("%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1)
    }

    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDateForDisplay(date: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val displaySdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            displaySdf.format(sdf.parse(date)!!)
        } catch (e: Exception) { date }
    }

    fun formatMonthForDisplay(month: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val displaySdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            displaySdf.format(sdf.parse(month)!!)
        } catch (e: Exception) { month }
    }

    fun getMonthFromDate(date: String): String {
        return if (date.length >= 7) date.substring(0, 7) else getCurrentMonth()
    }

    fun getPreviousMonth(month: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val cal = Calendar.getInstance()
            cal.time = sdf.parse(month)!!
            cal.add(Calendar.MONTH, -1)
            sdf.format(cal.time)
        } catch (e: Exception) { month }
    }

    fun getNextMonth(month: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val cal = Calendar.getInstance()
            cal.time = sdf.parse(month)!!
            cal.add(Calendar.MONTH, 1)
            sdf.format(cal.time)
        } catch (e: Exception) { month }
    }
}