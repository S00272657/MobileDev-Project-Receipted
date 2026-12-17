package com.example.receipted.logic

import com.example.receipted.data.BillingCycle
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RecurringCalculatorTest {

    // --- monthly cost for the "per month" total ---

    @Test
    fun monthlyCost_monthly_staysTheSame() {
        assertEquals(999, RecurringCalculator.monthlyCostCents(999, BillingCycle.Monthly))
    }

    @Test
    fun monthlyCost_yearly_dividedBy12() {
        assertEquals(1000, RecurringCalculator.monthlyCostCents(12000, BillingCycle.Yearly))
    }

    @Test
    fun monthlyCost_weekly_times52Over12() {
        // 10.00 a week x 52 / 12 = 43.33 a month
        assertEquals(4333, RecurringCalculator.monthlyCostCents(1000, BillingCycle.Weekly))
    }

    // --- next due date after mark as paid ---

    @Test
    fun nextDueDate_weekly_addsSevenDays() {
        assertEquals(
            LocalDate.of(2026, 12, 24),
            RecurringCalculator.nextDueDate(LocalDate.of(2026, 12, 17), BillingCycle.Weekly)
        )
    }

    @Test
    fun nextDueDate_monthly_addsOneMonth() {
        assertEquals(
            LocalDate.of(2027, 1, 17),
            RecurringCalculator.nextDueDate(LocalDate.of(2026, 12, 17), BillingCycle.Monthly)
        )
    }

    @Test
    fun nextDueDate_monthlyFrom31st_goesToEndOfFebruary() {
        assertEquals(
            LocalDate.of(2027, 2, 28),
            RecurringCalculator.nextDueDate(LocalDate.of(2027, 1, 31), BillingCycle.Monthly)
        )
    }

    @Test
    fun nextDueDate_yearly_addsOneYear() {
        assertEquals(
            LocalDate.of(2027, 12, 17),
            RecurringCalculator.nextDueDate(LocalDate.of(2026, 12, 17), BillingCycle.Yearly)
        )
    }
}
