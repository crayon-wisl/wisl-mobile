package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class PlanningCommentHistoryResponse(
    @SerializedName("planningId") val planningId: Long,
    @SerializedName("commentId") val commentId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("suggestNum") val suggestNum: Int,
    @SerializedName("status") val status: String,
    @SerializedName("createdAt") val createdAt: String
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

    val displayStatus: String
        get() = when (status) {
            "NOT_MATCHED" -> "매칭 전"
            "MATCHING" -> "매칭 중"
            "MATCHED" -> "매칭 완료"
            else -> status
        }

    val displayDate: String
        get() {
            // TODO: ISO8601 → "YYYY.MM.DD" 포맷 변환
            return createdAt.take(10).replace("-", ".")
        }
}
