package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class CommentRegisterResponse(
    val commentId: Long,
    val comment: String,
    val userId: Long,
    val userName: String,
    val profileUrl: String,
    val createdAt: String,
    val parentId: Long? = null,
    val hasPassword: Boolean
)