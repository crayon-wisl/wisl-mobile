package com.crayon.wisl.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.R
import com.crayon.wisl.data.response.ChatRoom
import com.crayon.wisl.ui.theme.*
import com.crayon.wisl.viewmodel.ChatUiState
import com.crayon.wisl.viewmodel.ChatViewModel
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/* ----------------------- 화면 엔트리 (Access Token 자동 추가) ----------------------- */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel(),
    onOpenChat: (ChatRoom) -> Unit = {},
    onEmptyCtaClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    // 화면 진입 시 채팅방 목록 로드 (Access Token이 자동으로 추가됨)
    LaunchedEffect(Unit) {
        viewModel.loadChatRooms()
    }

    when (val state = uiState) {
        is ChatUiState.Loading -> {
            ChatLoading()
        }
        is ChatUiState.Success -> {
            ChatList(
                chatRooms = state.chatRooms,
                onOpenChat = onOpenChat,
                onExitChat = { chatRoom ->
                    viewModel.exitChatRoom(chatRoom.roomId)
                }
            )
        }
        is ChatUiState.Error -> {
            ChatError(
                message = state.message,
                onRetry = { viewModel.loadChatRooms() }
            )
        }
        is ChatUiState.Empty -> {
            ChatEmpty(onEmptyCtaClick)
        }
    }
}

/* ----------------------- Loading 상태 ----------------------- */

@Composable
private fun ChatLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Main_Navy)
    }
}

/* ----------------------- Error 상태 ----------------------- */

@Composable
private fun ChatError(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = message,
                color = Main_Navy,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
            ) {
                Text("다시 시도")
            }
        }
    }
}

/* ----------------------- Empty 상태 ----------------------- */

@Composable
private fun ChatEmpty(onEmptyCtaClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(R.drawable.ic_chat),
                contentDescription = null,
                tint = Main_Navy,
                modifier = Modifier.padding(20.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "채팅을 시작하려면, 기획자에게\n제안서를 제출해보세요!",
                color = Main_Navy,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 25.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

/* ----------------------- 목록 상태 ----------------------- */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ChatList(
    chatRooms: List<ChatRoom>,
    onOpenChat: (ChatRoom) -> Unit,
    onExitChat: (ChatRoom) -> Unit = {}
) {
    val revealedId = remember { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(White),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(chatRooms, key = { it.roomId }) { chatRoom ->
                SwipeRevealChatItem(
                    chatRoom = chatRoom,
                    revealed = revealedId.value == chatRoom.roomId,
                    onRevealChange = { open ->
                        revealedId.value = if (open) chatRoom.roomId else null
                    },
                    onExit = { onExitChat(chatRoom) },
                    onClick = {
                        if (revealedId.value == chatRoom.roomId) {
                            revealedId.value = null
                        } else {
                            onOpenChat(chatRoom)
                        }
                    }
                )
            }
            item { Spacer(Modifier.height(18.dp)) }
        }

        if (revealedId.value != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { revealedId.value = null }
            )
        }
    }
}

/* ----------------------- 스와이프 감싼 아이템 ----------------------- */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun SwipeRevealChatItem(
    chatRoom: ChatRoom,
    revealed: Boolean,
    onRevealChange: (Boolean) -> Unit,
    onExit: () -> Unit,
    onClick: () -> Unit
) {
    val actionWidth = 52.dp
    val extraForDismiss = 24.dp
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
    ) {
        val itemWidthPx = with(density) { maxWidth.toPx() }
        val actionPx = with(density) { actionWidth.toPx() }
        val dismissPx = actionPx + with(density) { extraForDismiss.toPx() }

        val offsetX = remember { androidx.compose.animation.core.Animatable(0f) }
        val target = if (revealed) -actionPx else 0f

        LaunchedEffect(revealed, actionPx) {
            if (!offsetX.isRunning) offsetX.animateTo(target)
        }

        val backWidthDp = with(density) { (-offsetX.value).coerceIn(0f, itemWidthPx).toDp() }

        Row(
            modifier = Modifier.matchParentSize(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(backWidthDp)
                    .background(Red, RectangleShape)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onExit() },
                contentAlignment = Alignment.Center
            ) {
                if (backWidthDp >= actionWidth) {
                    Text("나가기", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Box(
            Modifier
                .matchParentSize()
                .offset { IntOffset(offsetX.value.toInt(), 0) }
                .background(Color.White)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, delta ->
                            change.consume()
                            val next = (offsetX.value + delta).coerceIn(-itemWidthPx, 0f)
                            scope.launch { offsetX.snapTo(next) }
                        },
                        onDragEnd = {
                            val cur = offsetX.value
                            when {
                                cur <= -dismissPx -> {
                                    scope.launch {
                                        offsetX.animateTo(-itemWidthPx)
                                        onExit()
                                        onRevealChange(false)
                                        offsetX.snapTo(0f)
                                    }
                                }
                                cur <= -actionPx -> {
                                    scope.launch {
                                        offsetX.animateTo(-actionPx)
                                        onRevealChange(true)
                                    }
                                }
                                else -> {
                                    scope.launch {
                                        offsetX.animateTo(0f)
                                        onRevealChange(false)
                                    }
                                }
                            }
                        }
                    )
                }
                .clickable(
                    enabled = offsetX.value == 0f,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onClick() }
        ) {
            Surface(color = Color.Transparent) {
                ChatListItem(chatRoom = chatRoom, onClick = onClick)
            }
        }
    }
}

/* ----------------------- 실제 리스트 셀 ----------------------- */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ChatListItem(
    chatRoom: ChatRoom,
    onClick: () -> Unit
) {
    val timeText = formatMessageTime(chatRoom.lastMessageDate)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 프로필 이미지 (실제로는 API에서 이미지 URL을 받아와야 함)
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "👤",
                fontSize = 24.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                "사용자 ${chatRoom.otherUserId}", // 실제로는 사용자 이름을 표시해야 함
                color = Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 15.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                chatRoom.lastMessage,
                color = Gray_01,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 15.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(
            modifier = Modifier.height(46.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (chatRoom.unreadMessagesCount > 0) {
                UnreadBadge(chatRoom.unreadMessagesCount)
            } else {
                Spacer(Modifier.height(4.dp))
            }
            Text(
                timeText,
                color = Light_Gray_03,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 9.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
        }
    }
}

/* ----------------------- 작은 컴포넌트 ----------------------- */

@Composable
private fun UnreadBadge(count: Int) {
    val displayText = if (count > 99) "99" else count.toString()
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Main_Navy),
        contentAlignment = Alignment.Center
    ) {
        Text(
            displayText,
            color = White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 8.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
        if (count > 99) {
            Text(
                "+",
                color = White,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 7.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 2.dp)
            )
        }
    }
}

/* ----------------------- 유틸리티 함수 ----------------------- */

/**
 * ISO 8601 날짜를 "HH:mm" 또는 "MM/dd" 형식으로 변환
 */
@RequiresApi(Build.VERSION_CODES.O)
private fun formatMessageTime(isoDate: String): String {
    return try {
        val zonedDateTime = ZonedDateTime.parse(isoDate)
        val now = ZonedDateTime.now()

        if (zonedDateTime.toLocalDate() == now.toLocalDate()) {
            // 오늘이면 시간만 표시
            zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
        } else {
            // 오늘이 아니면 날짜 표시
            zonedDateTime.format(DateTimeFormatter.ofPattern("MM/dd"))
        }
    } catch (e: Exception) {
        "00:00"
    }
}