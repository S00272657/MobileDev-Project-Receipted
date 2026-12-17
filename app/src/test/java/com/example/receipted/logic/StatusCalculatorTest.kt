package com.example.receipted.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatusCalculatorTest {

    private val today = LocalDate.of(2026, 12, 17)

    // --- warranty badge ---

    @Test
    fun warrantyStatus_datePassed_isExpired() {
        assertEquals(WarrantyStatus.Expired, StatusCalculator.warrantyStatus(today.minusDays(1), today))
    }

    @Test
    fun warrantyStatus_endsToday_isEndingSoon() {
        assertEquals(WarrantyStatus.EndingSoon, StatusCalculator.warrantyStatus(today, today))
    }

    @Test
    fun warrantyStatus_exactly30DaysLeft_isEndingSoon() {
        assertEquals(WarrantyStatus.EndingSoon, StatusCalculator.warrantyStatus(today.plusDays(30), today))
    }

    @Test
    fun warrantyStatus_31DaysLeft_isOk() {
        assertEquals(WarrantyStatus.Ok, StatusCalculator.warrantyStatus(today.plusDays(31), today))
    }

    // --- due text on bills ---

    @Test
    fun dueText_pastDate_isOverdue() {
        assertEquals("Overdue", StatusCalculator.dueText(today.minusDays(1), today))
    }

    @Test
    fun dueText_today() {
        assertEquals("Due today", StatusCalculator.dueText(today, today))
    }

    @Test
    fun dueText_tomorrow() {
        assertEquals("Due tomorrow", StatusCalculator.dueText(today.plusDays(1), today))
    }

    @Test
    fun dueText_fiveDays() {
        assertEquals("Due in 5 days", StatusCalculator.dueText(today.plusDays(5), today))
    }

    // --- trial chip ---

    @Test
    fun trialText_noTrial_isNull() {
        assertNull(StatusCalculator.trialText(null, today))
    }

    @Test
    fun trialText_trialOver_isNull() {
        assertNull(StatusCalculator.trialText(today.minusDays(1), today))
    }

    @Test
    fun trialText_endsToday() {
        assertEquals("Trial ends today", StatusCalculator.trialText(today, today))
    }

    @Test
    fun trialText_threeDays() {
        assertEquals("Trial ends in 3 days", StatusCalculator.trialText(today.plusDays(3), today))
    }

    // --- coming up text ---

    @Test
    fun inDaysText_sevenDays() {
        assertEquals("in 7 days", StatusCalculator.inDaysText(today.plusDays(7), today))
    }

    @Test
    fun inDaysText_pastDate_isOverdue() {
        assertEquals("overdue", StatusCalculator.inDaysText(today.minusDays(3), today))
    }
}
