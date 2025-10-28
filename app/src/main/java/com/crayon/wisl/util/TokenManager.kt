package com.crayon.wisl.util

import android.util.Base64
import android.util.Log
import com.crayon.wisl.util.EncryptedDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val encryptedDataStore: EncryptedDataStore
) {
    companion object {
        private const val TAG = "TokenManager"
        private const val TOKEN_EXPIRY_BUFFER = 60
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        encryptedDataStore.saveTokens(accessToken, refreshToken)
        Log.d(TAG, "토큰 저장 완료")
    }

    suspend fun getAccessToken(): String? {
        return encryptedDataStore.getAccessToken().first()
    }

    suspend fun getRefreshToken(): String? {
        return encryptedDataStore.getRefreshToken().first()
    }

    suspend fun clearTokens() {
        encryptedDataStore.clearTokens()
        Log.d(TAG, "🗑토큰 삭제 완료")
    }

    suspend fun isAccessTokenValid(): Boolean {
        val token = getAccessToken() ?: return false
        return !isTokenExpired(token)
    }

    suspend fun isRefreshTokenValid(): Boolean {
        val token = getRefreshToken() ?: return false
        return !isTokenExpired(token)
    }

    // 자동 로그인 가능 여부 체크 (액세스 토큰 또는 리프레시 토큰이 유효한 경우)
    suspend fun canAutoLogin(): Boolean {
        val hasAccessToken = getAccessToken() != null
        val hasRefreshToken = getRefreshToken() != null

        return when {
            !hasAccessToken && !hasRefreshToken -> {
                Log.d(TAG, "저장된 토큰 없음 - 자동 로그인 불가")
                false
            }
            isAccessTokenValid() -> {
                Log.d(TAG, "Access Token 유효 - 자동 로그인 가능")
                true
            }
            isRefreshTokenValid() -> {
                Log.d(TAG, "Refresh Token 유효 - 자동 로그인 가능 (토큰 갱신 필요)")
                true
            }
            else -> {
                Log.d(TAG, "모든 토큰 만료 - 자동 로그인 불가")
                clearTokens()
                false
            }
        }
    }

    private fun isTokenExpired(token: String): Boolean {
        val payload = getPayload(token) ?: return true
        val exp = payload.optLong("exp", 0)

        if (exp == 0L) {
            Log.w(TAG, "토큰에 만료 시간이 없습니다")
            return true
        }

        val currentTime = System.currentTimeMillis() / 1000
        val isExpired = currentTime >= (exp - TOKEN_EXPIRY_BUFFER)

        if (isExpired) {
            Log.w(TAG, "토큰 만료됨 - exp: $exp, now: $currentTime")
        }

        return isExpired
    }

    private fun getPayload(token: String): JSONObject? {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) {
                Log.e(TAG, "잘못된 JWT 형식")
                return null
            }

            val payload = parts[1]
            val decodedBytes = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP)
            val decodedString = String(decodedBytes, Charsets.UTF_8)
            JSONObject(decodedString)
        } catch (e: Exception) {
            Log.e(TAG, "JWT 디코딩 실패: ${e.message}")
            null
        }
    }

    suspend fun getUserId(): String? {
        val token = getAccessToken() ?: return null
        return getPayload(token)?.optString("sub")?.takeIf { it.isNotEmpty() }
    }

    suspend fun getUserEmail(): String? {
        val token = getAccessToken() ?: return null
        return getPayload(token)?.optString("email")?.takeIf { it.isNotEmpty() }
    }
}