package com.crayon.wisl.api

import com.crayon.wisl.data.response.UserInfoResponse
import retrofit2.Response
import retrofit2.http.GET

interface UserApi {
    @GET("/users")
    suspend fun getUserInfo(): Response<UserInfoResponse>
}