package com.crayon.wisl.data.response

data class IdeaEditDto(
    val id: Long,
    val title: String,
    val content: String,
    val category: String,
    val imageUrls: List<String> = emptyList()
)