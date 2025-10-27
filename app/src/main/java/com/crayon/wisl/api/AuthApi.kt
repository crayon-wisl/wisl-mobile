package com.crayon.wisl.api

import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.data.response.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("/auth/social-login")
    suspend fun googleSocialLogin(
        @Body request: GoogleLoginRequest
    ): Response<LoginResponse>

    @POST("/auth/login")
    suspend fun emailLogin(
        @Body request: EmailLoginRequest
    ): Response<LoginResponse>

    @POST("/api/auth/refresh")
    suspend fun refreshToken(
        @Body request: Map<String, String>
    ): Response<TokenResponse>

    @POST("/api/auth/logout")
    suspend fun logout(): Response<Unit>
}