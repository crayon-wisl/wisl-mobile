package com.crayon.wisl.data.response

data class FundingItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val date: String,
    val imageUrl: String? = null,
    val deliveryDate: String? = null,
    val status: FundingStatus
)