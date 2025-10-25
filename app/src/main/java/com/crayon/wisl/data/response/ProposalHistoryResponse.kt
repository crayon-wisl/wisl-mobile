package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

/**
 * GET /proposals/history 응답 아이템
 * planning: 제안서가 연결된 기획안 기본 정보
 * proposal: 제안서 기본 정보
 */
data class ProposalHistoryResponse(
    @SerializedName("planning") val planning: PlanningInfo,
    @SerializedName("proposal") val proposal: ProposalInfo
) {
    data class PlanningInfo(
        @SerializedName("id") val id: Int,
        @SerializedName("category") val category: String,   // 예: "APPLICATION"
        @SerializedName("title") val title: String,         // 기획안 제목
        @SerializedName("suggestNum") val suggestNum: Int,
        @SerializedName("plannerName") val plannerName: String
    )

    data class ProposalInfo(
        @SerializedName("id") val id: Int,
        @SerializedName("title") val title: String,         // 제안서 제목
        @SerializedName("createdAt") val createdAt: String, // 예: "2025-10-25T15:01:48.186Z"
        @SerializedName("status") val status: String        // "ACCEPTED" | "REJECTED" | "WAITING"(가정)
    ) {
        val displayDate: String
            get() = createdAt.substring(0, 10).replace("-", ".")

        val displayStatusKo: String
            get() = when (status) {
                "ACCEPTED" -> "수락"
                "REJECTED" -> "거절"
                else -> "응답 대기 중"
            }
    }
}
