package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class IdeaResponse(
    @SerializedName("ideas")
    val ideas: List<Idea>,

    @SerializedName("hasNext")
    val hasNext: Boolean
)

data class Idea(
    @SerializedName("ideaId")  // ✅ ideasId -> ideaId로 변경
    val ideaId: Int,

    @SerializedName("authorInfo")
    val authorInfo: AuthorInfo,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("thumbnailUrl")
    val thumbnailUrl: String?,

    @SerializedName("likedCount")  // ✅ likeCount -> likedCount로 변경
    val likedCount: Int,

    @SerializedName("imageCount")
    val imageCount: Int,

    @SerializedName("likeId")  // ✅ 추가
    val likeId: Int?,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("commentCount")
    val commentCount: Int?
) {
    // UI 표시용 변환된 값들
    val displayCategory: String
        get() = when (category) {
            "DIGITAL_IT" -> "디지털/IT"
            "HEALTH" -> "건강"
            "FASHION" -> "패션"
            "FOOD" -> "음식"
            "EDUCATION" -> "교육"
            else -> category
        }

    val displayDate: String
        get() = try {
            val dateTime = java.time.LocalDateTime.parse(createdAt, java.time.format.DateTimeFormatter.ISO_DATE_TIME)
            dateTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd"))
        } catch (e: Exception) {
            createdAt.take(10).replace("-", ".")
        }

    val displayLikes: String
        get() = if (likedCount >= 1000) "999+" else likedCount.toString()

    val displayComments: String
        get() = commentCount?.let {
            if (it >= 1000) "999+" else it.toString()
        } ?: "0"
}

data class AuthorInfo(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profileImage")
    val profileImage: String?
)