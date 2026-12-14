package com.example.receipted.logic

import java.time.LocalDate
import kotlin.math.roundToInt

// One error message per field; null means that field is fine.
data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val category: String? = null,
    val date: String? = null
) {
    val isValid: Boolean
        get() = title == null && amount == null && category == null && date == null
}

object ExpenseValidator {

    // "64.20" -> 6420. returns null if it isn't a number
    fun parseAmountToCents(text: String): Int? {
        val value = text.trim().toDoubleOrNull() ?: return null
        return (value * 100).roundToInt()
    }

    // 6420 -> "64.20", for filling the form when editing.
    // you get the whole euros then the second part is whats leftover (%)
    // "%02d".format = atleast 2 numbers, fill gaps with zeros
    fun centsToText(cents: Int): String = "${cents / 100}.${"%02d".format(cents % 100)}"

    fun validate(title: String, amountText: String, categoryId: Int?, date: LocalDate, today: LocalDate): ExpenseErrors {
        val cents = parseAmountToCents(amountText)
        return ExpenseErrors(
            title = if (title.isBlank()) "Enter a title" else null,
            amount = when {
                amountText.isBlank() -> "Enter an amount"
                cents == null -> "Enter a number, like 12.50"
                cents <= 0 -> "Amount must be more than 0"
                else -> null
            },
            category = if (categoryId == null) "Choose a category" else null,
            date = if (date.isAfter(today)) "Date can't be in the future" else null
        )
    }
}
