package com.superlig.app.data.remote

import com.superlig.app.core.ApiConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Her GOAL API isteğine "Authorization: Bearer <GOAL_API_KEY>" başlığını ekler.
 */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val apiKey = ApiConfig.apiKey
        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (apiKey.isNotBlank() && !original.url.encodedPath.contains("/public/")) {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        return chain.proceed(requestBuilder.build())
    }
}
