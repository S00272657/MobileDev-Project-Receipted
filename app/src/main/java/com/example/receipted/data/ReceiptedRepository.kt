package com.example.receipted.data

import kotlinx.coroutines.flow.Flow

interface ReceiptedRepository {
    // Categories
    fun getAllCategories(): Flow<List<Category>>
    fun getCategory(id: Int): Flow<Category>
    suspend fun insertCategory(category: Category)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun countExpensesInCategory(categoryId: Int): Int

    // Expenses
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesBetween(startDay: Long, endDay: Long): Flow<List<Expense>>
    fun getExpense(id: Int): Flow<Expense?>
    fun getExpenseIdsWithPhotos(): Flow<List<Int>>
    suspend fun insertExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)

    // Receipt photos
    fun getPhotosForExpense(expenseId: Int): Flow<List<ReceiptPhoto>>
    fun getRecentPhotos(limit: Int): Flow<List<ReceiptPhoto>>
    suspend fun insertPhoto(photo: ReceiptPhoto)
    suspend fun deletePhoto(photo: ReceiptPhoto)

    // Recurring payments
    fun getAllRecurring(): Flow<List<RecurringPayment>>
    fun getRecurring(id: Int): Flow<RecurringPayment>
    suspend fun insertRecurring(payment: RecurringPayment)
    suspend fun updateRecurring(payment: RecurringPayment)
    suspend fun deleteRecurring(payment: RecurringPayment)
    suspend fun markAsPaid(paidExpense: Expense, updatedPayment: RecurringPayment)
}