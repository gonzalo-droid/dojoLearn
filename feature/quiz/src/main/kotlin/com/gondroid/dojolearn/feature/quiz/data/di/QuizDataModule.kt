package com.gondroid.dojolearn.feature.quiz.data.di

import com.gondroid.dojolearn.feature.quiz.data.api.QuizApi
import com.gondroid.dojolearn.feature.quiz.data.repository.QuizRepositoryImpl
import com.gondroid.dojolearn.feature.quiz.domain.repository.QuizRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class QuizDataModule {

    @Binds
    @Singleton
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository

    companion object {
        @Provides
        @Singleton
        fun provideQuizApi(retrofit: Retrofit): QuizApi = retrofit.create(QuizApi::class.java)
    }
}
