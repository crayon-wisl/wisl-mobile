package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PaymentConfirmRequest
import com.crayon.wisl.data.response.PaymentConfirmResponse
import com.crayon.wisl.data.response.PaymentPrepareRequest
import com.crayon.wisl.data.response.PaymentPrepareResponse
import android.util.Log
import com.crayon.wisl.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PaymentRepository {

    companion object {
        private const val TAG = "PaymentRepositoryImpl"
    }

    /**
     * 결제 준비 API 호출
     */
    override suspend fun preparePayment(amount: Int, orderName: String?): NetworkResult<PaymentPrepareResponse> {
        return try {
            Log.d(TAG, "결제 준비 요청 시작 - amount: $amount, orderName: $orderName")

            val request = PaymentPrepareRequest(amount, orderName)
            val response = apiService.preparePayment(request)

            when (response.code()) {
                200, 201 -> {  // 200 또는 201 둘 다 성공으로 처리
                    val body = response.body()
                    if (body != null) {
                        Log.d(TAG, "결제 준비 성공 - orderId: ${body.orderId}")
                        NetworkResult.Success(body)
                    } else {
                        Log.e(TAG, "결제 준비 응답 body가 null")
                        NetworkResult.Error("결제 준비 정보를 받을 수 없습니다.")
                    }
                }
                400 -> {
                    Log.e(TAG, "결제 준비 실패: 잘못된 요청")
                    NetworkResult.Error("잘못된 요청입니다.")
                }
                401 -> {
                    Log.e(TAG, "결제 준비 실패: 인증 오류")
                    NetworkResult.Error("로그인이 필요합니다.")
                }
                403 -> {
                    Log.e(TAG, "결제 준비 실패: 권한 없음")
                    NetworkResult.Error("결제 권한이 없습니다.")
                }
                404 -> {
                    Log.e(TAG, "결제 준비 실패: 게시글을 찾을 수 없음")
                    NetworkResult.Error("게시글을 찾을 수 없습니다.")
                }
                500 -> {
                    Log.e(TAG, "결제 준비 실패: 서버 오류")
                    NetworkResult.Error("서버 오류가 발생했습니다.")
                }
                else -> {
                    Log.e(TAG, "결제 준비 실패: ${response.code()}")
                    NetworkResult.Error("결제 준비에 실패했습니다. (${response.code()})")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "결제 준비 중 예외 발생", e)
            NetworkResult.Error(e.message ?: "네트워크 오류가 발생했습니다.")
        }
    }

    /**
     * 결제 확인 API 호출
     */
    override suspend fun confirmPayment(
        paymentKey: String,
        orderId: String,
        amount: Int
    ): NetworkResult<PaymentConfirmResponse> {
        return try {
            Log.d(TAG, "결제 확인 요청 시작 - paymentKey: ${paymentKey.take(20)}..., orderId: $orderId")



            val request = PaymentConfirmRequest(
                paymentKey = paymentKey,
                orderId = orderId,
                amount = amount
            )
            val response = apiService.confirmPayment(request)



            when (response.code()) {
                200 -> {
                    val body = response.body()
                    if (body != null) {
                        Log.d(TAG, "결제 확인 성공 - orderId: ${body.orderId}")
                        NetworkResult.Success(body)
                    } else {
                        Log.e(TAG, "결제 확인 응답 body가 null")
                        NetworkResult.Error("결제 확인 정보를 받을 수 없습니다.")
                    }
                }
                400 -> {
                    Log.e(TAG, "결제 확인 실패: 잘못된 요청")
                    NetworkResult.Error("잘못된 결제 정보입니다.")
                }
                401 -> {
                    Log.e(TAG, "결제 확인 실패: 인증 오류")
                    NetworkResult.Error("로그인이 필요합니다.")
                }
                403 -> {
                    Log.e(TAG, "결제 확인 실패: 권한 없음")
                    NetworkResult.Error("결제 확인 권한이 없습니다.")
                }
                404 -> {
                    Log.e(TAG, "결제 확인 실패: 결제 정보를 찾을 수 없음")
                    NetworkResult.Error("결제 정보를 찾을 수 없습니다.")
                }
                409 -> {
                    Log.e(TAG, "결제 확인 실패: 이미 처리된 결제")
                    NetworkResult.Error("이미 처리된 결제입니다.")
                }
                500 -> {
                    Log.e(TAG, "결제 확인 실패: 서버 오류\n ${response.message()}")
                    NetworkResult.Error("서버 오류가 발생했습니다.")
                }
                else -> {
                    Log.e(TAG, "결제 확인 실패: ${response.code()}")
                    NetworkResult.Error("결제 확인에 실패했습니다. (${response.code()})")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "결제 확인 중 예외 발생", e)
            NetworkResult.Error(e.message ?: "네트워크 오류가 발생했습니다.")
        }
    }
}

sealed class NetworkResult<T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error<T>(val message: String, val code: Int? = null) : NetworkResult<T>()
    data class Loading<T>(val isLoading: Boolean = true) : NetworkResult<T>()
}