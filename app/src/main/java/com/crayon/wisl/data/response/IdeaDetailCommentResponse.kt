package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

// ===== 아이디어 댓글 목록 조회 Response =====
data class IdeaDetailCommentResponse(
    @SerializedName("comments")
    val comments: List<CommentDto>
)

data class CommentDto(
    @SerializedName("commentId")
    val commentId: Int,

    @SerializedName("authorInfo")
    val authorInfo: AuthorInfo,

    @SerializedName("content")
    val content: String,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("isMine")
    val isMine: Boolean
)