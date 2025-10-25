package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

/**
 * 기획안 목록 조회 API 응답 DTO (UI에서도 직접 사용)
 */
data class PlanListResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("category")
    val category: String,   // 예: "APPLICATION"

    @SerializedName("suggestNum")
    val suggestNum: Int,

    @SerializedName("status")
    val status: String,     // 예: "NOT_MATCHED", "IN_PROGRESS", "MATCHED"

    @SerializedName("createdAt")
    val createdAt: String   // 예: "2025-10-25T13:22:02.458Z"
) {
    /**
     * UI에서 바로 쓸 수 있는 날짜 변환 값
     * 2025-10-25T13:22:02.458Z -> 2025.10.25
     */
    val displayDate: String
        get() = createdAt.substring(0, 10).replace("-", ".")

    /**
     * UI에서 바로 쓸 수 있는 상태 한글 변환 값
     */
    val displayStatus: String
        get() = when (status) {
            "NOT_MATCHED" -> "매칭 전"
            "IN_PROGRESS" -> "진행 중"
            "MATCHED" -> "완료"
            else -> "매칭 전"
        }
}
