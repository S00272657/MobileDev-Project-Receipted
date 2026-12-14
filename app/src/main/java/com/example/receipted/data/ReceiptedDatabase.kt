package com.example.receipted.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Category::class, Expense::class, ReceiptPhoto::class, RecurringPayment::class],
    version = 1,
    exportSchema = false
)
abstract class ReceiptedDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun receiptPhotoDao(): ReceiptPhotoDao
    abstract fun recurringPaymentDao(): RecurringPaymentDao

    companion object {
        @Volatile
        private var Instance: ReceiptedDatabase? = null

        fun getDatabase(context: Context): ReceiptedDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, ReceiptedDatabase::class.java, "receipted_database")
                    .addCallback(SeedCategories)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}

// runs once, the very first time the database file is created.
private object SeedCategories : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.execSQL(
            """
            INSERT INTO categories (name, colourIndex, monthlyBudgetCents) VALUES
            ('Groceries', 0, 25000),
            ('Eating out', 1, 10000),
            ('Bills', 2, 20000),
            ('Subscriptions', 3, 5000),
            ('Big purchases', 4, 10000),
            ('Gifts', 5, 5000)
            """
        )
    }
}