package com.crayon.wisl.api

import com.crayon.wisl.data.request.CompanySignUpRequest
import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.FcmTokenRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.request.SignUpRequest
import com.crayon.wisl.data.response.EmailAvailabilityResponse
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.data.response.NicknameAvailabilityResponse
import com.crayon.wisl.data.response.SignUpResponse
import com.crayon.wisl.data.response.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface AuthApi {

    @POST("/users/auth/social-login")
    suspend fun googleSocialLogin(
        @Body request: GoogleLoginRequest
    ): Response<LoginResponse>

    @POST("/users/auth/signup/user")
    suspend fun signUpUser(
        @Body request: SignUpRequest
    ): Response<SignUpResponse>

    @POST("/users/auth/logout")
    suspend fun logout(): Response<Unit>

    @POST("/users/auth/login")
    suspend fun emailLogin(
        @Body request: EmailLoginRequest
    ): Response<LoginResponse>

    @GET("/users/auth/check-nickname")
    suspend fun checkNickname(
        @Query("nickname") nickname: String
    ): Response<NicknameAvailabilityResponse>

    @GET("/users/auth/check-email")
    suspend fun checkEmail(
        @Query("email") email: String
    ): Response<EmailAvailabilityResponse>

    @POST("/users/auth/refresh")
    suspend fun refreshToken(
        @Body request: Map<String, String>
    ): Response<TokenResponse>

    @POST("/users/auth/signup/company")
    suspend fun signUpCompany(
        @Body request: CompanySignUpRequest
    ): Response<SignUpResponse>

    @DELETE("/users/fcm-token")
    suspend fun deleteFcmToken(): Response<Unit>

    @PUT("/users/fcm-token")
    suspend fun updateFcmToken(@Body request: FcmTokenRequest): Response<Unit>

    @POST("/users/auth/email/send-code")
    suspend fun sendVerificationCode(
        @Body request: Map<String, String> // {"email": "user@example.com"}
    ): Response<Unit>

    @POST("/users/auth/email/verify-code")
    suspend fun verifyCode(
        @Body request: Map<String, String> // {"email": "user@example.com", "code": "12345"}
    ): Response<Map<String, Boolean>> // {"success": true}
}