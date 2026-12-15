package com.example.receipted.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptPhotoDao {
    @Insert
    suspend fun insert(photo: ReceiptPhoto)

    @Delete
    suspend fun delete(photo: ReceiptPhoto)

    @Query("SELECT * FROM receipt_photos WHERE expenseId = :expenseId ORDER BY takenAt ASC")
    fun getForExpense(expenseId: Int): Flow<List<ReceiptPhoto>>

    @Query("SELECT * FROM receipt_photos ORDER BY takenAt DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<ReceiptPhoto>>     // dashboards recent receipts row

    //list of expenses (Ids) that have a photo - used for showing icon on expenses list
    @Query("SELECT DISTINCT expenseId FROM receipt_photos")
    fun getExpenseIdsWithPhotos(): Flow<List<Int>>
}