package com.crayon.wisl.ui.screens

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.input.ImeAction
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation.Companion.keyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.R
import com.crayon.wisl.data.response.ChatMessageContent
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.ChatRoomUiState
import com.crayon.wisl.viewmodel.ChatRoomViewModel
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val DUMMY_MODE = true

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatRoomScreen(
    roomId: Int,
    viewModel: ChatRoomViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 키보드 상태 감지 (필요 시 레이아웃 대응)
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // 더미 메시지 상태
    var dummyMessages by remember {
        mutableStateOf(
            listOf(
                ChatMessageContent(
                    id = "1",
                    roomId = roomId,
                    senderId = 999,
                    senderName = "동그니 아빠",
                    message = "안녕하세요 저는 동그니 아빠입니다.",
                    timestamp = "2025-10-26T13:16:00Z",
                    read = true
                ),
                ChatMessageContent(
                    id = "2",
                    roomId = roomId,
                    senderId = 1,
                    senderName = "나",
                    message = "부은 손이예요. 제가 동그니 아빠인데..",
                    timestamp = "2025-10-26T13:19:00Z",
                    read = true
                )
            )
        )
    }

    // 초기 메시지 로드
    LaunchedEffect(roomId) {
        viewModel.loadMessages(roomId)
        if (!DUMMY_MODE) {
            viewModel.loadMessages(roomId)
        }
    }

    // 무한 스크롤 감지
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                if (!DUMMY_MODE) {
                    val currentState = uiState
                    if (currentState is ChatRoomUiState.Success) {
                        val totalItems = currentState.messages.size
                        if (lastVisibleIndex != null &&
                            lastVisibleIndex >= totalItems - 5 &&
                            currentState.hasNext &&
                            !isLoadingMore
                        ) {
                            viewModel.loadMoreMessages()
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
    ) {
        // 메시지 리스트
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (DUMMY_MODE) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    reverseLayout = true
                ) {
                    items(dummyMessages.reversed()) { message ->
                        ChatMessageItem(
                            message = message,
                            isMine = message.senderId == 1
                        )
                    }
                }
            } else {
                when (val state = uiState) {
                    is ChatRoomUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is ChatRoomUiState.Success -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            reverseLayout = true
                        ) {
                            if (state.hasNext && isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            items(state.messages.reversed()) { message ->
                                ChatMessageItem(
                                    message = message,
                                    isMine = /* TODO: 서버 senderId 비교로 교체 */ false
                                )
                            }
                        }
                    }

                    is ChatRoomUiState.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.message,
                                color = Color.Gray
                            )
                            Button(onClick = { viewModel.refresh() }) {
                                Text("다시 시도")
                            }
                        }
                    }
                }
            }
        }

        // ⬇️ 입력창 — 사진 UI 매칭
        ChatInputBar(
            value = inputText,
            onValueChange = { inputText = it },
            onSend = {
                if (inputText.isBlank()) return@ChatInputBar

                if (DUMMY_MODE) {
                    val newMessage = ChatMessageContent(
                        id = System.currentTimeMillis().toString(),
                        roomId = roomId,
                        senderId = 1,
                        senderName = "나",
                        message = inputText,
                        timestamp = ZonedDateTime.now().toString(),
                        read = true
                    )
                    dummyMessages = dummyMessages + newMessage
                } else {
                    val newMessage = ChatMessageContent(
                        id = System.currentTimeMillis().toString(),
                        roomId = roomId,
                        senderId = 0,
                        senderName = "나",
                        message = inputText,
                        timestamp = ZonedDateTime.now().toString(),
                        read = true
                    )
                    viewModel.addMessage(newMessage)
                }

                inputText = ""
                // 최신 메시지로 스크롤
                coroutineScope.launch {
                    listState.animateScrollToItem(0)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatMessageItem(
    message: ChatMessageContent,
    isMine: Boolean
) {
    val timeText = formatMessageTimes(message.timestamp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        if (!isMine) {
            // 프로필
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = message.senderName.take(1),
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            if (!isMine) {
                Text(
                    text = message.senderName,
                    fontSize = 12.sp,
                    color = Color(0xFF616161),
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp),
                    fontWeight = FontWeight.Medium
                )
            }

            // 말풍선 ↔ 시간 한 줄 정렬 (아랫선 맞춤)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
            ) {
                if (isMine) {
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = Color(0xFF9E9E9E),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(
                        topStart = if (isMine) 12.dp else 2.dp,   // 상대 메시지: 왼쪽 위만 뾰족
                        topEnd = if (isMine) 2.dp else 12.dp,     // 내 메시지: 오른쪽 위만 뾰족
                        bottomStart = 12.dp,
                        bottomEnd = 12.dp
                    ),
                    color = White,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = Main_Navy,
                            shape = RoundedCornerShape(
                                topStart = if (isMine) 12.dp else 2.dp,
                                topEnd = if (isMine) 2.dp else 12.dp,
                                bottomStart = 12.dp,
                                bottomEnd = 12.dp
                            )
                        )
                ) {
                    Text(
                        text = message.message,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        fontSize = 14.sp,
                        color = Black,
                        lineHeight = 20.sp
                    )
                }

                if (!isMine) {
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = Gray_01,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(24.dp), clip = false)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    Color(0x14000000), // 아주 연한 외곽선
                    RoundedCornerShape(24.dp)
                )
                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 텍스트 입력
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .heightIn(min = 24.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Black,
                    fontSize = 16.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(Black),
                maxLines = 4,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { onSend() }
                ),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            text = "메시지를 입력해주세요.",
                            color = Gray_01,
                            fontSize = 16.sp
                        )
                    }
                    inner()
                }
            )


            IconButton(
                onClick = { onSend() },
                modifier = Modifier.size(36.dp) // 아이콘 크기만 지정
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "전송",
                    tint = Main_Navy, // 아이콘 색상만 네이비
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatMessageTimes(isoDate: String): String {
    return try {
        val zonedDateTime = ZonedDateTime.parse(isoDate)
        zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        "00:00"
    }
}

@Composable
fun ContractCompleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(1.dp, Main_Navy)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 제목 + 본문
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "주의사항",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Main_Navy
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "계약 완료 시 해당 기획안은 “매칭 완료” 상태로 변경되며, 취소 불가능합니다.",
                        fontSize = 14.sp,
                        color = Gray_01,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Divider(color = Main_Navy, thickness = 1.dp)

                // 버튼 영역 (돌아가기 | 확인)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    val cancelSrc = remember { MutableInteractionSource() }
                    val cancelPressed by cancelSrc.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (cancelPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = cancelSrc,
                                indication = null
                            ) { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "돌아가기",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cancelPressed) White else Main_Navy
                        )
                    }

                    Divider(
                        color = Main_Navy,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                    )

                    val okSrc = remember { MutableInteractionSource() }
                    val okPressed by okSrc.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (okPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = okSrc,
                                indication = null
                            ) { onConfirm() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "확인",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (okPressed) White else Main_Navy
                        )
                    }
                }
            }
        }
    }
}

