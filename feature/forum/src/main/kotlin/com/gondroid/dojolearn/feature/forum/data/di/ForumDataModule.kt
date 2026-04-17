package com.gondroid.dojolearn.feature.forum.data.di

import com.gondroid.dojolearn.feature.forum.data.api.ForumApi
import com.gondroid.dojolearn.feature.forum.data.repository.ForumRepositoryImpl
import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ForumDataModule {

    @Binds
    @Singleton
    abstract fun bindForumRepository(impl: ForumRepositoryImpl): ForumRepository

    companion object {
        @Provides
        @Singleton
        fun provideForumApi(retrofit: Retrofit): ForumApi = retrofit.create(ForumApi::class.java)
    }
}
