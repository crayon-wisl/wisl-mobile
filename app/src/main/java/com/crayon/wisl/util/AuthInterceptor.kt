package com.crayon.wisl.util

import android.util.Log
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private const val TAG = "AuthInterceptor"
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val TOKEN_TYPE = "Bearer"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 로그인/회원가입 등 인증이 필요없는 경로는 토큰 추가하지 않음
        if (shouldSkipAuth(originalRequest.url.encodedPath)) {
            Log.d(TAG, "인증 불필요 경로: ${originalRequest.url.encodedPath}")
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking {
            tokenManager.getAccessToken()
        }

        return if (!accessToken.isNullOrEmpty()) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header(HEADER_AUTHORIZATION, "$TOKEN_TYPE $accessToken")
                .build()

            Log.d(TAG, "토큰 추가됨: ${originalRequest.url.encodedPath}")
            chain.proceed(authenticatedRequest)
        } else {
            Log.w(TAG, "토큰 없음: ${originalRequest.url.encodedPath}")
            chain.proceed(originalRequest)
        }
    }

    private fun shouldSkipAuth(path: String): Boolean {
        val skipPaths = listOf(
            "/users/auth/login",
            "/users/auth/signup/user",
            "/users/auth/social-login",
            "/users/auth/signup/company",
            "/users/auth/check-email",
            "/users/auth/check-nickname",
            "/users/auth/refresh"
        )
        return skipPaths.any { path.startsWith(it) }
    }
}