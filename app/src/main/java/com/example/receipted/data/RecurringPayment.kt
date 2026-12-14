package com.example.receipted.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RecurringType { Bill, Subscription }
enum class BillingCycle { Weekly, Monthly, Yearly }

@Entity(tableName = "recurring_payments")
data class RecurringPayment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val amountCents: Int,
    val type: RecurringType,
    val cycle: BillingCycle,
    val nextDueDate: Long,
    val trialEndDate: Long? = null
)