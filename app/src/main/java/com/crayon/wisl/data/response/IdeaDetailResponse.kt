
package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class IdeaDetailResponse(
    @SerializedName("ideaId")
    val ideaId: Int,

    @SerializedName("authorInfo")
    val authorInfo: AuthorInfo,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("likedCount")
    val likedCount: Int,

    @SerializedName("imageUrls")
    val imageUrls: List<String>,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("isMine")
    val isMine: Boolean
)