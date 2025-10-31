package com.crayon.wisl.data.response

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.gson.annotations.SerializedName

data class AlarmListResponse(
    @SerializedName("id")
    val notificationId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("message")
    val body: String,

    @SerializedName("icon")
    val icon: String,

    @SerializedName("type")
    val type: String,  // "CHAT_NEW_MESSAGE" 등

    @SerializedName("isRead")
    val isRead: Boolean = false,

    @SerializedName("createdAt")
    val createdAt: String
) {
    // UI에서 사용할 알림 아이콘 타입 변환
    fun getIconType(): AlarmIconType {
        return when (type) {
            "CHAT_NEW_MESSAGE" -> AlarmIconType.CHAT
            "COMMENT" -> AlarmIconType.COMMENT
            "PROPOSAL_ACCEPTED" -> AlarmIconType.PROPOSAL_ACCEPTED
            "PROPOSAL_REJECTED" -> AlarmIconType.PROPOSAL_REJECTED
            "FUNDING_PAYMENT_SUCCESS" -> AlarmIconType.FUNDING_PAYMENT_SUCCESS
            "FUNDING_PAYMENT_FAILED" -> AlarmIconType.FUNDING_PAYMENT_FAILED
            "FUNDING_FAILED" -> AlarmIconType.FUNDING_FAILED
            else -> AlarmIconType.COMMENT
        }
    }

    // UI에서 사용할 시간 표시 변환
    @RequiresApi(Build.VERSION_CODES.O)
    fun getTimeAgo(): String {
        return try {
            val instant = java.time.Instant.parse(createdAt)
            val now = java.time.Instant.now()
            val duration = java.time.Duration.between(instant, now)

            when {
                duration.toMinutes() < 1 -> "방금 전"
                duration.toMinutes() < 60 -> "${duration.toMinutes()}분 전"
                duration.toHours() < 24 -> "${duration.toHours()}시간 전"
                duration.toDays() < 7 -> "${duration.toDays()}일 전"
                duration.toDays() < 30 -> "${duration.toDays() / 7}주 전"
                else -> "${duration.toDays() / 30}개월 전"
            }
        } catch (e: Exception) {
            createdAt.substring(0, 10) // 실패시 날짜만 표시
        }
    }
}

enum class AlarmIconType {
    CHAT,                       // 채팅
    COMMENT,                    // 댓글
    PROPOSAL_ACCEPTED,          // 제안서 수락
    PROPOSAL_REJECTED,          // 제안서 거절
    FUNDING_PAYMENT_SUCCESS,    // 펀딩 결제 성공
    FUNDING_PAYMENT_FAILED,     // 펀딩 결제 실패
    FUNDING_FAILED              // 펀딩 실패
}