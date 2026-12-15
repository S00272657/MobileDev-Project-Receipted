package com.example.receipted.logic

import com.example.receipted.data.BillingCycle
import kotlin.math.roundToInt

object RecurringCalculator {

    // what a payment costs per month, so weekly, monthly and yearly payments can be added together
    // a year has 52 weeks, so a weekly payment costs 52 ÷ 12 times its amount each month
    fun monthlyCostCents(amountCents: Int, cycle: BillingCycle): Int {
        return when (cycle) {
            BillingCycle.Weekly -> (amountCents * 52 / 12.0).roundToInt()
            BillingCycle.Monthly -> amountCents
            BillingCycle.Yearly -> (amountCents / 12.0).roundToInt()
        }
    }
}