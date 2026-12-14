package com.example.receipted.data

class OfflineReceiptedRepository(
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao,
    private val photoDao: ReceiptPhotoDao,
    private val recurringDao: RecurringPaymentDao
) : ReceiptedRepository {

    override fun getAllCategories() = categoryDao.getAll()
    override fun getCategory(id: Int) = categoryDao.getById(id)
    override suspend fun insertCategory(category: Category) = categoryDao.insert(category)
    override suspend fun updateCategory(category: Category) = categoryDao.update(category)
    override suspend fun deleteCategory(category: Category) = categoryDao.delete(category)
    override suspend fun countExpensesInCategory(categoryId: Int) = expenseDao.countForCategory(categoryId)

    override fun getAllExpenses() = expenseDao.getAll()
    override fun getExpensesBetween(startDay: Long, endDay: Long) = expenseDao.getBetween(startDay, endDay)
    override fun getExpense(id: Int) = expenseDao.getById(id)
    override suspend fun insertExpense(expense: Expense) = expenseDao.insert(expense)
    override suspend fun updateExpense(expense: Expense) = expenseDao.update(expense)
    override suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)

    override fun getPhotosForExpense(expenseId: Int) = photoDao.getForExpense(expenseId)
    override fun getRecentPhotos(limit: Int) = photoDao.getRecent(limit)
    override suspend fun insertPhoto(photo: ReceiptPhoto) = photoDao.insert(photo)
    override suspend fun deletePhoto(photo: ReceiptPhoto) = photoDao.delete(photo)

    override fun getAllRecurring() = recurringDao.getAll()
    override fun getRecurring(id: Int) = recurringDao.getById(id)
    override suspend fun insertRecurring(payment: RecurringPayment) = recurringDao.insert(payment)
    override suspend fun updateRecurring(payment: RecurringPayment) = recurringDao.update(payment)
    override suspend fun deleteRecurring(payment: RecurringPayment) = recurringDao.delete(payment)
}