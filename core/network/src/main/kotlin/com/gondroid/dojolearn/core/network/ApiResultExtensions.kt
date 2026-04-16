package com.gondroid.dojolearn.core.network

import com.gondroid.dojolearn.core.network.model.BaseResponse
import retrofit2.Response

suspend fun <T> safeApiCall(call: suspend () -> Response<BaseResponse<T>>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            response.isSuccessful && body?.success == true && body.data != null ->
                ApiResult.Success(body.data)
            response.isSuccessful ->
                ApiResult.Error(response.code(), body?.message ?: "Respuesta vacía")
            else ->
                ApiResult.Error(response.code(), response.message())
        }
    } catch (e: Exception) {
        ApiResult.Error(-1, e.message ?: "Error de red")
    }
}
