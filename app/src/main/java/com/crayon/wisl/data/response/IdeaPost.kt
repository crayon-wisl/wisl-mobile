package com.crayon.wisl.data.response

import android.os.Build
import androidx.annotation.RequiresApi
import com.crayon.wisl.util.calculateTimeAgo

/**
 * UI에서 사용할 아이디어 포스트 모델
 */
data class IdeaPost(
    val id: Int,
    val author: String,
    val timeAgo: String,
    val title: String,
    val content: String,
    val imageUrl: String?,
    val likes: Int?,
    val comments: Int?,
    val category: String
)

/**
 * API Idea 모델을 UI IdeaPost 모델로 변환
 */
@RequiresApi(Build.VERSION_CODES.O)
fun Idea.toIdeaPost(): IdeaPost {
    return IdeaPost(
        id = this.ideasId,
        author = this.authorInfo.nickname,
        timeAgo = calculateTimeAgo(this.createdAt),
        title = this.title,
        content = this.content,
        imageUrl = this.thumbnailUrl,
        likes = this.likeCount,
        comments = null, // API에서 댓글 수를 제공하지 않는 경우
        category = this.category
    )
}