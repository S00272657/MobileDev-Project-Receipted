package com.example.receipted.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.receipted.ReceiptedApplication
import com.example.receipted.logic.ReminderLogic
import kotlinx.coroutines.flow.first
import java.time.LocalDate

// the background job: reads the database, finds what needs a reminder, shows one notification
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as ReceiptedApplication
        val repository = app.container.repository
        val today = LocalDate.now()
        val messages = mutableListOf<String>()

        // bills, subscriptions and trials
        val payments = repository.getAllRecurring().first()
        for (payment in payments) {
            val due = ReminderLogic.billReminder(payment.name, LocalDate.ofEpochDay(payment.nextDueDate), today)
            if (due != null) messages.add(due)

            val trialEnd = payment.trialEndDate
            if (trialEnd != null) {
                val trial = ReminderLogic.trialReminder(payment.name, LocalDate.ofEpochDay(trialEnd), today)
                if (trial != null) messages.add(trial)
            }
        }

        // warranties
        val expenses = repository.getAllExpenses().first()
        for (expense in expenses) {
            val warrantyEnd = expense.warrantyEndDate
            if (warrantyEnd != null) {
                val warranty = ReminderLogic.warrantyReminder(expense.title, LocalDate.ofEpochDay(warrantyEnd), today)
                if (warranty != null) messages.add(warranty)
            }
        }

        if (messages.isNotEmpty()) {
            ReminderNotifications.show(applicationContext, messages)
        }
        return Result.success()
    }
}