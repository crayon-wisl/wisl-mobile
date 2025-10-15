package com.crayon.wisl.entity.response

data class IdeaPost(
    val id: Int,
    val author: String,
    val timeAgo: String,
    val title: String,
    val content: String,
    val imageUrl: String?,
    val likes: Int?,
    val comments: Int?,
    val category: String
)