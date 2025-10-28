package com.crayon.wisl.data.request

data class CompanySignUpRequest(
    val email: String,
    val password: String,
    val role: String,           // "COMPANY"
    val companyName: String,
    val businessNumber: String
)