package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

// 샘플 데이터용 (기존)
data class PointHistory(
    val date: String,
    val type: String,
    val amount: Int,
    val isPlus: Boolean
)

// API 응답용
data class PointHistoryResponse(
    @SerializedName("totalPoint")
    val totalPoint: Int,

    @SerializedName("pointList")
    val pointList: List<PointItem>
)

data class PointItem(
    @SerializedName("id")
    val id: Int,

    @SerializedName("type")
    val type: String,  // "CHARGE", "FUNDING", etc.

    @SerializedName("useDate")
    val useDate: String,  // "2025-10-30"

    @SerializedName("pointChange")
    val pointChange: Int  // 양수: 충전, 음수: 사용
) {
    // UI 표시용 변환된 값들
    val displayDate: String
        get() = useDate.replace("-", ".")

    val displayType: String
        get() = when (type) {
            "CHARGE" -> "포인트 충전"
            "FUNDING" -> "펀딩 후원"
            "PROMOTION" -> "게시글 홍보"
            "REFUND" -> "환불"
            else -> type
        }

    val isPlus: Boolean
        get() = pointChange > 0

    val displayAmount: String
        get() = "${if (isPlus) "+" else ""}${String.format("%,d", pointChange)}원"
}