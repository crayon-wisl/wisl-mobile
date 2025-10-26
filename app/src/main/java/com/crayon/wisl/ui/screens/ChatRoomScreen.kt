package com.crayon.wisl.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.data.response.ChatMessageContent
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

    // 더미 메시지 상태 (DUMMY_MODE일 때만 사용)
    var dummyMessages by remember {
        mutableStateOf(
            listOf(
                ChatMessageContent(
                    id = "1",
                    roomId = roomId,
                    senderId = 999,
                    senderName = "동그니 아빠",
                    message = "안녕하세요! 저는 동그니 아빠입니다.",
                    timestamp = "2025-10-26T13:16:00Z",
                    read = true
                ),
                ChatMessageContent(
                    id = "2",
                    roomId = roomId,
                    senderId = 1,
                    senderName = "나",
                    message = "네 안녕하세요!",
                    timestamp = "2025-10-26T13:17:00Z",
                    read = true
                ),
                ChatMessageContent(
                    id = "3",
                    roomId = roomId,
                    senderId = 999,
                    senderName = "동그니 아빠",
                    message = "제 아이디어에 관심 가져주셔서 감사합니다.",
                    timestamp = "2025-10-26T13:18:00Z",
                    read = true
                ),
                ChatMessageContent(
                    id = "4",
                    roomId = roomId,
                    senderId = 1,
                    senderName = "나",
                    message = "무슨 수요예요. 제가 동그니 아빠인데..",
                    timestamp = "2025-10-26T13:19:00Z",
                    read = true
                )
            )
        )
    }

    // 초기 메시지 로드
    LaunchedEffect(roomId) {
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
                            !isLoadingMore) {
                            viewModel.loadMoreMessages()
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
    ) {
        // 메시지 리스트
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (DUMMY_MODE) {
                // 🔥 더미 모드: 더미 데이터 표시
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
                            isMine = message.senderId == 1 // senderId가 1이면 내 메시지
                        )
                    }
                }
            } else {
                // 실제 API 모드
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
                                    isMine = false // TODO: 실제 사용자 ID와 비교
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

        // 입력창
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    placeholder = {
                        Text(
                            text = "메시지를 입력하세요",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        disabledContainerColor = Color(0xFFF5F5F5),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3
                )

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            if (DUMMY_MODE) {
                                // 🔥 더미 모드: 로컬 리스트에 추가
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
                                // 실제 API 호출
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
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (inputText.isNotBlank()) Color(0xFF4A90E2) else Color.LightGray,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "전송",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatMessageItem(
    message: ChatMessageContent,
    isMine: Boolean
) {
    val timeText = formatMessageTime(message.timestamp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        if (!isMine) {
            // 상대방 프로필 이미지
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = message.senderName.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            if (!isMine) {
                Text(
                    text = message.senderName,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
            ) {
                if (isMine) {
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp
                    ),
                    color = if (isMine) Color(0xFFE3F2FD) else Color.White,
                    shadowElevation = 1.dp
                ) {
                    Text(
                        text = message.message,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }

                if (!isMine) {
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                }
            }
        }

        if (isMine) {
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatMessageTime(isoDate: String): String {
    return try {
        val zonedDateTime = ZonedDateTime.parse(isoDate)
        zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        "00:00"
    }
}