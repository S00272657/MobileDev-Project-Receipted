package com.example.receipted.logic

import java.time.LocalDate

enum class WarrantyStatus(val label: String) {
    Ok("OK"),
    EndingSoon("Ending soon"),
    Expired("Expired")
}

object StatusCalculator {

    // Expired if the date has passed, Ending soon if it's within 30 days, otherwise OK
    fun warrantyStatus(endDate: LocalDate, today: LocalDate): WarrantyStatus {
        if (endDate.isBefore(today)) return WarrantyStatus.Expired
        if (endDate.isAfter(today.plusDays(30))) return WarrantyStatus.Ok
        return WarrantyStatus.EndingSoon
    }


    // "Due today", "Due tomorrow", "Due in X days" or "Overdue"
    fun dueText(dueDate: LocalDate, today: LocalDate): String {
        val days = dueDate.toEpochDay() - today.toEpochDay()
        return when {
            days < 0 -> "Overdue"
            days == 0L -> "Due today"
            days == 1L -> "Due tomorrow"
            else -> "Due in $days days"
        }
    }

    // text for the trial chip, or null if there's no trial or it has already ended
    fun trialText(trialEndDate: LocalDate?, today: LocalDate): String? {
        if (trialEndDate == null) return null
        val days = trialEndDate.toEpochDay() - today.toEpochDay()
        return when {
            days < 0 -> null
            days == 0L -> "Trial ends today"
            days == 1L -> "Trial ends tomorrow"
            else -> "Trial ends in $days days"
        }
    }

    // "overdue", "today", "tomorrow" or "in X days"
    fun inDaysText(date: LocalDate, today: LocalDate): String {
        val days = date.toEpochDay() - today.toEpochDay()
        return when {
            days < 0 -> "overdue"
            days == 0L -> "today"
            days == 1L -> "tomorrow"
            else -> "in $days days"
        }
    }
}