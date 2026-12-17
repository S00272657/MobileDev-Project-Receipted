package com.example.receipted.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RecurringValidatorTest {

    private val today = LocalDate.of(2026, 12, 17)

    @Test
    fun validate_allGood_isValid() {
        assertTrue(RecurringValidator.validate("Netflix", "9.99", false, today, today).isValid)
    }

    @Test
    fun validate_blankName_showsNameError() {
        assertEquals("Enter a name", RecurringValidator.validate("", "9.99", false, today, today).name)
    }

    @Test
    fun validate_zeroAmount_showsAmountError() {
        assertEquals("Amount must be more than 0", RecurringValidator.validate("Netflix", "0", false, today, today).amount)
    }

    @Test
    fun validate_trialInPast_showsTrialError() {
        val errors = RecurringValidator.validate("Netflix", "9.99", true, today.minusDays(1), today)
        assertEquals("Trial end date can't be in the past", errors.trialEndDate)
    }

    @Test
    fun validate_pastDateButTrialOff_noTrialError() {
        assertNull(RecurringValidator.validate("Netflix", "9.99", false, today.minusDays(1), today).trialEndDate)
    }
}
