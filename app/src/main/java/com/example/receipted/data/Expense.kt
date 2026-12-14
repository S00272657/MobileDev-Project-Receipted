package com.example.receipted.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT     // can't delete a category that still has expenses
        )
    ],
    indices = [Index("categoryId")]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amountCents: Int,
    val date: Long,                  // days since 1970
    val categoryId: Int,
    val note: String = "",
    val warrantyEndDate: Long? = null    // optional, also days since 1970
)