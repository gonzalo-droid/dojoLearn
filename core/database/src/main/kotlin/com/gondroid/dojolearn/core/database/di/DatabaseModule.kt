package com.gondroid.dojolearn.core.database.di

import android.content.Context
import androidx.room.Room
import com.gondroid.dojolearn.core.database.LmsDatabase
import com.gondroid.dojolearn.core.database.dao.CourseDao
import com.gondroid.dojolearn.core.database.dao.SubscriptionDao
import com.gondroid.dojolearn.core.database.dao.TopicDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideLmsDatabase(@ApplicationContext context: Context): LmsDatabase =
        Room.databaseBuilder(context, LmsDatabase::class.java, "lms_database")
            .build()

    @Provides
    fun provideSubscriptionDao(db: LmsDatabase): SubscriptionDao = db.subscriptionDao()

    @Provides
    fun provideCourseDao(db: LmsDatabase): CourseDao = db.courseDao()

    @Provides
    fun provideTopicDao(db: LmsDatabase): TopicDao = db.topicDao()
}
