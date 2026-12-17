package com.example.receipted.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExpenseValidatorTest {

    private val today = LocalDate.of(2026, 12, 17)

    // --- turning typed text into cents ---

    @Test
    fun parseAmountToCents_decimal_givesCents() {
        assertEquals(6420, ExpenseValidator.parseAmountToCents("64.20"))
    }

    @Test
    fun parseAmountToCents_spacesAround_stillWorks() {
        assertEquals(1200, ExpenseValidator.parseAmountToCents("  12 "))
    }

    @Test
    fun parseAmountToCents_notANumber_givesNull() {
        assertNull(ExpenseValidator.parseAmountToCents("abc"))
    }

    // --- turning cents back into text for the edit form ---

    @Test
    fun centsToText_normalAmount() {
        assertEquals("64.20", ExpenseValidator.centsToText(6420))
    }

    @Test
    fun centsToText_underOneEuro_padsWithZero() {
        assertEquals("0.05", ExpenseValidator.centsToText(5))
    }

    // --- validating the whole form ---

    @Test
    fun validate_allFieldsGood_isValid() {
        val errors = ExpenseValidator.validate("Coffee", "3.50", 1, today, today)
        assertTrue(errors.isValid)
    }

    @Test
    fun validate_blankTitle_showsTitleError() {
        val errors = ExpenseValidator.validate("", "3.50", 1, today, today)
        assertEquals("Enter a title", errors.title)
    }

    @Test
    fun validate_blankAmount_showsAmountError() {
        val errors = ExpenseValidator.validate("Coffee", "", 1, today, today)
        assertEquals("Enter an amount", errors.amount)
    }

    @Test
    fun validate_amountNotANumber_showsAmountError() {
        val errors = ExpenseValidator.validate("Coffee", "abc", 1, today, today)
        assertEquals("Enter a number, like 12.50", errors.amount)
    }

    @Test
    fun validate_zeroAmount_showsAmountError() {
        val errors = ExpenseValidator.validate("Coffee", "0", 1, today, today)
        assertEquals("Amount must be more than 0", errors.amount)
    }

    @Test
    fun validate_noCategory_showsCategoryError() {
        val errors = ExpenseValidator.validate("Coffee", "3.50", null, today, today)
        assertEquals("Choose a category", errors.category)
    }

    @Test
    fun validate_futureDate_showsDateError() {
        val errors = ExpenseValidator.validate("Coffee", "3.50", 1, today.plusDays(1), today)
        assertEquals("Date can't be in the future", errors.date)
    }
}
