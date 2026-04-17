package com.gondroid.dojolearn.feature.forum.data.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.data.api.ForumApi
import com.gondroid.dojolearn.feature.forum.data.dto.SendMessageRequest
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForumRepositoryImpl @Inject constructor(
    private val api: ForumApi,
) : ForumRepository {

    override fun getConversations(courseId: Int): Flow<ApiResult<List<Conversation>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getConversations(courseId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener conversaciones",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexi\u00f3n"))
        }
    }

    override fun getSupportConversations(): Flow<ApiResult<List<Conversation>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getSupportConversations()
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener conversaciones de soporte",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexi\u00f3n"))
        }
    }

    override fun getMessages(conversationUuid: String): Flow<ApiResult<List<ConversationMessage>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getMessages(conversationUuid)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener mensajes",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexi\u00f3n"))
        }
    }

    override suspend fun sendMessage(conversationUuid: String, content: String): Result<Unit> =
        runCatching {
            val response = api.sendMessage(
                SendMessageRequest(conversationUuid = conversationUuid, content = content),
            )
            requireNotNull(response.body()) { "Error al enviar mensaje" }
            Unit
        }
}
