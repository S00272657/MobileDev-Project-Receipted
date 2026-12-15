package com.example.receipted.logic

import com.example.receipted.data.Expense
import kotlin.math.roundToInt

object BudgetCalculator {

    // add up spending per category: category id -> total cents
    fun totalsByCategory(expenses: List<Expense>): Map<Int, Int> {
        val totals = mutableMapOf<Int, Int>()
        for (expense in expenses) {
            val soFar = totals[expense.categoryId] ?: 0
            totals[expense.categoryId] = soFar + expense.amountCents
        }
        return totals
    }

    // how much of the budget is used, as a whole percentage. A 0eur budget counts as 0%.
    fun percentUsed(spentCents: Int, budgetCents: Int): Int {
        if (budgetCents <= 0) return 0
        return (spentCents * 100.0 / budgetCents).roundToInt()
    }

    fun isOverBudget(spentCents: Int, budgetCents: Int): Boolean {
        return budgetCents > 0 && spentCents > budgetCents
    }
}