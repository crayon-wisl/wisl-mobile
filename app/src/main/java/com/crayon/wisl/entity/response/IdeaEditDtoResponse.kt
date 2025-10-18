package com.crayon.wisl.entity.response

data class IdeaEditDto(
    val id: Long,
    val title: String,
    val content: String,
    val category: String,
    val imageUrl: String? = null
)