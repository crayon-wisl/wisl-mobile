package com.crayon.wisl.data.model

// 아이디어 상세 DTO
data class IdeaDetail(
    val id: Long,
    val author: Author,
    val title: String,
    val content: String,
    val images: List<String>,
    val createdAt: String,
    val commentCount: Int,
    val likeCount: Int,
    val isLiked: Boolean,
    val comments: List<Comment>
)

// 작성자 정보
data class Author(
    val id: Long,
    val name: String,
    val profileImage: String?
)

// 댓글 DTO
data class Comment(
    val id: Long,
    val author: Author,
    val content: String,
    val createdAt: String,
    val likeCount: Int,
    val isLiked: Boolean,
    val replies: List<Comment> = emptyList()
)

// 더미 데이터
object DummyData {
    val sampleIdeaDetail = IdeaDetail(
        id = 1L,
        author = Author(
            id = 1L,
            name = "작성자",
            profileImage = null
        ),
        title = "이번 주 스터디 공지",
        content = "가나다라마바사아자차카타파하\n안녕하세요 안녕하세요 여기는 내용입니다.\n안녕하세요 반갑습니다 감사합니다 내용입니다.",
        images = listOf("https://picsum.photos/400/300?random=1"),
        createdAt = "09/10 22:37",
        commentCount = 3,
        likeCount = 15,
        isLiked = false,
        comments = listOf(
            Comment(
                id = 1L,
                author = Author(2L, "사용자", null),
                content = "대답",
                createdAt = "09/10 22:37",
                likeCount = 5,
                isLiked = false
            ),
            Comment(
                id = 2L,
                author = Author(3L, "사용자", null),
                content = "대답.",
                createdAt = "09/10 22:37",
                likeCount = 3,
                isLiked = true,
                replies = listOf(
                    Comment(
                        id = 3L,
                        author = Author(4L, "사용자", null),
                        content = "대답의 대답",
                        createdAt = "09/10 22:37",
                        likeCount = 1,
                        isLiked = false
                    )
                )
            ),
            Comment(
                id = 4L,
                author = Author(5L, "김철수", null),
                content = "좋은 내용이네요! 다음 스터디 때 꼭 참석하겠습니다.",
                createdAt = "09/10 23:15",
                likeCount = 12,
                isLiked = true,
                replies = listOf(
                    Comment(
                        id = 5L,
                        author = Author(1L, "작성자", null),
                        content = "감사합니다! 기대하고 있을게요",
                        createdAt = "09/11 09:20",
                        likeCount = 2,
                        isLiked = false
                    )
                )
            ),
            Comment(
                id = 6L,
                author = Author(6L, "이영희", null),
                content = "궁금한게 있는데 시간은 몇시부터인가요?",
                createdAt = "09/11 10:05",
                likeCount = 0,
                isLiked = false
            )
        )
    )
}