package com.gondroid.dojolearn.feature.certificate.data.repository

import com.gondroid.dojolearn.feature.certificate.data.api.CertificateApi
import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateEligibility
import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl
import com.gondroid.dojolearn.feature.certificate.domain.repository.CertificateRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CertificateRepositoryImpl @Inject constructor(
    private val api: CertificateApi,
) : CertificateRepository {

    override suspend fun checkEligibility(subscriptionId: Int): Result<CertificateEligibility> =
        runCatching {
            val response = api.checkEligibility(subscriptionId)
            val body = response.body()
            val data = body?.data
            requireNotNull(data) { body?.message ?: "Error al verificar elegibilidad" }
            data.toDomain()
        }

    override suspend fun generateCertificate(subscriptionId: Int): Result<CertificateFile> =
        runCatching {
            val response = api.generateCertificate(subscriptionId)
            val body = response.body()
            val data = body?.data
            requireNotNull(data) { body?.message ?: "Error al generar certificado" }
            data.toDomain()
        }

    override suspend fun getDownloadUrl(hash: String): Result<DownloadUrl> =
        runCatching {
            val response = api.getDownloadUrl(hash)
            val body = response.body()
            val data = body?.data
            requireNotNull(data) { body?.message ?: "Error al obtener URL de descarga" }
            data.toDomain()
        }
}
