package com.crayon.wisl.repository

import android.app.Activity
import com.crayon.wisl.data.response.LoginResponse

interface AuthRepository {
    suspend fun loginWithGoogle(idToken: String): Result<LoginResponse>
    suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse>
    suspend fun getGoogleIdToken(clientId: String, activityContext: Activity): Result<String>

    suspend fun checkEmailAvailable(email: String): Result<Boolean>
}