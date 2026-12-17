package com.example.receipted.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReceiptedDatabaseTest {

    private lateinit var database: ReceiptedDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var expenseDao: ExpenseDao
    private lateinit var photoDao: ReceiptPhotoDao
    private lateinit var recurringDao: RecurringPaymentDao

    // test data, ids set by hand so the tests know them
    private val groceries = Category(id = 1, name = "Groceries", colourIndex = 0, monthlyBudgetCents = 25000)
    private val coffee = Expense(id = 1, title = "Coffee", amountCents = 350, date = 20000, categoryId = 1)
    private val laptop = Expense(id = 2, title = "Laptop", amountCents = 90000, date = 20010, categoryId = 1)

    // a fresh empty database in memory before every test, so tests don't affect each other
    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ReceiptedDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        categoryDao = database.categoryDao()
        expenseDao = database.expenseDao()
        photoDao = database.receiptPhotoDao()
        recurringDao = database.recurringPaymentDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    // --- create and read ---

    @Test
    fun insertCategory_thenGetAll_containsIt() = runBlocking {
        categoryDao.insert(groceries)
        val all = categoryDao.getAll().first()
        assertEquals(listOf(groceries), all)
    }

    @Test
    fun insertExpense_thenGetById_returnsIt() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        assertEquals(coffee, expenseDao.getById(1).first())
    }

    @Test
    fun getBetween_onlyReturnsExpensesInThatRange() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)    // day 20000
        expenseDao.insert(laptop)    // day 20010
        val result = expenseDao.getBetween(19995, 20005).first()
        assertEquals(listOf(coffee), result)
    }

    // --- update ---

    @Test
    fun updateExpense_changesAreSaved() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        expenseDao.update(coffee.copy(title = "Large coffee", amountCents = 420))
        val saved = expenseDao.getById(1).first()
        assertEquals("Large coffee", saved?.title)
        assertEquals(420, saved?.amountCents)
    }

    // --- delete ---

    @Test
    fun deleteExpense_isGone() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        expenseDao.delete(coffee)
        assertNull(expenseDao.getById(1).first())
    }

    @Test
    fun deleteExpense_alsoDeletesItsPhotos() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        photoDao.insert(ReceiptPhoto(expenseId = 1, filePath = "test.jpg", takenAt = 0))
        expenseDao.delete(coffee)
        assertTrue(photoDao.getForExpense(1).first().isEmpty())
    }

    @Test
    fun deleteCategoryWithExpenses_isBlocked() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        var blocked = false
        try {
            categoryDao.delete(groceries)
        } catch (e: SQLiteConstraintException) {
            blocked = true
        }
        assertTrue(blocked)
    }

    // --- other queries the screens use ---

    @Test
    fun countForCategory_countsItsExpenses() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        expenseDao.insert(laptop)
        assertEquals(2, expenseDao.countForCategory(1))
    }

    @Test
    fun expenseIdsWithPhotos_listsEachExpenseOnce() = runBlocking {
        categoryDao.insert(groceries)
        expenseDao.insert(coffee)
        photoDao.insert(ReceiptPhoto(expenseId = 1, filePath = "a.jpg", takenAt = 0))
        photoDao.insert(ReceiptPhoto(expenseId = 1, filePath = "b.jpg", takenAt = 1))
        assertEquals(listOf(1), photoDao.getExpenseIdsWithPhotos().first())
    }

    @Test
    fun recurringGetAll_sortedByNextDueDate() = runBlocking {
        val later = RecurringPayment(id = 1, name = "Gym", amountCents = 3000, type = RecurringType.Bill, cycle = BillingCycle.Monthly, nextDueDate = 20030)
        val sooner = RecurringPayment(id = 2, name = "Netflix", amountCents = 999, type = RecurringType.Subscription, cycle = BillingCycle.Monthly, nextDueDate = 20005)
        recurringDao.insert(later)
        recurringDao.insert(sooner)
        assertEquals(listOf(sooner, later), recurringDao.getAll().first())
    }

    // --- mark as paid through the repository ---

    @Test
    fun markAsPaid_addsExpenseAndMovesDueDate() = runBlocking {
        val repository = OfflineReceiptedRepository(database, categoryDao, expenseDao, photoDao, recurringDao)
        val bills = Category(id = 2, name = "Bills", colourIndex = 2, monthlyBudgetCents = 20000)
        val netflix = RecurringPayment(id = 1, name = "Netflix", amountCents = 999, type = RecurringType.Subscription, cycle = BillingCycle.Monthly, nextDueDate = 20005)
        categoryDao.insert(bills)
        recurringDao.insert(netflix)

        val paid = Expense(title = "Netflix", amountCents = 999, date = 20005, categoryId = 2)
        repository.markAsPaid(paid, netflix.copy(nextDueDate = 20036))

        assertEquals(1, expenseDao.getAll().first().size)
        assertEquals(20036L, recurringDao.getById(1).first().nextDueDate)
    }
}