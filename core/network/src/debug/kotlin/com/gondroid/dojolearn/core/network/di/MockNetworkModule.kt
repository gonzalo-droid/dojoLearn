package com.gondroid.dojolearn.core.network.di

import android.content.Context
import com.gondroid.dojolearn.core.network.mock.MockInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import okhttp3.Interceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MockNetworkModule {

    @Binds
    @IntoSet
    abstract fun bindMockInterceptor(interceptor: MockInterceptor): Interceptor

    companion object {

        @Provides
        @Singleton
        fun provideMockInterceptor(
            @ApplicationContext context: Context,
        ): MockInterceptor = MockInterceptor(context)
    }
}
