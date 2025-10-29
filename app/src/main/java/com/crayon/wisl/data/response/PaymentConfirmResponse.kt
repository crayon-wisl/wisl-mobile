package com.crayon.wisl.data.response

// ============================================
// 결제 내역 관련 Response Models
// ============================================

// 결제 내역 DTO
data class PaymentHistoryDto(
    val articleId: Int,
    val articleName: String,
    val thumbnailUrl: String?,
    val premium: Boolean,
    val price: Int,
    val payDate: String, // "2025-06-27T04:55:41.493Z" 형식
    val startDate: String,
    val endDate: String
)

// ============================================
// 결제 준비 관련 Request/Response Models
// ============================================

// 결제 준비 요청
data class PaymentPrepareRequest(
    val amount: Int,
    val orderName: String?
)

// 결제 준비 응답
data class PaymentPrepareResponse(
    val orderId: String,
    val paymentUrl: String  // Int가 아니라 String으로 수정
)

// ============================================
// 결제 확인 관련 Request/Response Models
// ============================================

// 결제 확인 요청
data class PaymentConfirmRequest(
    val paymentKey: String,
    val orderId: String,
    val amount: Int
)

// 결제 확인 응답
data class PaymentConfirmResponse(
    val orderId: String,
    val paymentKey: String,
    val amount: Int,
    val approvedAt: String
)