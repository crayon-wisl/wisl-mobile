package com.crayon.wisl.api

import com.crayon.wisl.data.response.PaymentConfirmRequest
import com.crayon.wisl.data.response.PaymentConfirmResponse
import com.crayon.wisl.data.response.PaymentPrepareRequest
import com.crayon.wisl.data.response.PaymentPrepareResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiService {
    @POST("/points/points/toss/prepare")
    suspend fun preparePayment(
        @Body request: PaymentPrepareRequest
    ): Response<PaymentPrepareResponse>

    // 결제 확인 (토스페이먼츠)
    @POST("/points/points/toss/confirm")
    suspend fun confirmPayment(
        @Body request: PaymentConfirmRequest
    ): Response<PaymentConfirmResponse>
}