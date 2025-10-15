package com.crayon.wisl.entity.response

data class PopularPost(
    val id: Int,
    val author: String,
    val timeAgo: String,
    val title: String,
    val content: String,
    val category: String,
    val likes: Int? = null,
    val comments: Int? = null,
    val imageUrl: String? = null
)