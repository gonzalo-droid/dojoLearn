package com.gondroid.dojolearn.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gondroid.dojolearn.core.database.entity.CachedCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<CachedCourse>>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Int): CachedCourse?

    @Query("SELECT * FROM courses WHERE id IN (:ids)")
    fun getCoursesByIds(ids: List<Int>): Flow<List<CachedCourse>>

    @Upsert
    suspend fun upsertAll(courses: List<CachedCourse>)

    @Query("DELETE FROM courses")
    suspend fun deleteAll()
}
