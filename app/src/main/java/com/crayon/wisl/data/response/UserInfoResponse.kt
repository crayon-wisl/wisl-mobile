package com.crayon.wisl.data.response

data class UserInfoResponse(
    val id: Long,           // ← userId가 아닌 id로 변경
    val email: String,
    val role: String,       // "USER" or "COMPANY"
    val profileImage: String?,
    val point: Int,
    val nickname: String?,
    val gender: String?,
    val age: String?,
    val companyName: String?,
    val businessNumber: String?
)