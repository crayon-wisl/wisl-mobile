package com.crayon.wisl.data.response

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.gson.annotations.SerializedName

data class AlarmItem(
    @SerializedName("id")
    val id: Int,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("type")
    val type: String,  // "CHAT_NEW_MESSAGE" 등

    @SerializedName("referenceId")
    val referenceId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("icon")
    val icon: String,

    @SerializedName("readed")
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
        // 간단한 형식으로 변환 (실제로는 시간 계산 로직 필요)
        return try {
            // ISO 8601 형식 파싱하여 시간차이 계산
            // 임시로 간단한 형식만 반환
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

data class AlarmListResponse(
    val alarms: List<AlarmItem>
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