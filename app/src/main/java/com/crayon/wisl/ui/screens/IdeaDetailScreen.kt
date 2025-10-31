package com.crayon.wisl.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.key // ★ key 사용
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.crayon.wisl.R
import com.crayon.wisl.data.response.Author
import com.crayon.wisl.data.response.Comment
import com.crayon.wisl.data.response.IdeaDetail
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.LLightGray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02
import com.crayon.wisl.util.formatTimeAgo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FloatingHeart(
    val id: Int,
    val offsetX: Float,
    val duration: Int
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDetailScreen(
    ideaDetail: IdeaDetail,  // ✅ API로 받아온 실제 데이터
    comments: List<Comment> = emptyList(),  // ✅ API로 받아온 댓글
    onNavigateToIdeaEdit: () -> Unit,
    onDeleteIdea: (Int) -> Unit,
    onToggleLike: () -> Unit,       // ✅ 추가: VM의 toggleLike 를 넘겨받음
    likeInFlight: Boolean = false,   // ✅ 추가: 중복 탭 방지용
    onSendComment: (String) -> Unit,      // ✅ 추가: 전송 콜백
    sendInFlight: Boolean = false,         // ✅ 추가: 전송 중 버튼 비활성화용
    onUpdateComment: (commentId: Int, content: String) -> Unit = { _, _ -> },  // ✅ 추가: 댓글 수정 콜백
    onDeleteComment: (commentId: Int) -> Unit = {},  // ✅ 추가: 댓글 삭제 콜백
    onToggleCommentLike: (commentId: Int) -> Unit = {}  // ✅ 추가: 댓글 좋아요 콜백
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()


    // ⬇️ 스크롤 최하단으로 끌어올릴 앵커 requester
    val bottomBringRequester = remember { BringIntoViewRequester() }

    // ✅ 텍스트필드 포커스 여부 + 키보드(IME) 높이 관찰
    var isCommentTfFocused by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    // IME가 올라오면 bottom 값이 0보다 커짐
    val imeBottom = WindowInsets.ime.getBottom(density)

    var commentText by remember { mutableStateOf("") }

    // ✅ API 데이터로 초기화
    var isPostLiked by remember { mutableStateOf(ideaDetail.isLiked) }
    var postLikeCount by remember { mutableStateOf(ideaDetail.likeCount) }

    // 하트 애니메이션 상태
    var floatingHearts by remember { mutableStateOf<List<FloatingHeart>>(emptyList()) }
    var heartIdCounter by remember { mutableStateOf(0) }

    // ✅ API로 받은 댓글을 직접 매핑 - comments가 바뀌면 recompose되면서 자동 업데이트
    val commentsWithReplies = comments.map { comment ->
        comment to comment.replies.toMutableList()
    }

    android.util.Log.d("IdeaDetailScreen", "🔄 IdeaDetailScreen recompose - 댓글 ${comments.size}개")

    // VM이 바뀌면 동기화
    LaunchedEffect(ideaDetail.isLiked, ideaDetail.likeCount) {
        isPostLiked = ideaDetail.isLiked
        postLikeCount = ideaDetail.likeCount
    }

    var inlineInputFocused by remember { mutableStateOf(false) }

    // ★ 전역 리셋 신호 (tick)
    var uiResetTick by remember { mutableStateOf(0) }

    // ✅ 실제 댓글 개수 계산
    val totalCommentCount = remember(commentsWithReplies) {
        commentsWithReplies.size + commentsWithReplies.sumOf { it.second.size }
    }

    // VM이 바뀌면 동기화
    LaunchedEffect(ideaDetail.isLiked, ideaDetail.likeCount) {
        isPostLiked = ideaDetail.isLiked
        postLikeCount = ideaDetail.likeCount
    }

    // ✅ 키보드가 올라오고(TextField가 포커스된 상태) 즉시 하단으로 스크롤
    LaunchedEffect(isCommentTfFocused, imeBottom) {
        if (isCommentTfFocused && imeBottom > 0) {
            kotlinx.coroutines.yield()
            runCatching { bottomBringRequester.bringIntoView() }
            delay(50)
            runCatching { scrollState.animateScrollTo(scrollState.maxValue) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(White)
            .pointerInput(Unit) { // ★ 빈 곳 탭 → 인라인 상태 닫기
                detectTapGestures { uiResetTick++ }
            }
    ) {
        // ===== 스크롤 가능한 콘텐츠 영역 =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            // ✅ API 데이터로 작성자 정보 표시
            AuthorHeader(
                author = ideaDetail.author,
                timestamp = formatTimeAgo(ideaDetail.createdAt),
                isMine = ideaDetail.isMine,  // ✅ 본인 글 여부
                onNavigateToIdeaEdit = onNavigateToIdeaEdit,
                onDeleteIdea = { onDeleteIdea(ideaDetail.ideaId) }
            )

            // ✅ API 데이터로 제목 표시
            Text(
                text = ideaDetail.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Black,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ✅ API 데이터로 본문 표시
            Text(
                text = ideaDetail.content,
                color = Gray_01,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (ideaDetail.imageUrls.isNotEmpty()) {
                ideaDetail.imageUrls.forEach { imageUrl ->
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "게시글 이미지",
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()  // ✅ 높이를 고정하지 않고 컨텐츠에 맞춤
                            .padding(horizontal = 16.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.FillWidth  // ✅ 너비를 채우고 비율 유지
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ✅ 실제 좋아요/댓글 수 표시
            InteractionBar(
                commentCount = totalCommentCount,
                likeCount = postLikeCount,
                isLiked = isPostLiked,
                onLikeClick = {
                    if (likeInFlight) return@InteractionBar  // ★ 중복 탭 방지

                    uiResetTick++

                    // ★ 낙관적 UI 갱신 (서버 응답 오면 LaunchedEffect로 동기화됨)
                    if (isPostLiked) {
                        isPostLiked = false
                        postLikeCount = (postLikeCount - 1).coerceAtLeast(0)
                    } else {
                        isPostLiked = true
                        postLikeCount += 1

                        // ★ 하트 파티클 애니메이션 (그대로 유지)
                        val newHearts = List(Random.nextInt(8, 13)) {
                            FloatingHeart(
                                id = heartIdCounter++,
                                offsetX = Random.nextFloat() * 80f - 40f,
                                duration = Random.nextInt(800, 1200)
                            )
                        }
                        floatingHearts = floatingHearts + newHearts

                        coroutineScope.launch {
                            delay(1200)
                            floatingHearts = floatingHearts.filterNot { old ->
                                newHearts.any { it.id == old.id }
                            }
                        }
                    }

                    // ★ 실제 API 호출
                    onToggleLike()
                },
                onShareClick = {
                    uiResetTick++
                    // TODO: 공유 기능
                },
                likeClickable = !likeInFlight  // ★ 비활성화 처리
            )


            Divider(
                color = Dark_Navy_01,
                thickness = 1.5.dp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✅ API로 받은 댓글 목록 표시
            if (commentsWithReplies.isEmpty()) {
                // 댓글이 없을 때
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "첫 댓글을 작성해보세요!",
                        fontSize = 14.sp,
                        color = Gray_01
                    )
                }
            } else {
                // ✅ 실제 댓글 표시
                commentsWithReplies.forEachIndexed { index, (comment, replies) ->
                    key(comment.id) {
                        CommentItem(
                            comment = comment.copy(
                                createdAt = formatTimeAgo(comment.createdAt)  // ✅ 변환
                            ),
                            resetSignal = uiResetTick,
                            onReplyAdded = { replyContent ->
                                // TODO: 대댓글 등록 API 호출
                                // 대댓글 API 구현 후 여기서 호출
                            },
                            onCommentDeleted = {
                                // ✅ 댓글 삭제 API 호출
                                onDeleteComment(comment.id)
                            },
                            onCommentUpdated = { updatedContent ->
                                // ✅ 댓글 수정 API 호출
                                onUpdateComment(comment.id, updatedContent)
                            },
                            onCommentLikeToggle = {
                                // ✅ 댓글 좋아요 API 호출
                                onToggleCommentLike(comment.id)
                            },
                            onInlineFocusChange = { focused -> inlineInputFocused = focused }
                        )

                        // 대댓글
                        replies.forEachIndexed { replyIndex, reply ->
                            key(reply.id) {
                                CommentItem(
                                    comment = reply,
                                    isReply = true,
                                    resetSignal = uiResetTick,
                                    onReplyAdded = {},
                                    onCommentDeleted = {
                                        // ✅ 대댓글 삭제 API 호출
                                        onDeleteComment(reply.id)
                                    },
                                    onCommentLikeToggle = {
                                        // ✅ 대댓글 좋아요 API 호출
                                        onToggleCommentLike(reply.id)
                                    },
                                    onInlineFocusChange = { focused ->
                                        inlineInputFocused = focused
                                    }
                                )
                            }
                        }
                    }

                    Divider(
                        color = LLightGray,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // ⬇️⬇️⬇️ 스크롤 ‘끝’에 위치한 앵커 (여기에 requester 연결)
            Spacer(
                modifier = Modifier
                    .height(1.dp)
                    .bringIntoViewRequester(bottomBringRequester)
            )
        }
        // ===== 스크롤 가능한 콘텐츠 영역 끝 =====

        // ===== 댓글 입력 영역 =====
        AnimatedVisibility(visible = !inlineInputFocused) {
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
                        // 기존 Row 안의 좋아요 버튼 자리에 교체
                        Box( // ← 앵커 컨테이너 (clip 없음!)
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(end = 0.dp) // 필요시 조정
                        ) {
                            // 하트 레이어 (버튼의 아래중앙을 기준점으로)
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .zIndex(1f)
                            ) {
                                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                                    floatingHearts.forEach { heart ->
                                        FloatingHeartAnimation(heart = heart)
                                    }
                                }
                            }

                            // 실제 동그란 좋아요 버튼 (clip은 여기에만!)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = if (isPostLiked) Yellow_02 else Main_Navy,
                                        shape = CircleShape
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (likeInFlight) return@clickable

                                        uiResetTick++
                                        if (isPostLiked) {
                                            isPostLiked = false
                                            postLikeCount = (postLikeCount - 1).coerceAtLeast(0)
                                        } else {
                                            isPostLiked = true
                                            postLikeCount += 1

                                            val newHearts = List(Random.nextInt(8, 13)) {
                                                FloatingHeart(
                                                    id = heartIdCounter++,
                                                    offsetX = Random.nextFloat() * 80f - 40f,
                                                    duration = Random.nextInt(800, 1200)
                                                )
                                            }
                                            floatingHearts = floatingHearts + newHearts

                                            coroutineScope.launch {
                                                delay(1200)
                                                floatingHearts = floatingHearts.filterNot { old ->
                                                    newHearts.any { it.id == old.id }
                                                }
                                            }
                                        }

                                        onToggleLike()
                                    },

                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = "좋아요",
                                    tint = White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // 커스텀 TextField with 전송 버튼
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
                                .background(color = White, shape = RoundedCornerShape(20.dp))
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onFocusChanged { fs ->
                                                isCommentTfFocused = fs.isFocused
                                            },
                                        textStyle = LocalTextStyle.current.copy(
                                            fontSize = 16.sp,
                                            color = Black
                                        )
                                    )
                                }

                                // TextField 안의 전송 버튼
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (commentText.isNotBlank() && !sendInFlight) {
                                                uiResetTick++                 // 입력창 리셋 신호 유지 (필요 시)
                                                val textToSend = commentText  // 전송 전에 값 캡처
                                                commentText = ""              // UX상 입력창 비우기

                                                onSendComment(textToSend)     // ✅ VM에 등록 요청

                                                // UX: 스크롤 아래로
                                                coroutineScope.launch {
                                                    delay(100)
                                                    scrollState.animateScrollTo(scrollState.maxValue)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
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
                    }
                }

                // 떠오르는 하트들 (Surface 밖에 배치)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(end = 16.dp, bottom = 12.dp)
                        .size(40.dp)
                ) {
                    floatingHearts.forEach { heart ->
                        FloatingHeartAnimation(heart = heart)
                    }
                }
            }
        }
        // ===== 댓글 입력 영역 끝 =====
    }
}

@Composable
fun FloatingHeartAnimation(heart: FloatingHeart) {
    val infiniteTransition = rememberInfiniteTransition(label = "heart_${heart.id}")

    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(heart.duration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offsetY_${heart.id}"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(heart.duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha_${heart.id}"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(heart.duration / 2, easing = FastOutSlowInEasing),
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
            .graphicsLayer(alpha = alpha, scaleX = scale, scaleY = scale)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorHeader(
    author: Author,
    timestamp: String,
    isMine: Boolean,
    onNavigateToIdeaEdit: () -> Unit,
    onDeleteIdea: () -> Unit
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

        if (isMine) {
            ExposedDropdownMenuBox(
                expanded = expandedMenu,
                onExpandedChange = { expandedMenu = it }
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LLightGray,
                    modifier = Modifier
                        .size(28.dp)
                        .menuAnchor()
                ) {
                    IconButton(
                        onClick = { expandedMenu = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "더보기",
                            tint = Main_Navy
                        )
                    }
                }

                ExposedDropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false },
                    modifier = Modifier.width(60.dp),
                    containerColor = Color.Transparent,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = White,
                        border = BorderStroke(0.5.dp, Dark_Navy_01)
                    ) {
                        Column {
                            PressableMenuItem(
                                text = "수정",
                                topRounded = true,
                                bottomRounded = false
                            ) {
                                expandedMenu = false
                                onNavigateToIdeaEdit()
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)

                            PressableMenuItem(
                                text = "삭제",
                                topRounded = false,
                                bottomRounded = true
                            ) {
                                expandedMenu = false
                                // TODO: 삭제 API 호출
                                onDeleteIdea()
                            }
                        }
                    }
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
    onShareClick: () -> Unit,
    likeClickable: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .width(60.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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

        val likeInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = likeInteraction,
                    indication = null,
                    enabled = likeClickable,
                    onClick = onLikeClick
                ),
            contentAlignment = Alignment.Center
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

        val shareInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = shareInteraction,
                    indication = null,
                    onClick = onShareClick
                ),
            contentAlignment = Alignment.Center
        ) {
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
    onCommentDeleted: () -> Unit = {},
    onCommentUpdated: (String) -> Unit = {},  // ✅ 추가: 댓글 수정 콜백
    onCommentLikeToggle: () -> Unit = {},  // ✅ 추가: 댓글 좋아요 콜백
    onInlineFocusChange: (Boolean) -> Unit = {},
    resetSignal: Int = 0
) {
    // ✅ 삭제된 댓글이면 즉시 특수 UI 표시하고 종료
    if (comment.isDeleted) {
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

            Text(
                text = "삭제된 댓글입니다",
                color = Gray_01,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = if (isReply) 0.dp else 0.dp)
            )
        }
        return  // ✅ 여기서 함수 종료
    }

    var expandedMenu by remember { mutableStateOf(false) }

    var isEditing by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(comment.content) }
    var displayContent by remember { mutableStateOf(comment.content) }

    var isReplying by remember { mutableStateOf(false) }
    var replyContent by remember { mutableStateOf("") }



    // ★ resetSignal이 바뀔 때 열려있던 인라인 상태 모두 닫기
    LaunchedEffect(resetSignal) {
        if (isEditing || isReplying) {
            isEditing = false
            isReplying = false
            onInlineFocusChange(false)
            // 필요 시 입력값도 초기화:
            // editedContent = displayContent
            // replyContent = ""
        }
        expandedMenu = false
    }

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

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // ✅ 좋아요 표시 (클릭 불가, 표시만)
                        if (comment.likeCount > 0 || comment.isLiked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }


                        // ✅ 삭제된 댓글이 아닐 때만 더보기 메뉴 표시
                        if (!comment.isDeleted) {
                            ExposedDropdownMenuBox(
                                expanded = expandedMenu,
                                onExpandedChange = { expandedMenu = it }
                            ) {
                            // 앵커
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LLightGray,
                                modifier = Modifier
                                    .size(28.dp)
                                    .menuAnchor()
                            ) {
                                IconButton(
                                    onClick = { expandedMenu = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "더보기",
                                        tint = Main_Navy
                                    )
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = expandedMenu,
                                onDismissRequest = { expandedMenu = false },
                                containerColor = Color.Transparent,
                                shadowElevation = 0.dp,
                                tonalElevation = 0.dp,
                                modifier = Modifier.width(100.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = White,
                                    border = BorderStroke(0.5.dp, Dark_Navy_01)
                                ) {
                                    Column {
                                        // 대댓글이 가능한 "원댓글"일 때만 노출
                                        if (!isReply) {
                                            PressableMenuItem(
                                                "대댓글",
                                                topRounded = true,
                                                bottomRounded = false
                                            ) {
                                                expandedMenu = false
                                                // ★ 기존 열림들 닫고 이 아이템만 열기
                                                onInlineFocusChange(false)
                                                isEditing = false
                                                isReplying = false
                                                replyContent = ""
                                                isReplying = true
                                            }
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = Dark_Navy_01
                                            )
                                        }

                                        // 좋아요 / 취소 (점 3개 메뉴 내부)
                                        PressableMenuItem(
                                            text = if (comment.isLiked) "좋아요 취소" else "좋아요",
                                            topRounded = isReply,
                                            bottomRounded = !comment.isMine
                                        ) {
                                            expandedMenu = false
                                            // ✅ 여기서만 API 트리거
                                            onCommentLikeToggle()
                                        }


                                        // ✅ 본인 댓글일 때만 수정/삭제 표시
                                        if (comment.isMine) {
                                            HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)

                                            // 수정
                                            PressableMenuItem(
                                                "수정",
                                                topRounded = false,
                                                bottomRounded = false
                                            ) {
                                                expandedMenu = false
                                                // ★ 다른 인라인 상태 닫고 수정만 연다
                                                onInlineFocusChange(true)
                                                isReplying = false
                                                isEditing = true
                                                editedContent = displayContent
                                            }

                                            HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)

                                            // 삭제 (마지막)
                                            PressableMenuItem(
                                                "삭제",
                                                topRounded = false,
                                                bottomRounded = true
                                            ) {
                                                expandedMenu = false
                                                onCommentDeleted()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }  // ✅ if (!comment.isDeleted) 닫는 중괄호
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(color = White, shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Main_Navy, RoundedCornerShape(8.dp))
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { fs -> onInlineFocusChange(fs.isFocused) },
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Black
                                )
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
                                        if (editedContent.isNotBlank()) {
                                            // ★ 저장 시 다른 인라인 상태도 닫히도록
                                            onInlineFocusChange(false)
                                            displayContent = editedContent
                                            isEditing = false
                                            // ✅ API 호출
                                            onCommentUpdated(editedContent)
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
                                        onInlineFocusChange(false)
                                        isEditing = false
                                        editedContent = displayContent
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    val fontScale = LocalDensity.current.fontScale
                    val stackTime = fontScale >= 1.3f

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

        if (isReplying && !isReply) {
            val fontScale = LocalDensity.current.fontScale
            val stackActions = fontScale >= 1.3f

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_reply),
                    contentDescription = "대댓글",
                    modifier = Modifier.size(24.dp),
                    tint = Dark_Navy_01
                )

                Spacer(modifier = Modifier.width(8.dp))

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
                            painter = painterResource(R.drawable.ic_profile_2),
                            contentDescription = "프로필",
                            modifier = Modifier.size(36.dp),
                            tint = Color.Unspecified
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (!stackActions) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(White, RoundedCornerShape(8.dp))
                                .border(1.dp, Main_Navy, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            if (replyContent.isEmpty()) {
                                Text(
                                    "대댓글을 입력하세요",
                                    color = Gray_01,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            BasicTextField(
                                value = replyContent,
                                onValueChange = { replyContent = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { fs -> onInlineFocusChange(fs.isFocused) },
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Black
                                )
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
                                            onInlineFocusChange(false) // ★ 포커스/인라인 닫기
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
                                        onInlineFocusChange(false)
                                        isReplying = false
                                        replyContent = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(White, RoundedCornerShape(8.dp))
                                .border(1.dp, Main_Navy, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            if (replyContent.isEmpty()) {
                                Text(
                                    "대댓글을 입력하세요",
                                    color = Gray_01,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            BasicTextField(
                                value = replyContent,
                                onValueChange = { replyContent = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Black
                                )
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
            }
        }
    }
}

@Composable
private fun PressableMenuItem(
    text: String,
    topRounded: Boolean,
    bottomRounded: Boolean,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val shape = RoundedCornerShape(
        topStart = if (topRounded) 9.dp else 0.dp,
        topEnd = if (topRounded) 9.dp else 0.dp,
        bottomStart = if (bottomRounded) 9.dp else 0.dp,
        bottomEnd = if (bottomRounded) 9.dp else 0.dp
    )

    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (pressed) Main_Navy else Color.White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                        }
                        onClick()
                    }
                )
            }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (pressed) Color.White else Dark_Navy_01,
            style = LocalTextStyle.current.copy(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 13.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}
