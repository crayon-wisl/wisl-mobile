package com.crayon.wisl.data.response

data class IdeaDetail(
    val ideaId: Int,
    val author: Author,
    val title: String,
    val content: String,
    val category: String,
    val imageUrls: List<String>,
    val createdAt: String,
    val likeCount: Int,
    val isLiked: Boolean,
    val isMine: Boolean
)

data class Author(
    val id: Int,
    val name: String,
    val profileImage: String?
)

// 댓글은 DetailScreen에서 별도로 관리
data class Comment(
    val id: Int,
    val author: Author,
    val content: String,
    val createdAt: String,
    val isMine: Boolean,
    val likeCount: Int = 0,  // ✅ 추가
    val isLiked: Boolean = false,  // ✅ 추가
    val isDeleted: Boolean = false,
    val replies: List<Comment> = emptyList()
)