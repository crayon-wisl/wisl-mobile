package com.crayon.wisl.data.request

data class SignUpRequest(
    val email: String,
    val password: String,
    val role: String,        // "USER"
    val nickname: String,
    val gender: String,      // "male" or "female"
    val age: String          // "20대", "30대", etc.
)