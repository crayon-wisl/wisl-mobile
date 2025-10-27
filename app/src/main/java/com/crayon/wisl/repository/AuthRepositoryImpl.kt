package com.crayon.wisl.repository

import android.app.Activity
import android.util.Log
import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.source.GoogleAuthDataSource
import com.crayon.wisl.api.AuthApi
import com.crayon.wisl.util.TokenManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApi,
    private val googleAuthDataSource: GoogleAuthDataSource,
    private val tokenManager: TokenManager
) : AuthRepository {

    companion object {
        private const val TAG = "AuthRepository"
    }

    override suspend fun loginWithGoogle(idToken: String): Result<LoginResponse> {
        Log.d(TAG, "구글 로그인 시도 idToken: ${idToken})")

        return try {
            val response = authApiService.googleSocialLogin(GoogleLoginRequest(idToken))
            Log.d(TAG, "구글 로그인 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "구글 로그인 성공 ✅ accessToken=${body.accessToken}..., refreshToken=${body.refreshToken}")

                tokenManager.saveTokens(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken
                )
                Log.d(TAG, "구글 로그인 토큰 저장 완료")
                Result.success(body)
            } else {
                Log.e(TAG, "구글 로그인 실패 ❌ code=${response.code()}, message=${response.message()}")
                Result.failure(Exception("로그인 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "구글 로그인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse> {
        Log.d(TAG, "이메일 로그인 시도 (email=$email)")

        return try {
            val response = authApiService.emailLogin(EmailLoginRequest(email, password))
            Log.d(TAG, "이메일 로그인 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "이메일 로그인 성공 ✅ accessToken=${body.accessToken}, refreshToken=${body.refreshToken}")

                tokenManager.saveTokens(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken
                )
                Log.d(TAG, "이메일 로그인 토큰 저장 완료")
                Result.success(body)
            } else {
                Log.e(TAG, "이메일 로그인 실패 ❌ code=${response.code()}, message=${response.message()}")
                Result.failure(Exception("로그인 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "이메일 로그인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getGoogleIdToken(clientId: String, activityContext: Activity): Result<String> {
        Log.d(TAG, "구글 ID 토큰 요청 (clientId=$clientId)")
        return googleAuthDataSource.getGoogleIdToken(clientId, activityContext)
    }
}
