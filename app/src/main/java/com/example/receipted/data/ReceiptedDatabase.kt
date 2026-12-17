package com.example.receipted.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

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

// runs once, the very first time the database is created (also after a reinstall).
// adds the categories plus demo data, dates are counted from today so the demo never goes out of date
private object SeedCategories : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val today = LocalDate.now().toEpochDay()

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

        // categoryId: 1 groceries, 2 eating out, 3 bills, 4 subscriptions, 5 big purchases, 6 gifts
        db.execSQL(
            """
            INSERT INTO expenses (title, amountCents, date, categoryId, note, warrantyEndDate) VALUES
            ('Tesco weekly shop', 6420, ${today - 14}, 1, '', NULL),
            ('Bag for life', 70, ${today - 7}, 1, '', NULL),
            ('Weekly shop at the big supermarket across town', 7130, ${today - 1}, 1, '', NULL),
            ('Lidl top-up', 1875, ${today - 5}, 1, '', NULL),
            ('Pizza with friends', 3200, ${today - 11}, 2, 'Split 3 ways', NULL),
            ('Nandos', 4850, ${today - 5}, 2, '', NULL),
            ('Takeaway', 2200, ${today - 3}, 2, '', NULL),
            ('Coffee', 350, $today, 2, '', NULL),
            ('Gas bill', 8500, ${today - 15}, 3, '', NULL),
            ('Broadband', 5000, ${today - 9}, 3, '', NULL),
            ('Water', 3500, ${today - 6}, 3, '', NULL),
            ('Kettle', 4500, ${today - 8}, 5, '', NULL),
            ('Tesco weekly shop', 5890, ${today - 40}, 1, '', NULL),
            ('Cinema', 2400, ${today - 25}, 2, '', NULL),
            ('Birthday present', 4500, ${today - 21}, 6, 'For Mam', NULL),
            ('New phone', 104900, ${today - 27}, 5, '2 year warranty', ${today + 700}),
            ('Headphones', 12999, ${today - 353}, 5, '1 year warranty', ${today + 12}),
            ('Electric toothbrush', 8999, ${today - 730}, 5, '', $today),
            ('Old printer', 8900, ${today - 800}, 5, '', ${today - 70})
            """
        )

        // name, amount, type, cycle, next due date, trial end date
        db.execSQL(
            """
            INSERT INTO recurring_payments (name, amountCents, type, cycle, nextDueDate, trialEndDate) VALUES
            ('Electricity', 9800, 'Bill', 'Monthly', ${today - 3}, NULL),
            ('Bin collection', 2500, 'Bill', 'Monthly', $today, NULL),
            ('Phone', 2000, 'Bill', 'Monthly', ${today + 3}, NULL),
            ('Car insurance', 54000, 'Bill', 'Yearly', ${today + 40}, NULL),
            ('Netflix', 1399, 'Subscription', 'Monthly', ${today + 1}, NULL),
            ('Gym', 500, 'Subscription', 'Weekly', ${today + 4}, NULL),
            ('Spotify', 1199, 'Subscription', 'Monthly', $today, $today),
            ('Disney+', 999, 'Subscription', 'Monthly', ${today + 2}, ${today + 2}),
            ('Audible', 999, 'Subscription', 'Monthly', ${today + 6}, ${today + 6}),
            ('Apple TV', 999, 'Subscription', 'Monthly', ${today + 25}, ${today - 5})
            """
        )
    }
}