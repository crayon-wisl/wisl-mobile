package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

/**
 * 사용자별 기획안 '좋아요' 목록 아이템 (UI에서도 직접 사용)
 */
data class PlanLikeResponse(
    @SerializedName("planningId")
    val planningId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("proposalNum")
    val proposalNum: Int,

    @SerializedName("createdAt")
    val createdAt: String,   // 예: "2025-10-25T14:50:20.206Z"

    @SerializedName("category")
    val category: String     // 예: "APPLICATION"
) {
    /** UI용 날짜 포맷: 2025-10-25 → 2025.10.25 */
    val displayDate: String
        get() = createdAt.substring(0, 10).replace("-", ".")
}
