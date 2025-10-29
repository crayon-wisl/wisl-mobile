package com.crayon.wisl.data.request

import kotlinx.serialization.Serializable

@Serializable
data class CommentRegisterRequest(
    val comment: String,
    val createdAt: String,     // ISO8601
    val password: String? = null,
    val parentId: Long? = null
)