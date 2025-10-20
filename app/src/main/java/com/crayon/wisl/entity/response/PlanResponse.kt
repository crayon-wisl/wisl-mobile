package com.crayon.wisl.entity.response

data class Plan(
    val id: Int,
    val title: String,
    val content: String,
    val likes: String,
    val matchingStatus: MatchingStatus, // "전", "완료"
    val date: String,
    val category: String
)

enum class MatchingStatus(val displayName: String) {
    IN_PROGRESS("전"),
    COMPLETED("완료")
}