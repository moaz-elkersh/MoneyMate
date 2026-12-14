package com.moneymate.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_transactions")
data class CachedTransactionEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val type: String,
    val category: String,
    val amount: Double,
    val status: String,
    val paymentMethod: String,
    val transactionDate: String,
    val notes: String
)

@Entity(tableName = "cached_goals")
data class CachedGoalEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val categoryIcon: String,
    val colorHex: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val remainingAmount: Double,
    val progressPercent: Int,
    val deadline: String
)
