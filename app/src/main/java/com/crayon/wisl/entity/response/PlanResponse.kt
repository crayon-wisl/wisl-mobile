package com.crayon.wisl.entity.response

data class Plan(
    val id: Int,
    val title: String,
    val content: String,
    val likes: String,
    val matchingStatus: MatchingStatus, // "전", "중", "완료"
    val date: String,
    val category: String
)

enum class MatchingStatus(val displayName: String) {
    BEFORE("전"),
    IN_PROGRESS("중"),
    COMPLETED("완료")
}