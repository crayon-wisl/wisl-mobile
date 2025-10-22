package com.crayon.wisl.data.response

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String? = null
)