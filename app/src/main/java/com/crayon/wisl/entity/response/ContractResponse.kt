package com.crayon.wisl.entity.response

// 계약서 데이터 모델
data class Contract(
    val id: String,
    val userType: UserType,
    val companyName: String? = null, // 유저일 때만 표시
    val date: String,
    val author: String,
    val title: String,
    val matchingCount: Int
)

enum class UserType {
    USER,    // 유저 (회사명 표시)
    COMPANY  // 기업 (회사명 미표시)
}