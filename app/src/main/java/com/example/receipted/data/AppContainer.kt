package com.example.receipted.data

import android.content.Context

interface AppContainer {
    val repository: ReceiptedRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val repository: ReceiptedRepository by lazy {
        val db = ReceiptedDatabase.getDatabase(context)
        OfflineReceiptedRepository(
            db,
            db.categoryDao(), db.expenseDao(), db.receiptPhotoDao(), db.recurringPaymentDao()
        )
    }
}