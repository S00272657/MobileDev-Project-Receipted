package com.example.receipted.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "receipt_photos",
    foreignKeys = [
        ForeignKey(
            entity = Expense::class,
            parentColumns = ["id"],
            childColumns = ["expenseId"],
            onDelete = ForeignKey.CASCADE      // delete an expense = its photos go too
        )
    ],
    indices = [Index("expenseId")]
)
data class ReceiptPhoto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val expenseId: Int,
    val filePath: String,
    val takenAt: Long
)