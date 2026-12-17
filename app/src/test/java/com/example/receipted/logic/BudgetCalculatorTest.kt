package com.example.receipted.logic

import com.example.receipted.data.Expense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

    // make an expense where only the category and amount matter
    private fun expense(categoryId: Int, amountCents: Int) =
        Expense(title = "Test", amountCents = amountCents, date = 0, categoryId = categoryId)

    @Test
    fun totalsByCategory_addsUpEachCategory() {
        val expenses = listOf(expense(1, 1000), expense(1, 500), expense(2, 200))
        val totals = BudgetCalculator.totalsByCategory(expenses)
        assertEquals(1500, totals[1])
        assertEquals(200, totals[2])
    }

    @Test
    fun totalsByCategory_noExpenses_isEmpty() {
        assertTrue(BudgetCalculator.totalsByCategory(emptyList()).isEmpty())
    }

    @Test
    fun percentUsed_half() {
        assertEquals(50, BudgetCalculator.percentUsed(5000, 10000))
    }

    @Test
    fun percentUsed_overBudget_goesPast100() {
        assertEquals(150, BudgetCalculator.percentUsed(15000, 10000))
    }

    @Test
    fun percentUsed_zeroBudget_isZero() {
        assertEquals(0, BudgetCalculator.percentUsed(500, 0))
    }

    @Test
    fun isOverBudget_oneCentOver_isTrue() {
        assertTrue(BudgetCalculator.isOverBudget(10001, 10000))
    }

    @Test
    fun isOverBudget_exactlyOnBudget_isFalse() {
        assertFalse(BudgetCalculator.isOverBudget(10000, 10000))
    }

    @Test
    fun isOverBudget_zeroBudget_isFalse() {
        assertFalse(BudgetCalculator.isOverBudget(500, 0))
    }
}
