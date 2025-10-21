package com.crayon.wisl.api

import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("/api/auth/google")
    suspend fun googleLogin(
        @Body request: GoogleLoginRequest
    ): Response<LoginResponse>

    @POST("/api/auth/login")
    suspend fun emailLogin(
        @Body request: EmailLoginRequest
    ): Response<LoginResponse>
}