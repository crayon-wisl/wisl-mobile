package com.crayon.wisl.entity.response

data class FundingItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val date: String,
    val imageUrl: String? = null,
    val deliveryDate: String? = null,
    val status: FundingStatus
)

enum class FundingStatus {
    SUCCESS,   // 후원 성공
    ONGOING,   // 후원 진행 중
    FAILED     // 후원 실패
}