package com.moneymate.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransactionDao {
    @Query("SELECT * FROM cached_transactions ORDER BY transactionDate DESC, id DESC")
    suspend fun getAll(): List<CachedTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedTransactionEntity>)

    @Query("DELETE FROM cached_transactions")
    suspend fun clearAll()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM cached_goals ORDER BY id ASC")
    suspend fun getAll(): List<CachedGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedGoalEntity>)

    @Query("DELETE FROM cached_goals")
    suspend fun clearAll()
}
