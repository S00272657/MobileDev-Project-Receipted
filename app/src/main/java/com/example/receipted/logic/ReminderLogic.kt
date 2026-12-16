package com.example.receipted.logic

import java.time.LocalDate

object ReminderLogic {

    // how many days ahead each kind of reminder starts
    const val BILL_DAYS = 3
    const val TRIAL_DAYS = 2
    const val WARRANTY_DAYS = 30

    private fun daysLeft(date: LocalDate, today: LocalDate): Long = date.toEpochDay() - today.toEpochDay()

    // bills and subscriptions due within 3 days, or already overdue
    fun billReminder(name: String, dueDate: LocalDate, today: LocalDate): String? {
        if (daysLeft(dueDate, today) > BILL_DAYS) return null
        return "$name: ${StatusCalculator.dueText(dueDate, today)}"
    }

    // trials ending within 2 days, nothing once the trial is over
    fun trialReminder(name: String, trialEnd: LocalDate, today: LocalDate): String? {
        val days = daysLeft(trialEnd, today)
        if (days < 0 || days > TRIAL_DAYS) return null
        return "$name: ${StatusCalculator.trialText(trialEnd, today)}"
    }

    // warranties ending within 30 days, nothing once it has expired
    fun warrantyReminder(title: String, warrantyEnd: LocalDate, today: LocalDate): String? {
        val days = daysLeft(warrantyEnd, today)
        if (days < 0 || days > WARRANTY_DAYS) return null
        return "$title: warranty ends ${StatusCalculator.inDaysText(warrantyEnd, today)}"
    }
}