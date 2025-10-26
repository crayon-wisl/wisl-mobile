package com.crayon.wisl.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.*
import kotlinx.coroutines.launch


/* ----------------------- 데이터 모델 ----------------------- */

data class ChatSummary(
    val id: String,
    val title: String,
    val lastMessage: String,
    val unreadCount: Int,
    val timeText: String,
    val thumbnailRes: Int
)

/* ----------------------- 화면 엔트리 ----------------------- */

@Composable
fun ChatScreen(
    chats: List<ChatSummary> = sampleChats(),
    onOpenChat: (ChatSummary) -> Unit = {},
    onExitChat: (ChatSummary) -> Unit = {},
    onEmptyCtaClick: () -> Unit = {}
) {
    // 실제 앱에선 ViewModel의 State를 사용하세요.
    val items = remember { androidx.compose.runtime.mutableStateListOf<ChatSummary>().apply { addAll(chats) } }

    if (items.isEmpty()) {
        ChatEmpty(onEmptyCtaClick)
    } else {
        ChatList(
            chats = items,
            onOpenChat = onOpenChat,
            onExitChat = { chat ->
                // 1) 외부 콜백
                onExitChat(chat)
                // 2) 실제 리스트 제거
                items.removeAll { it.id == chat.id }
            }
        )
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

@Composable
private fun ChatList(
    chats: List<ChatSummary>,
    onOpenChat: (ChatSummary) -> Unit,
    onExitChat: (ChatSummary) -> Unit = {}
) {
    // 현재 열려있는(액션이 드러난) 셀의 id
    val revealedId = remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(White),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(chats, key = { it.id }) { item ->
                SwipeRevealChatItem(
                    chat = item,
                    revealed = revealedId.value == item.id,
                    onRevealChange = { open ->
                        revealedId.value = if (open) item.id else null
                    },
                    onExit = { onExitChat(item) },
                    onClick = {
                        // 열려있으면 닫고, 닫혀있으면 채팅 열기
                        if (revealedId.value == item.id) revealedId.value = null
                        else onOpenChat(item)
                    }
                )
            }
            item { Spacer(Modifier.height(18.dp)) }
        }

        // 리스트 아무데나 탭하면 열려있는 것 닫기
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

@Composable
private fun SwipeRevealChatItem(
    chat: ChatSummary,
    revealed: Boolean,
    onRevealChange: (Boolean) -> Unit,
    onExit: () -> Unit,
    onClick: () -> Unit
) {
    val actionWidth = 52.dp
    val extraForDismiss = 24.dp        // ← 52dp 보다 더 끌었을 때만 삭제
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
                                // 52dp + α 이상 → 삭제
                                cur <= -dismissPx -> {
                                    scope.launch {
                                        offsetX.animateTo(-itemWidthPx) // 화면 밖으로
                                        onExit()                        // 상위에서 실제로 리스트 제거
                                        onRevealChange(false)
                                        offsetX.snapTo(0f)              // 재사용 대비 초기화
                                    }
                                }
                                // 52dp 이상 → -52dp에 고정
                                cur <= -actionPx -> {
                                    scope.launch {
                                        offsetX.animateTo(-actionPx)
                                        onRevealChange(true)
                                    }
                                }
                                // 그 외 → 닫기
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
                ChatListItem(chat = chat, onClick = onClick)
            }
        }
    }
}







/* ----------------------- 실제 리스트 셀 ----------------------- */

@Composable
private fun ChatListItem(
    chat: ChatSummary,
    onClick: () -> Unit
) {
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
        Image(
            painter = painterResource(chat.thumbnailRes),
            contentDescription = null,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                chat.title,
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
                chat.lastMessage,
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

        // 오른쪽(뱃지 + 시간)
        Column(
            modifier = Modifier.height(46.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (chat.unreadCount > 0) {
                UnreadBadge(chat.unreadCount)
            } else {
                Spacer(Modifier.height(4.dp))
            }
            Text(
                chat.timeText,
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

/* ----------------------- 샘플 데이터 ----------------------- */

private fun sampleChats() = listOf(
    ChatSummary(
        id = "1",
        title = "둥그니 아내",
        lastMessage = "제 둥그니는 둥글고 큰 성장을 목표로 하고 있습니...........",
        unreadCount = 1,
        timeText = "13:16",
        thumbnailRes = R.drawable.ic_temp_image3
    ),
    ChatSummary(
        id = "2",
        title = "둥그니 아내",
        lastMessage = "어쩌구 저쩌구",
        unreadCount = 100,
        timeText = "10/05",
        thumbnailRes = R.drawable.ic_temp_image3
    ),
    ChatSummary(
        id = "3",
        title = "둥그니 아내",
        lastMessage = "메시지 미리보기는 한 줄로 잘립니다.",
        unreadCount = 0,
        timeText = "10/05",
        thumbnailRes = R.drawable.ic_temp_image3
    )
)
