package com.crayon.wisl.repository

import android.app.Activity
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.data.response.SignUpResponse

interface AuthRepository {
    suspend fun loginWithGoogle(idToken: String): Result<LoginResponse>
    suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse>
    suspend fun getGoogleIdToken(clientId: String, activityContext: Activity): Result<String>

    suspend fun checkEmailAvailable(email: String): Result<Boolean>

    suspend fun checkNicknameAvailable(nickname: String): Result<Boolean>
    suspend fun sendVerificationCode(email: String): Result<Unit>
    suspend fun verifyCode(email: String, code: String): Result<Boolean>

    suspend fun signUpUser(
        email: String,
        password: String,
        nickname: String,
        gender: String,
        age: String
    ): Result<SignUpResponse>

    suspend fun signUpCompany(
        email: String,
        password: String,
        companyName: String,
        businessNumber: String
    ): Result<SignUpResponse>

    suspend fun logout(): Result<Unit>

    suspend fun deleteFcmToken(): Result<Unit>

    suspend fun updateFcmToken(token: String): Result<Unit>
}