package com.crayon.wisl.api

import com.crayon.wisl.data.request.SignatureRequest
import com.crayon.wisl.data.response.UserInfoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface UserApi {
    @GET("/users/users/profile")
    suspend fun getUserInfo(): Response<UserInfoResponse>

    @POST("/users/users/me/signiture")
    suspend fun registerSignature(@Body request: SignatureRequest): Response<Unit>

}