package com.example.receipted.logic

import java.time.LocalDate

data class RecurringErrors(
    val name: String? = null,
    val amount: String? = null,
    val trialEndDate: String? = null
) {
    val isValid: Boolean
        get() = name == null && amount == null && trialEndDate == null
}

object RecurringValidator {

    fun validate(name: String, amountText: String, hasTrial: Boolean, trialEndDate: LocalDate, today: LocalDate): RecurringErrors {
        val cents = ExpenseValidator.parseAmountToCents(amountText)
        return RecurringErrors(
            name = if (name.isBlank()) "Enter a name" else null,
            amount = when {
                amountText.isBlank() -> "Enter an amount"
                cents == null -> "Enter a number, like 9.99"
                cents <= 0 -> "Amount must be more than 0"
                else -> null
            },
            trialEndDate = if (hasTrial && trialEndDate.isBefore(today)) "Trial end date can't be in the past" else null
        )
    }
}