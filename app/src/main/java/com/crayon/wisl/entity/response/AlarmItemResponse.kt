package com.crayon.wisl.entity.response

data class AlarmItem(
    val id: Int,
    val icon: AlarmIconType,
    val title: String,
    val description: String,
    val timeAgo: String,
    val isRead: Boolean = false
)

enum class AlarmIconType {
    CHAT,           // 채팅
    COMMENT,        // 댓글
    PROPOSAL_ACCEPTED,    // 제안서 수락
    PROPOSAL_REJECTED,    // 제안서 거절
    FUNDING_PAYMENT_SUCCESS,  // 펀딩 결제 성공
    FUNDING_PAYMENT_FAILED,   // 펀딩 결제 실패
    FUNDING_FAILED          // 펀딩 실패
}