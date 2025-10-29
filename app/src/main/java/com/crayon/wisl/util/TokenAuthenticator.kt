package com.crayon.wisl.util

import android.util.Log
import com.crayon.wisl.api.AuthApi
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApiProvider: Provider<AuthApi>
) : Authenticator {

    companion object {
        private const val TAG = "TokenAuthenticator"
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val TOKEN_TYPE = "Bearer"
        private const val MAX_RETRY_COUNT = 3
    }

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        Log.d(TAG, "토큰 갱신 시작 (응답 코드: ${response.code}, path=$path)")

        // ✅ 인증이 필요 없는 공개 API라면 갱신 시도하지 않음
        if (AuthInterceptor.SKIP_AUTH_PATHS.any { path.startsWith(it) }) {
            Log.d(TAG, "➡️ 공개 API 경로에서 401 발생 ($path) → 토큰 갱신 스킵")
            return null
        }

        // 이미 여러 번 재시도 했다면 중단
        if (responseCount(response) >= MAX_RETRY_COUNT) {
            Log.e(TAG, "최대 재시도 횟수 초과")
            return null
        }

        return runBlocking {
            try {
                val refreshToken = tokenManager.getRefreshToken()

                if (refreshToken.isNullOrEmpty()) {
                    Log.e(TAG, "Refresh Token 없음 - 로그인 필요")
                    tokenManager.clearTokens()
                    return@runBlocking null
                }

                // Refresh Token으로 새 토큰 발급
                val refreshResponse = authApiProvider.get().refreshToken(
                    mapOf("refreshToken" to refreshToken)
                )

                if (refreshResponse.isSuccessful) {
                    val newAccessToken = refreshResponse.body()?.accessToken
                    val newRefreshToken = refreshResponse.body()?.refreshToken

                    if (!newAccessToken.isNullOrEmpty()) {
                        // 새 토큰 저장
                        tokenManager.saveTokens(
                            accessToken = newAccessToken,
                            refreshToken = newRefreshToken ?: refreshToken
                        )

                        Log.d(TAG, "토큰 갱신 성공")

                        // 새 토큰으로 재요청
                        return@runBlocking response.request.newBuilder()
                            .header(HEADER_AUTHORIZATION, "$TOKEN_TYPE $newAccessToken")
                            .build()
                    }
                }

                Log.e(TAG, "토큰 갱신 실패 - 로그인 필요")
                tokenManager.clearTokens()
                null

            } catch (e: Exception) {
                Log.e(TAG, "토큰 갱신 중 오류: ${e.message}")
                tokenManager.clearTokens()
                null
            }
        }
    }

    private fun responseCount(response: Response?): Int {
        var count = 1
        var currentResponse = response?.priorResponse

        while (currentResponse != null) {
            count++
            currentResponse = currentResponse.priorResponse
        }

        return count
    }
}
