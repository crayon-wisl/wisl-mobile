package com.crayon.wisl.data.response

data class LikeToggleResponse(
    val isLiked: Boolean,
    val likedCount: Int? = null // 서버가 보내주면 사용, 아니면 클라이언트에서 증감
)