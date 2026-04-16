package com.gondroid.dojolearn.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gondroid.dojolearn.core.database.entity.CachedSubscription
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {

    @Query("SELECT * FROM subscriptions WHERE isFinished = 0")
    fun getActiveSubscriptions(): Flow<List<CachedSubscription>>

    @Query("SELECT * FROM subscriptions WHERE isFinished = 1")
    fun getFinishedSubscriptions(): Flow<List<CachedSubscription>>

    @Query("SELECT * FROM subscriptions WHERE classification = 'learning_package'")
    fun getPackageSubscriptions(): Flow<List<CachedSubscription>>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun getById(id: Int): CachedSubscription?

    @Upsert
    suspend fun upsertAll(subscriptions: List<CachedSubscription>)

    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()
}
