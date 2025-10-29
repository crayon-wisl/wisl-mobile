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

        // 인증이 필요 없는 경로 (회원가입, 로그인, 이메일 인증 등)
        val SKIP_AUTH_PATHS = listOf(
            "/users/auth/login",
            "/users/auth/signup/user",
            "/users/auth/signup/company",
            "/users/auth/social-login",
            "/users/auth/check-email",
            "/users/auth/check-nickname",
            "/users/auth/refresh",
            "/users/auth/email/send-code",
            "/users/auth/email/verify-code"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // 인증 불필요 경로 → 토큰 추가하지 않음
        if (shouldSkipAuth(path)) {
            Log.d(TAG, "➡️ 인증 불필요 경로: $path")
            return chain.proceed(originalRequest)
        }

        // AccessToken 가져오기
        val accessToken = runBlocking { tokenManager.getAccessToken() }

        return if (!accessToken.isNullOrEmpty()) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header(HEADER_AUTHORIZATION, "$TOKEN_TYPE $accessToken")
                .build()

            Log.d(TAG, "🔑 토큰 추가됨: $path")
            chain.proceed(authenticatedRequest)
        } else {
            Log.w(TAG, "⚠️ 토큰 없음: $path")
            chain.proceed(originalRequest)
        }
    }

    private fun shouldSkipAuth(path: String): Boolean {
        return SKIP_AUTH_PATHS.any { path.startsWith(it) }
    }
}
