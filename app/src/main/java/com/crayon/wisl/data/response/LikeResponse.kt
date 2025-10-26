package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class LikeResponse(
    val planningId: Long,
    val liked: Boolean,
    val likeCount: Int
)