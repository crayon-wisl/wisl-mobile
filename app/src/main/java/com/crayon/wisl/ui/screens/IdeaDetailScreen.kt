package com.crayon.wisl.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FloatingHeart(
    val id: Int,
    val offsetX: Float,
    val duration: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDetailScreen(
    ideaDetail: IdeaDetail = DummyData.sampleIdeaDetail,
    onNavigateToIdeaEdit: () -> Unit
) {
    var commentText by remember { mutableStateOf("") }

    // 게시글 좋아요 상태 관리
    var isPostLiked by remember { mutableStateOf(ideaDetail.isLiked) }
    var postLikeCount by remember { mutableStateOf(ideaDetail.likeCount) }

    // 하트 애니메이션 상태
    var floatingHearts by remember { mutableStateOf<List<FloatingHeart>>(emptyList()) }
    var heartIdCounter by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // 댓글 및 대댓글 관리
    var commentsWithReplies by remember {
        mutableStateOf(ideaDetail.comments.map { comment ->
            comment to comment.replies.toMutableList()
        }.toMutableList())
    }

    // 전체 댓글 수 계산 (댓글 + 대댓글)
    val totalCommentCount = remember(commentsWithReplies) {
        commentsWithReplies.size + commentsWithReplies.sumOf { it.second.size }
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
                timestamp = ideaDetail.createdAt,
                onNavigateToIdeaEdit = onNavigateToIdeaEdit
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

            // 이미지 (있을 경우에만 표시)
            if (ideaDetail.images.isNotEmpty()) {
                AsyncImage(
                    model = ideaDetail.images.first(),
                    contentDescription = "게시글 이미지",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = 16.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(16.dp))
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
            commentsWithReplies.forEachIndexed { index, (comment, replies) ->
                CommentItem(
                    comment = comment,
                    onReplyAdded = { replyContent ->
                        // 새 대댓글 생성
                        val newReply = Comment(
                            id = System.currentTimeMillis().toLong(),
                            author = Author(
                                id = 0,
                                name = "나",
                                profileImage = ""
                            ),
                            content = replyContent,
                            createdAt = "방금 전",
                            likeCount = 0,
                            isLiked = false,
                            replies = emptyList()
                        )
                        // 대댓글 추가
                        commentsWithReplies = commentsWithReplies.toMutableList().apply {
                            this[index] = comment to (replies + newReply).toMutableList()
                        }
                    },
                    onCommentDeleted = {
                        // 댓글과 모든 대댓글 삭제
                        commentsWithReplies = commentsWithReplies.toMutableList().apply {
                            removeAt(index)
                        }
                    }
                )

                // 대댓글
                replies.forEachIndexed { replyIndex, reply ->
                    CommentItem(
                        comment = reply,
                        isReply = true,
                        onReplyAdded = {}, // 대댓글의 대댓글은 처리하지 않음
                        onCommentDeleted = {
                            // 대댓글만 삭제
                            commentsWithReplies = commentsWithReplies.toMutableList().apply {
                                this[index] = comment to replies.toMutableList().apply {
                                    removeAt(replyIndex)
                                }
                            }
                        }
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
        Box(modifier = Modifier.fillMaxWidth()) {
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

                                // 하트 애니메이션 생성 (8~12개)
                                val newHearts = List(Random.nextInt(8, 13)) { index ->
                                    FloatingHeart(
                                        id = heartIdCounter++,
                                        offsetX = Random.nextFloat() * 80f - 40f,
                                        duration = Random.nextInt(800, 1200)
                                    )
                                }
                                floatingHearts = floatingHearts + newHearts

                                // 애니메이션 후 제거
                                coroutineScope.launch {
                                    delay(1200)
                                    floatingHearts = floatingHearts.filterNot {
                                        newHearts.any { new -> new.id == it.id }
                                    }
                                }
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

            // 떠오르는 하트들 (Surface 밖에 배치)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
                    .size(40.dp)
            ) {
                floatingHearts.forEach { heart ->
                    FloatingHeartAnimation(heart = heart)
                }
            }
        }
    }
}

@Composable
fun FloatingHeartAnimation(heart: FloatingHeart) {
    val infiniteTransition = rememberInfiniteTransition(label = "heart_${heart.id}")

    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = heart.duration,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "offsetY_${heart.id}"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = heart.duration,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha_${heart.id}"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = heart.duration / 2,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale_${heart.id}"
    )

    Icon(
        Icons.Default.Favorite,
        contentDescription = null,
        tint = Yellow_02,
        modifier = Modifier
            .size(16.dp)
            .offset(x = heart.offsetX.dp, y = offsetY.dp)
            .graphicsLayer(
                alpha = alpha,
                scaleX = scale,
                scaleY = scale
            )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorHeader(
    author: Author,
    timestamp: String,
    onNavigateToIdeaEdit: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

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

        Column(modifier = Modifier.weight(1f)) {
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

        // 더보기 아이콘 및 드롭다운 메뉴
        ExposedDropdownMenuBox(
            expanded = expandedMenu,
            onExpandedChange = { expandedMenu = it }
        ) {
            IconButton(
                onClick = { expandedMenu = true },
                modifier = Modifier
                    .size(28.dp)
                    .menuAnchor()
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "더보기",
                    tint = Dark_Navy_01
                )
            }

            ExposedDropdownMenu(
                expanded = expandedMenu,
                onDismissRequest = { expandedMenu = false },
                modifier = Modifier
                    .width(80.dp)
                    .background(White, RoundedCornerShape(8.dp))
                    .border(1.dp, Dark_Navy_01, RoundedCornerShape(8.dp))
            ) {
                // 수정 메뉴
                val editInteractionSource = remember { MutableInteractionSource() }
                val isEditPressed by editInteractionSource.collectIsPressedAsState()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(if (isEditPressed) Main_Navy else White)
                        .clickable(
                            onClick = {
                                expandedMenu = false
                                // TODO: 수정 로직
                                onNavigateToIdeaEdit()
                            },
                            interactionSource = editInteractionSource,
                            indication = null
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "수정",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isEditPressed) White else Dark_Navy_01
                    )
                }

                Divider(
                    color = Dark_Navy_01,
                    thickness = 1.dp
                )

                // 삭제 메뉴
                val deleteInteractionSource = remember { MutableInteractionSource() }
                val isDeletePressed by deleteInteractionSource.collectIsPressedAsState()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(if (isDeletePressed) Main_Navy else White)
                        .clickable(
                            onClick = {
                                expandedMenu = false
                                // TODO: 삭제 로직
                            },
                            interactionSource = deleteInteractionSource,
                            indication = null
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "삭제",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDeletePressed) White else Dark_Navy_01
                    )
                }
            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentItem(
    comment: Comment,
    isReply: Boolean = false,
    onReplyAdded: (String) -> Unit = {},
    onCommentDeleted: () -> Unit = {}
) {
    var expandedMenu by remember { mutableStateOf(false) }

    // 댓글 좋아요 상태 관리
    var isCommentLiked by remember { mutableStateOf(comment.isLiked) }
    var commentLikeCount by remember { mutableStateOf(comment.likeCount) }

    // 댓글 수정 상태 관리
    var isEditing by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(comment.content) }
    var displayContent by remember { mutableStateOf(comment.content) }

    // 대댓글 작성 상태 관리
    var isReplying by remember { mutableStateOf(false) }
    var replyContent by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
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
                        // 좋아요 수 표시 (상태값 사용)
                        if (commentLikeCount > 0 || isCommentLiked) {
                            Icon(
                                painter = painterResource(R.drawable.ic_heart_filled),
                                contentDescription = "좋아요",
                                modifier = Modifier.size(16.dp),
                                tint = if (isCommentLiked) Yellow_02 else Main_Navy
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = commentLikeCount.toString(),
                                fontSize = 14.sp,
                                color = if (isCommentLiked) Yellow_02 else Main_Navy
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // 더보기 아이콘 및 드롭다운 메뉴
                        ExposedDropdownMenuBox(
                            expanded = expandedMenu,
                            onExpandedChange = { expandedMenu = it }
                        ) {
                            IconButton(
                                onClick = { expandedMenu = true },
                                modifier = Modifier
                                    .size(28.dp)
                                    .menuAnchor()
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = "더보기",
                                    tint = Dark_Navy_01
                                )
                            }

                            ExposedDropdownMenu(
                                expanded = expandedMenu,
                                onDismissRequest = { expandedMenu = false },
                                modifier = Modifier
                                    .width(100.dp)
                                    .background(White, RoundedCornerShape(8.dp))
                                    .border(1.dp, Dark_Navy_01, RoundedCornerShape(8.dp))
                            ) {
                                // 대댓글 메뉴 (대댓글이 아닐 때만 표시)
                                if (!isReply) {
                                    val replyInteractionSource = remember { MutableInteractionSource() }
                                    val isReplyPressed by replyInteractionSource.collectIsPressedAsState()

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                            .background(if (isReplyPressed) Main_Navy else White)
                                            .clickable(
                                                onClick = {
                                                    expandedMenu = false
                                                    isReplying = true
                                                    replyContent = ""
                                                },
                                                interactionSource = replyInteractionSource,
                                                indication = null
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "대댓글",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isReplyPressed) White else Dark_Navy_01
                                        )
                                    }

                                    Divider(
                                        color = Dark_Navy_01,
                                        thickness = 1.dp
                                    )
                                }

                                // 좋아요/좋아요 취소 메뉴
                                val likeInteractionSource = remember { MutableInteractionSource() }
                                val isLikePressed by likeInteractionSource.collectIsPressedAsState()

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .background(if (isLikePressed) Main_Navy else White)
                                        .clickable(
                                            onClick = {
                                                expandedMenu = false
                                                if (isCommentLiked) {
                                                    // 좋아요 취소
                                                    isCommentLiked = false
                                                    commentLikeCount = commentLikeCount - 1
                                                } else {
                                                    // 좋아요 추가
                                                    isCommentLiked = true
                                                    commentLikeCount = commentLikeCount + 1
                                                }
                                            },
                                            interactionSource = likeInteractionSource,
                                            indication = null
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isCommentLiked) "좋아요 취소" else "좋아요",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isLikePressed) White else Dark_Navy_01
                                    )
                                }

                                Divider(
                                    color = Dark_Navy_01,
                                    thickness = 1.dp
                                )

                                // 수정 메뉴
                                val editInteractionSource = remember { MutableInteractionSource() }
                                val isEditPressed by editInteractionSource.collectIsPressedAsState()

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .background(if (isEditPressed) Main_Navy else White)
                                        .clickable(
                                            onClick = {
                                                expandedMenu = false
                                                isEditing = true
                                                editedContent = displayContent
                                            },
                                            interactionSource = editInteractionSource,
                                            indication = null
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "수정",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isEditPressed) White else Dark_Navy_01
                                    )
                                }

                                Divider(
                                    color = Dark_Navy_01,
                                    thickness = 1.dp
                                )

                                // 삭제 메뉴
                                val deleteInteractionSource = remember { MutableInteractionSource() }
                                val isDeletePressed by deleteInteractionSource.collectIsPressedAsState()

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .background(if (isDeletePressed) Main_Navy else White)
                                        .clickable(
                                            onClick = {
                                                expandedMenu = false
                                                onCommentDeleted()
                                            },
                                            interactionSource = deleteInteractionSource,
                                            indication = null
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "삭제",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDeletePressed) White else Dark_Navy_01
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 댓글 내용과 작성시간 (수정 모드에 따라 다르게 표시)
                if (isEditing) {
                    // 수정 모드: TextField와 확인/취소 버튼을 같은 라인에
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // TextField
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = White,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Main_Navy,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        ) {
                            if (editedContent.isEmpty()) {
                                Text(
                                    text = "댓글을 입력하세요",
                                    color = Gray_01,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            BasicTextField(
                                value = editedContent,
                                onValueChange = { editedContent = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Black
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // 확인/취소 버튼
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 확인 버튼
                            Text(
                                text = "확인",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Main_Navy,
                                modifier = Modifier
                                    .clickable {
                                        if (editedContent.isNotBlank()) {
                                            displayContent = editedContent
                                            isEditing = false
                                            // TODO: 서버에 수정 요청
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )

                            // 취소 버튼
                            Text(
                                text = "취소",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Gray_01,
                                modifier = Modifier
                                    .clickable {
                                        isEditing = false
                                        editedContent = displayContent
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    val fontScale = LocalDensity.current.fontScale
                    val stackTime = fontScale >= 1.3f  // 필요시 임계값 조절

                    if (!stackTime) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = displayContent,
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
                                color = Gray_01,
                                maxLines = 1
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = displayContent,
                                color = Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = comment.createdAt,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Gray_01,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                }
            }
        }

        // 대댓글 작성 UI (댓글 아래에 들여쓰기되어 표시)
        if (isReplying && !isReply) {
            val fontScale = LocalDensity.current.fontScale
            val stackActions = fontScale >= 1.3f   // 글꼴이 클 때는 버튼을 아래로

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 대댓글 아이콘
                Icon(
                    painter = painterResource(R.drawable.ic_reply),
                    contentDescription = "대댓글",
                    modifier = Modifier.size(24.dp),
                    tint = Dark_Navy_01
                )

                Spacer(modifier = Modifier.width(8.dp))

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

                // ==== 여기부터 기존 Row -> 조건부 Column/Row ====
                if (!stackActions) {
                    // 평소: 한 줄에 TextField와 확인/취소
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // TextField
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(White, RoundedCornerShape(8.dp))
                                .border(1.dp, Main_Navy, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            if (replyContent.isEmpty()) {
                                Text("대댓글을 입력하세요", color = Gray_01, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            BasicTextField(
                                value = replyContent,
                                onValueChange = { replyContent = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Black)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "확인",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Main_Navy,
                                modifier = Modifier
                                    .clickable {
                                        if (replyContent.isNotBlank()) {
                                            onReplyAdded(replyContent)
                                            isReplying = false
                                            replyContent = ""
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "취소",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Gray_01,
                                modifier = Modifier
                                    .clickable {
                                        isReplying = false
                                        replyContent = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    // 글꼴 큼: TextField 위, 확인/취소는 아래 줄 우측 정렬
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(White, RoundedCornerShape(8.dp))
                                .border(1.dp, Main_Navy, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            if (replyContent.isEmpty()) {
                                Text("대댓글을 입력하세요", color = Gray_01, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            BasicTextField(
                                value = replyContent,
                                onValueChange = { replyContent = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Black)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "확인",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Main_Navy,
                                modifier = Modifier
                                    .clickable {
                                        if (replyContent.isNotBlank()) {
                                            onReplyAdded(replyContent)
                                            isReplying = false
                                            replyContent = ""
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "취소",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Gray_01,
                                modifier = Modifier
                                    .clickable {
                                        isReplying = false
                                        replyContent = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                // ==== 조건부 레이아웃 끝 ====
            }
        }

    }
}