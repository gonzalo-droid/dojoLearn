package com.gondroid.dojolearn.feature.profile.data.repository

import android.content.Context
import android.net.Uri
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.data.api.ProfileApi
import com.gondroid.dojolearn.feature.profile.data.dto.ProfileUpdateRequestDto
import com.gondroid.dojolearn.feature.profile.domain.model.Payment
import com.gondroid.dojolearn.feature.profile.domain.model.ProfileUpdateRequest
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile
import com.gondroid.dojolearn.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    @ApplicationContext private val context: Context,
) : ProfileRepository {

    override fun getProfile(): Flow<ApiResult<UserProfile>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getProfile()
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true -> {
                    val profile = body.data
                    if (profile != null) emit(ApiResult.Success(profile.toDomain()))
                    else emit(ApiResult.Error(message = "Perfil no encontrado"))
                }
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener perfil",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override suspend fun updateProfile(request: ProfileUpdateRequest): Result<UserProfile> =
        runCatching {
            val response = api.updateProfile(ProfileUpdateRequestDto.fromDomain(request))
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    body.data?.toDomain() ?: error("Respuesta vacía del servidor")
                else -> error(body?.message ?: "Error al actualizar perfil")
            }
        }

    override suspend fun uploadAvatar(uri: Uri): Result<String> = runCatching {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: error("No se pudo leer el archivo")
        val bytes = inputStream.use { it.readBytes() }
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("avatar", "avatar.jpg", requestBody)
        val response = api.uploadAvatar(part)
        val body = response.body()
        when {
            response.isSuccessful && body?.success == true ->
                body.data?.avatar ?: ""
            else -> error(body?.message ?: "Error al subir avatar")
        }
    }

    override fun getPayments(page: Int): Flow<ApiResult<List<Payment>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getPayments(page)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener pagos",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }
}
