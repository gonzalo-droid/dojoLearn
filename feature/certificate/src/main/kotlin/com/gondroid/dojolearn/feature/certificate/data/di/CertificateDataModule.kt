package com.gondroid.dojolearn.feature.certificate.data.di

import com.gondroid.dojolearn.feature.certificate.data.api.CertificateApi
import com.gondroid.dojolearn.feature.certificate.data.repository.CertificateRepositoryImpl
import com.gondroid.dojolearn.feature.certificate.domain.repository.CertificateRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CertificateDataModule {

    @Binds
    @Singleton
    abstract fun bindCertificateRepository(
        impl: CertificateRepositoryImpl,
    ): CertificateRepository

    companion object {
        @Provides
        @Singleton
        fun provideCertificateApi(retrofit: Retrofit): CertificateApi =
            retrofit.create(CertificateApi::class.java)
    }
}
