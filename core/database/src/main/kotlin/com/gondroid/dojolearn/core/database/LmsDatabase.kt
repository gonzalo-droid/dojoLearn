package com.gondroid.dojolearn.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gondroid.dojolearn.core.database.dao.CourseDao
import com.gondroid.dojolearn.core.database.dao.SubscriptionDao
import com.gondroid.dojolearn.core.database.dao.TopicDao
import com.gondroid.dojolearn.core.database.entity.CachedCourse
import com.gondroid.dojolearn.core.database.entity.CachedSubscription
import com.gondroid.dojolearn.core.database.entity.CachedTopic

@Database(
    entities = [
        CachedSubscription::class,
        CachedCourse::class,
        CachedTopic::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LmsDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun courseDao(): CourseDao
    abstract fun topicDao(): TopicDao
}
