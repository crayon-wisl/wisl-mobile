package com.crayon.wisl.entity.response

data class Post(
    val id: Int,
    val content: String,
    val likes: String,
    val comments: String,
    val category: String,
    val date: String,
    val imageUrl: String? = null
)