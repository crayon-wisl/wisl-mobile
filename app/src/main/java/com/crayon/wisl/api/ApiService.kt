package com.crayon.wisl.api

import com.crayon.wisl.data.response.PaymentConfirmRequest
import com.crayon.wisl.data.response.PaymentConfirmResponse
import com.crayon.wisl.data.response.PaymentPrepareRequest
import com.crayon.wisl.data.response.PaymentPrepareResponse
import com.crayon.wisl.data.response.PointHistoryResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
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

    // 포인트 사용내역 조회
    @GET("/points/points")
    suspend fun getPointHistory(): Response<PointHistoryResponse>
}