package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.R
import com.crayon.wisl.data.model.Author
import com.crayon.wisl.data.model.Comment
import com.crayon.wisl.data.model.DummyData
import com.crayon.wisl.data.model.IdeaDetail
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.LLightGray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDetailScreen(
    ideaDetail: IdeaDetail = DummyData.sampleIdeaDetail
) {
    var commentText by remember { mutableStateOf("") }

    // 게시글 좋아요 상태 관리
    var isPostLiked by remember { mutableStateOf(ideaDetail.isLiked) }
    var postLikeCount by remember { mutableStateOf(ideaDetail.likeCount) }

    // 전체 댓글 수 계산 (댓글 + 대댓글)
    val totalCommentCount = remember(ideaDetail) {
        ideaDetail.comments.size + ideaDetail.comments.sumOf { it.replies.size }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(White)
    ) {
        // 스크롤 가능한 콘텐츠 영역
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // 작성자 정보
            AuthorHeader(
                author = ideaDetail.author,
                timestamp = ideaDetail.createdAt
            )

            // 제목
            Text(
                text = ideaDetail.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Black,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 본문
            Text(
                text = ideaDetail.content,
                color = Gray_01,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 이미지 (있을 경우)
            if (ideaDetail.images.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 16.dp),
                    color = LLightGray,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_image_add),
                            contentDescription = "이미지",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Unspecified
                        )
                    }
                }
            }

            // 좋아요, 댓글 수
            InteractionBar(
                commentCount = totalCommentCount,
                likeCount = postLikeCount,
                isLiked = isPostLiked,
                onLikeClick = {
                    if (isPostLiked) {
                        // 좋아요 취소
                        isPostLiked = false
                        postLikeCount = postLikeCount - 1
                    } else {
                        // 좋아요 추가
                        isPostLiked = true
                        postLikeCount = postLikeCount + 1
                    }
                },
                onShareClick = { /* 공유 */ }
            )

            Divider(
                color = Dark_Navy_01,
                thickness = 1.5.dp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 댓글 목록
            ideaDetail.comments.forEach { comment ->
                CommentItem(comment = comment)

                // 대댓글
                comment.replies.forEach { reply ->
                    CommentItem(
                        comment = reply,
                        isReply = true
                    )
                }
                Divider(
                    color = LLightGray,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // 댓글 입력 영역
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 16.dp,
            tonalElevation = 3.dp,
            color = White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 커스텀 TextField with 전송 버튼
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(
                            elevation = 2.dp,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .background(
                            color = White,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = LLightGray,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (commentText.isEmpty()) {
                                Text(
                                    text = "댓글을 입력하세요.",
                                    color = Gray_01,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 16.sp,
                                    color = Black
                                )
                            )
                        }

                        // TextField 안의 전송 버튼
                        IconButton(
                            onClick = {
                                if (commentText.isNotBlank()) {
                                    // TODO: 댓글 전송 로직
                                    commentText = ""
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_send),
                                contentDescription = "전송",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 좋아요 버튼 (게시글 좋아요 상태와 연동)
                IconButton(
                    onClick = {
                        if (isPostLiked) {
                            // 좋아요 취소
                            isPostLiked = false
                            postLikeCount = postLikeCount - 1
                        } else {
                            // 좋아요 추가
                            isPostLiked = true
                            postLikeCount = postLikeCount + 1
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = if (isPostLiked) Yellow_02 else Main_Navy,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "좋아요",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AuthorHeader(
    author: Author,
    timestamp: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 프로필 아이콘
        Surface(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                modifier = Modifier
                    .background(White)
                    .border(1.dp, Main_Navy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_profile_img_1),
                    contentDescription = "프로필",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                fontSize = 18.sp,
                text = author.name,
                color = Dark_Navy_01,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = timestamp,
                color = Gray_01,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun InteractionBar(
    commentCount: Int,
    likeCount: Int,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 댓글 수
        Icon(
            painter = painterResource(R.drawable.ic_comment),
            contentDescription = "댓글",
            modifier = Modifier.size(20.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = commentCount.toString(),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = Dark_Navy_01
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 좋아요 수
        IconButton(
            onClick = onLikeClick,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_heart_filled),
                contentDescription = "좋아요",
                modifier = Modifier.size(20.dp),
                tint = if (isLiked) Yellow_02 else Main_Navy
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = likeCount.toString(),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = if (isLiked) Yellow_02 else Main_Navy
        )

        Spacer(modifier = Modifier.weight(1f))

        // 공유 버튼
        IconButton(onClick = onShareClick) {
            Icon(
                painter = painterResource(R.drawable.ic_share_btn),
                contentDescription = "공유",
                tint = Dark_Navy_01,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun CommentItem(
    comment: Comment,
    isReply: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isReply) 36.dp else 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 8.dp
            )
    ) {
        if (isReply) {
            Icon(
                painter = painterResource(R.drawable.ic_reply),
                contentDescription = "대댓글",
                modifier = Modifier
                    .size(24.dp)
                    .padding(top = 4.dp),
                tint = Dark_Navy_01
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        // 프로필 아이콘
        Surface(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
            color = White
        ) {
            Box(
                modifier = Modifier
                    .background(White)
                    .border(1.dp, Main_Navy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_profile_2),
                    contentDescription = "프로필",
                    modifier = Modifier.size(36.dp),
                    tint = Color.Unspecified
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = comment.author.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = Dark_Navy_01
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 좋아요 수 표시만
                    if (comment.likeCount > 0 || comment.isLiked) {
                        Icon(
                            painter = painterResource(R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            modifier = Modifier.size(16.dp),
                            tint = if (comment.isLiked) Yellow_02 else Main_Navy
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = comment.likeCount.toString(),
                            fontSize = 14.sp,
                            color = if (comment.isLiked) Yellow_02 else Main_Navy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // 더보기 아이콘
                    IconButton(
                        onClick = { /* 더보기 */ },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "더보기",
                            tint = Dark_Navy_01
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // 댓글 내용과 작성시간
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = comment.content,
                    color = Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = comment.createdAt,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Gray_01
                )
            }
        }
    }
}