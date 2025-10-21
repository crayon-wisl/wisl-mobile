package com.crayon.wisl.data.response

data class PointHistory(
    val date: String,
    val type: String,
    val amount: Int,
    val isPlus: Boolean
)