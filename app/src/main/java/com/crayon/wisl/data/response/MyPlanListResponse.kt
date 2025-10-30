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

    /**
     * UI에서 바로 쓸 수 있는 카테고리 한글 변환 값
     */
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
