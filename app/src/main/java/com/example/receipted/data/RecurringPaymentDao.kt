package com.example.receipted.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringPaymentDao {
    @Insert
    suspend fun insert(payment: RecurringPayment)

    @Update
    suspend fun update(payment: RecurringPayment)

    @Delete
    suspend fun delete(payment: RecurringPayment)

    @Query("SELECT * FROM recurring_payments ORDER BY nextDueDate ASC")
    fun getAll(): Flow<List<RecurringPayment>>

    @Query("SELECT * FROM recurring_payments WHERE id = :id")
    fun getById(id: Int): Flow<RecurringPayment>
}