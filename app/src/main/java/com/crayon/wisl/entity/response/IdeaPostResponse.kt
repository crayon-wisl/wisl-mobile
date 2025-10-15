package com.crayon.wisl.entity.response

data class IdeaPost(
    val id: Int,
    val author: String,
    val timeAgo: String,
    val title: String,
    val content: String,
    val imageUrl: String? = null,
    val likes: Int? = null,
    val comments: Int? = null
)
