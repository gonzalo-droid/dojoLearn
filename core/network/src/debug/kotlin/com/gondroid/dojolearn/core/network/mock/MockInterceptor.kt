package com.gondroid.dojolearn.core.network.mock

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockInterceptor @Inject constructor(
    private val context: Context,
) : Interceptor {

    private val mockMap = mapOf(
        "POST:/auth/login" to "mock/auth_login.json",
        "POST:/auth/login-google" to "mock/auth_login_google.json",
        "POST:/auth/login-facebook" to "mock/auth_login_google.json",
        "POST:/auth/forgot-password" to "mock/auth_forgot_password.json",

        "GET:/profile" to "mock/profile_me.json",
        "GET:/self" to "mock/profile_me.json",
        "POST:/self-update" to "mock/profile_update.json",

        "GET:/subscriptions?is_finished=false&classification=course&not_in_learning_package=true"
                to "mock/subscriptions_in_progress.json",
        "GET:/subscriptions?is_finished=true&classification=course&not_in_learning_package=true"
                to "mock/subscriptions_finished.json",
        "GET:/subscriptions?classification=learning_package"
                to "mock/subscriptions_packages.json",

        "POST:/courses-advances" to "mock/courses_advances.json",

        "GET:/subscriptions/" to "mock/subscription_detail.json",

        "GET:/topics_preview/" to "mock/topics_preview.json",

        "GET:/my-files/" to "mock/my_files.json",
        "POST:/check-available-files/" to "mock/check_available_files.json",

        "POST:/my-certificates/" to "mock/my_certificates.json",

        "GET:/download-file/" to "mock/download_file.json",

        "GET:/conversations?to_support=false" to "mock/conversations.json",
        "GET:/conversations?to_support=true" to "mock/conversations_support.json",
        "GET:/messages/" to "mock/messages.json",
        "POST:/messages" to "mock/message_send.json",
        "GET:/messages-participants" to "mock/messages_participants.json",

        "GET:/payments" to "mock/payments.json",

        "GET:/users" to "mock/users_by_course.json",

        "GET:/courses/10/quizzes" to "mock/quiz_list.json",
        "GET:/quizzes/1" to "mock/quiz_detail.json",
        "POST:/quizzes/1/submit" to "mock/quiz_result.json",
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val method = request.method
        val rawPath = request.url.encodedPath
        val path = rawPath.removePrefix("/api/v1")
        val query = request.url.query

        val jsonFileName = resolveJsonFile(method, path, query)
            ?: return chain.proceed(request)

        val json = context.assets.open(jsonFileName).bufferedReader().readText()

        return Response.Builder()
            .code(200)
            .message("Mock response")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun resolveJsonFile(method: String, path: String, query: String?): String? {
        // Special case: /conversations — differentiate by to_support query param
        if (method == "GET" && (path == "/conversations" || path.endsWith("/conversations"))) {
            return if (query != null && query.contains("to_support=true")) {
                mockMap["GET:/conversations?to_support=true"]
            } else {
                mockMap["GET:/conversations?to_support=false"]
            }
        }

        val key = findMockKey(method, path, query) ?: return null
        return mockMap[key]
    }

    private fun findMockKey(method: String, path: String, query: String?): String? {
        val fullKey = if (query != null) "$method:$path?$query" else "$method:$path"
        mockMap[fullKey]?.let { return fullKey }
        return mockMap.keys.firstOrNull { key ->
            val keyMethod = key.substringBefore(":")
            val keyPath = key.substringAfter(":").substringBefore("?")
            method == keyMethod && path.startsWith(keyPath)
        }
    }
}
