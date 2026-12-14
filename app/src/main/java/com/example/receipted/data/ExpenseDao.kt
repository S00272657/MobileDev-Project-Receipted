package com.example.receipted.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense): Long      // returns the new id, needed to attach photos

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    fun getById(id: Int): Flow<Expense?>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDay AND :endDay ORDER BY date DESC, id DESC")
    fun getBetween(startDay: Long, endDay: Long): Flow<List<Expense>>

    @Query("SELECT COUNT(*) FROM expenses WHERE categoryId = :categoryId")
    suspend fun countForCategory(categoryId: Int): Int
}