package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class CommentUpdateResponse(
    val id: Long,
    val comment: String,
    val userId: Long
)