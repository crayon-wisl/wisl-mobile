package com.crayon.wisl.data.response

data class UiChatMessage(
    val messageId: Long,         // 표시용 ID (timestamp 파싱 실패시 currentTimeMillis)
    val roomId: Long,
    val senderId: Long,
    val senderName: String,
    val receiverId: Long?,       // 1:1이면 값, 일반방이면 null
    val message: String,
    val timestampDisplay: String // "오전 3:05" 같은 표시 문자열
)