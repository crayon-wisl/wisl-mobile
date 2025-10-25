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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
    onExitChat: (ChatSummary) -> Unit = {},          // ← 나가기 콜백 추가
    onEmptyCtaClick: () -> Unit = {}
) {
    if (chats.isEmpty()) {
        ChatEmpty(onEmptyCtaClick)
    } else {
        ChatList(chats, onOpenChat, onExitChat)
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
    val actionWidth = 96.dp
    val density = LocalDensity.current
    val actionPx = with(density) { actionWidth.toPx() }

    // 드래그 누적
    var dragX by remember { mutableStateOf(0f) }
    val targetOffset = if (revealed) -actionPx else 0f

    // 부드러운 오프셋 애니메이션
    val offsetX by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetOffset,
        label = "revealOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp) // 셀 높이 확보
    ) {
        // 뒤(우측): 액션 영역
        Row(
            modifier = Modifier
                .matchParentSize()                 // 부모(아이템) 높이/너비 전부
        ) {
            Spacer(Modifier.weight(1f))            // 왼쪽은 투명
            Box(
                modifier = Modifier
                    .fillMaxHeight()               // ← 위아래 꽉! // 원하는 가로 폭
                    .padding(horizontal = 9.dp)
                    .background(
                        color = Red,
                        shape = RectangleShape      // 둥글지 않게
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("나가기", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // 앞: 실제 셀 콘텐츠 (오프셋으로 좌우 이동)
        Box(
            Modifier
                .offset { IntOffset(offsetX.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragX = offsetX },
                        onDragEnd = {
                            // 릴리즈 시 임계치로 열림/닫힘 결정
                            val threshold = actionPx * 0.35f
                            val open = dragX <= -threshold
                            onRevealChange(open)
                        },
                        onHorizontalDrag = { change, delta ->
                            change.consume()
                            dragX = (dragX + delta).coerceIn(-actionPx, 0f)
                            // 드래그 중엔 즉시 따라오게 스냅
                            // (애니메이션 targetValue는 onDragEnd에서 갱신)
                            // 하지만 시각적 반응을 위해 임시로 오프셋을 직접 이동
                            // -> animateFloatAsState target은 revealed로 따라감
                        }
                    )
                }
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onClick() } // 셀 탭
        ) {
            // 당신이 이미 만든 아이템 UI 재사용
            Surface(
                color = Color.White
            ) {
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
