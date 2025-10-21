package com.crayon.wisl.data.response

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String?,
    val userId: String,
    val email: String,
    val name: String?
)