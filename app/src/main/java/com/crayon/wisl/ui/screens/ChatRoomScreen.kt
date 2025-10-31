package com.crayon.wisl.ui.screens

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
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
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatRoomScreen(
    roomId: Int,
    viewModel: ChatRoomViewModel = hiltViewModel(),
    userId: Long? = null,          // ✅ 외부에서 주입 (Token/프로필), 없으면 0L
    userName: String? = null       // ✅ 외부에서 주입, 없으면 ""
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 키보드 인셋 적용만 사용
    val j = WindowInsets.ime.getBottom(LocalDensity.current)

    // 내 정보 안전 처리
    val meId = userId ?: 0L
    val meName = userName ?: ""
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // ✅ 여기부터 “딱 여기”에 넣어
    LaunchedEffect(roomId) {
        // REST 최초 로딩 먼저
        viewModel.loadMessages(roomId)
        // gRPC 연결 + Join (suspend connect 내부에서 헤더 붙음)
        viewModel.connectGrpc(roomId, userId, userName)
    }
    DisposableEffect(Unit) {
        // 화면을 완전히 떠날 때만 해제 (recomposition에 영향 안 받도록 Unit 사용)
        onDispose { viewModel.disconnectGrpc() }
    }

    // 무한 스크롤 감지
    LaunchedEffect(listState, uiState, isLoadingMore) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                val state = uiState
                if (state is ChatRoomUiState.Success) {
                    val total = state.messages.size
                    if (lastVisibleIndex != null &&
                        lastVisibleIndex >= total - 5 &&
                        state.hasNext &&
                        !isLoadingMore
                    ) {
                        viewModel.loadMoreMessages()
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
        // 리스트
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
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

                        items(state.messages.reversed(), key = { it.id }) { message ->
                            ChatMessageItem(
                                message = message,
                                isMine = message.senderId.toLong() == meId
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

        // 입력창
        ChatInputBar(
            value = inputText,
            onValueChange = { inputText = it },
            onSend = {
                val text = inputText.trim()
                if (text.isEmpty()) return@ChatInputBar

                viewModel.sendGrpcMessage(
                    roomId = roomId,
                    senderId = meId,
                    senderName = meName,
                    text = text,
                    echoLocally = true // 서버 에코가 다시 오면 중복 제거 정책에 맞춰 조절
                )

                inputText = ""
                coroutineScope.launch { listState.animateScrollToItem(0) }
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
                        topStart = if (isMine) 12.dp else 2.dp,
                        topEnd = if (isMine) 2.dp else 12.dp,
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
                    Color(0x14000000),
                    RoundedCornerShape(24.dp)
                )
                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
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
                onClick = onSend,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "전송",
                    tint = Main_Navy,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatMessageTimes(isoDate: String): String {
    // 서버 포맷 변동 대비: ZonedDateTime → 실패 시 OffsetDateTime
    return try {
        ZonedDateTime.parse(isoDate).format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (_: Exception) {
        try {
            OffsetDateTime.parse(isoDate).format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (_: Exception) {
            "00:00"
        }
    }
}

/* 선택: 계약 완료 다이얼로그는 그대로 사용 (하드코딩 없음) */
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
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("주의사항", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Main_Navy)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "계약 완료 시 해당 기획안은 “매칭 완료” 상태로 변경되며, 취소 불가능합니다.",
                        fontSize = 14.sp, color = Gray_01, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
                    )
                }
                Divider(color = Main_Navy, thickness = 1.dp)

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
                            .clickable(interactionSource = cancelSrc, indication = null) { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "돌아가기",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cancelPressed) White else Main_Navy
                        )
                    }

                    Divider(color = Main_Navy, modifier = Modifier.fillMaxHeight().width(1.dp))

                    val okSrc = remember { MutableInteractionSource() }
                    val okPressed by okSrc.collectIsPressedAsState()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (okPressed) Main_Navy else White)
                            .clickable(interactionSource = okSrc, indication = null) { onConfirm() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "확인",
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
