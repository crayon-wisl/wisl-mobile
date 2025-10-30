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
    ) {
        val displayCategory: String
            get() = when (category) {
                "DIGITAL_IT" -> "디지털·IT"
                "GAME_ENTERTAINMENT" -> "게임·엔터테인먼트"
                "CONTENT_MEDIA" -> "콘텐츠·미디어"
                "DESIGN_BRANDING" -> "디자인·브랜딩"
                "FASHION_BEAUTY" -> "패션·뷰티"
                "FOOD_FNB" -> "푸드·F&B"
                "LIVING_LIFESTYLE" -> "리빙·라이프스타일"
                "CULTURE_ART" -> "문화·예술"
                "MUSIC_SOUND" -> "음악·사운드"
                "PUBLISHING_LITERATURE" -> "출판·문학"
                "SOCIAL_ENVIRONMENT" -> "사회·환경"
                "EDUCATION_KIDS" -> "교육·키즈"
                "TECH_STARTUP" -> "테크·스타트업"
                "JEWELRY_ACCESSORY" -> "주얼리·잡화"
                else -> category
            }
    }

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
