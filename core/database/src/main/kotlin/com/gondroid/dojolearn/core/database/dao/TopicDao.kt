package com.gondroid.dojolearn.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gondroid.dojolearn.core.database.entity.CachedTopic
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {

    @Query("SELECT * FROM topics WHERE courseId = :courseId ORDER BY `order`")
    fun getTopicsByCourse(courseId: Int): Flow<List<CachedTopic>>

    @Query("SELECT * FROM topics WHERE courseId = :courseId AND parentId IS NULL ORDER BY `order`")
    fun getModulesByCourse(courseId: Int): Flow<List<CachedTopic>>

    @Query("SELECT * FROM topics WHERE parentId = :parentId ORDER BY `order`")
    fun getChildTopics(parentId: Int): Flow<List<CachedTopic>>

    @Upsert
    suspend fun upsertAll(topics: List<CachedTopic>)

    @Query("DELETE FROM topics WHERE courseId = :courseId")
    suspend fun deleteTopicsByCourse(courseId: Int)

    @Query("DELETE FROM topics")
    suspend fun deleteAll()
}
