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
)

data class AuthorInfo(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profileImage")
    val profileImage: String?
)