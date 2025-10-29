package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PaymentConfirmResponse
import com.crayon.wisl.data.response.PaymentPrepareResponse

interface PaymentRepository {
    suspend fun preparePayment(amount: Int, orderName: String? = "orderName"): NetworkResult<PaymentPrepareResponse>

    suspend fun confirmPayment(
        paymentKey: String,
        orderId: String,
        amount: Int
    ): NetworkResult<PaymentConfirmResponse>
}