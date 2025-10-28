package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class IdeaResponse(
    @SerializedName("ideas")
    val ideas: List<Idea>,

    @SerializedName("hasNext")
    val hasNext: Boolean
)

data class Idea(
    @SerializedName("ideasId")
    val ideasId: Int,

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

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("imageCount")
    val imageCount: Int,

    @SerializedName("likeCount")
    val likeCount: Int
)

data class AuthorInfo(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profileImage")
    val profileImage: String?
)