package com.example.todoapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    fun isToday(millis: Long?): Boolean {
        if (millis == null) return true
        val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return format.format(Date(millis)) == format.format(Date())
    }

    fun isUpcoming(millis: Long?): Boolean {
        if (millis == null) return false
        val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return format.format(Date(millis)) > format.format(Date())
    }

    fun isOverdue(millis: Long?): Boolean {
        if (millis == null) return false
        val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return format.format(Date(millis)) < format.format(Date())
    }

    fun isSameDay(millis1: Long?, millis2: Long?): Boolean {
        if (millis1 == null || millis2 == null) return false
        val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return format.format(Date(millis1)) == format.format(Date(millis2))
    }
}