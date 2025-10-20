package com.crayon.wisl.entity.response

data class Funding(
    val id: Int,
    val title: String,
    val category: String,
    val currentAmount: String,
    val targetAmount: String,
    val percentage: Int,
    val supporterCount: String,
    val date: String,
    val imageUrl: String? = null
)