// com/crayon/wisl/data/response/PlanningDtos.kt
package com.crayon.wisl.data.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: Long,
    val name: String,
    val profile: String
)

@Serializable
data class PlanningResponse(
    val id: Long,
    val title: String,
    val description: String,
    val category: Category,          // APPLICATION, BOOKS
    val proposalNum: Int,
    val status: PlanningStatus,      // NOT_MATCHED, MATCHING, MATCHED
    val createdAt: String,           // ISO8601
    val planner: UserResponse? = null
)

@Serializable
enum class Category(val displayName: String) {
    @SerialName("DIGITAL_IT")           DIGITAL_IT("디지털·IT"),
    @SerialName("GAME_ENTERTAINMENT")   GAME_ENTERTAINMENT("게임·엔터테인먼트"),
    @SerialName("CONTENT_MEDIA")        CONTENT_MEDIA("콘텐츠·미디어"),
    @SerialName("DESIGN_BRANDING")      DESIGN_BRANDING("디자인·브랜딩"),
    @SerialName("FASHION_BEAUTY")       FASHION_BEAUTY("패션·뷰티"),
    @SerialName("FOOD_FNB")             FOOD_FNB("푸드·F&B"),
    @SerialName("LIVING_LIFESTYLE")     LIVING_LIFESTYLE("리빙·라이프스타일"),
    @SerialName("CULTURE_ART")          CULTURE_ART("문화·예술"),
    @SerialName("MUSIC_SOUND")          MUSIC_SOUND("음악·사운드"),
    @SerialName("PUBLISHING_LITERATURE")PUBLISHING_LITERATURE("출판·문학"),
    @SerialName("SOCIAL_ENVIRONMENT")   SOCIAL_ENVIRONMENT("사회·환경"),
    @SerialName("EDUCATION_KIDS")       EDUCATION_KIDS("교육·키즈"),
    @SerialName("TECH_STARTUP")         TECH_STARTUP("테크·스타트업"),
    @SerialName("JEWELRY_ACCESSORY")    JEWELRY_ACCESSORY("주얼리·잡화");

    companion object {
        fun fromDisplayName(kor: String): Category? =
            entries.firstOrNull { it.displayName == kor }
    }
}
@Serializable enum class PlanningStatus { NOT_MATCHED, MATCHING, MATCHED }

@Serializable
data class PlanningsScrollResponse(
    val plannings: List<PlanningResponse>
)

@Serializable
data class SliceResponsePlanningsScrollResponse(
    val content: PlanningsScrollResponse,
    val hasNext: Boolean,
    val nextCursor: String? = null
)

@Serializable
data class PlanningDetailResponse(
    val id: Long,
    val title: String,
    val content: String,
    val planningFile: String?,
    val category: Category,
    val status: PlanningStatus,
    val suggestNum: Int,
    val planner: PlannerListResponse,
    val likeNum: Int,
    val shareNum: Int,
    val userLiked: Boolean,
    val userSuggested: Boolean
)

@Serializable
data class PlannerListResponse(
    val id: Long,
    val name: String,
    val description: String,
    val image: String
)
