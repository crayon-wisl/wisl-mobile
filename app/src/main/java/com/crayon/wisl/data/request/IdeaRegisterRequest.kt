package com.crayon.wisl.data.request

data class IdeaRegisterRequest(
    val title: String,
    val content: String,
    val category: String,
    val imageUrls: List<String> = emptyList()
)