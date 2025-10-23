package com.crayon.wisl.repository

import android.app.Activity
import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.source.GoogleAuthDataSource
import com.crayon.wisl.api.AuthApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val googleAuthDataSource: GoogleAuthDataSource
) : AuthRepository {

    override suspend fun loginWithGoogle(idToken: String): Result<LoginResponse> {
        return try {
            val response = authApiService.googleLogin(
                GoogleLoginRequest(idToken)
            )

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception("로그인 실패: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = authApiService.emailLogin(
                EmailLoginRequest(email, password)
            )

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception("로그인 실패: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getGoogleIdToken(
        clientId: String,
        activityContext: Activity
    ): Result<String> {
        return googleAuthDataSource.getGoogleIdToken(clientId, activityContext)
    }
}