package com.crayon.wisl.api

import com.crayon.wisl.data.request.FcmTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST

interface FcmApi {
    @POST("api/fcm/token")
    suspend fun registerToken(
        @Body request: FcmTokenRequest
    ): Response<Unit>
}