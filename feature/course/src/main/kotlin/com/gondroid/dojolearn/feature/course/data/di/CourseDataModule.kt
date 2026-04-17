package com.gondroid.dojolearn.feature.course.data.di

import com.gondroid.dojolearn.feature.course.data.api.CourseApi
import com.gondroid.dojolearn.feature.course.data.repository.CourseRepositoryImpl
import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CourseDataModule {
    @Binds
    @Singleton
    abstract fun bindCourseRepository(impl: CourseRepositoryImpl): CourseRepository

    companion object {
        @Provides
        @Singleton
        fun provideCourseApi(retrofit: Retrofit): CourseApi = retrofit.create(CourseApi::class.java)
    }
}
