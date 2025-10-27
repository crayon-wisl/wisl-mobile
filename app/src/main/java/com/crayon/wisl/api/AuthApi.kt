package com.crayon.wisl.api

import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.EmailAvailabilityResponse
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.data.response.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {

    @POST("/auth/social-login")
    suspend fun googleSocialLogin(
        @Body request: GoogleLoginRequest
    ): Response<LoginResponse>

    @POST("/auth/login")
    suspend fun emailLogin(
        @Body request: EmailLoginRequest
    ): Response<LoginResponse>

    /** 이메일 중복/사용가능 확인 */
    @GET("/auth/check-email")
    suspend fun checkEmail(
        @Query("email") email: String
    ): Response<EmailAvailabilityResponse>

    @POST("/api/auth/refresh")
    suspend fun refreshToken(
        @Body request: Map<String, String>
    ): Response<TokenResponse>

    @POST("/api/auth/logout")
    suspend fun logout(): Response<Unit>
}