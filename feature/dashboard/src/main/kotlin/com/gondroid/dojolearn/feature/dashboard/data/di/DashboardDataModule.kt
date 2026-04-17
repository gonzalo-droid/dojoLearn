package com.gondroid.dojolearn.feature.dashboard.data.di

import com.gondroid.dojolearn.feature.dashboard.data.api.DashboardApi
import com.gondroid.dojolearn.feature.dashboard.data.repository.DashboardRepositoryImpl
import com.gondroid.dojolearn.feature.dashboard.domain.repository.DashboardRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DashboardDataModule {
    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

    companion object {
        @Provides
        @Singleton
        fun provideDashboardApi(retrofit: Retrofit): DashboardApi = retrofit.create(DashboardApi::class.java)
    }
}
