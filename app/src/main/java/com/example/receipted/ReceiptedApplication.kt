package com.example.receipted

import android.app.Application
import com.example.receipted.data.AppContainer
import com.example.receipted.data.AppDataContainer
import com.example.receipted.work.ReminderNotifications
import com.example.receipted.work.ReminderScheduler

class ReceiptedApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)

        // set up notifications and the daily reminder check when the app starts
        ReminderNotifications.createChannel(this)
        ReminderScheduler.scheduleDaily(this)
    }
}