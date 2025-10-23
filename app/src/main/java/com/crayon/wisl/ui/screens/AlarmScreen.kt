package com.crayon.wisl.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.R
import com.crayon.wisl.data.response.AlarmIconType
import com.crayon.wisl.data.response.AlarmItem
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Sky_01
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.AlarmViewModel
import com.crayon.wisl.viewmodel.DeleteAlarmState
import com.crayon.wisl.viewmodel.DeleteAllAlarmsState
import com.crayon.wisl.viewmodel.GetAlarmsState
import com.crayon.wisl.viewmodel.MarkAsReadState

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AlarmScreen(
    viewModel: AlarmViewModel = hiltViewModel()
) {
    val getAlarmsState by viewModel.getAlarmsState.collectAsState()
    val markAsReadState by viewModel.markAsReadState.collectAsState()
    val deleteAlarmState by viewModel.deleteAlarmState.collectAsState()
    val deleteAllAlarmsState by viewModel.deleteAllAlarmsState.collectAsState()

    var alarmItems by remember { mutableStateOf<List<AlarmItem>>(emptyList()) }
    val snackbarHostState = remember { SnackbarHostState() }

    // 더미 데이터
    val dummyAlarms = remember {
        listOf(
            AlarmItem(
                id = 1,
                userId = 1,
                type = "CHAT_NEW_MESSAGE",
                referenceId = 1,
                title = "최운수",
                message = "계약서 확인 좀 해주세요.",
                icon = "chat",
                isRead = false,
                createdAt = "2025-10-22T15:12:48.870Z"
            ),
            AlarmItem(
                id = 2,
                userId = 1,
                type = "COMMENT",
                referenceId = 2,
                title = "배달 어플을 새롭게 만들고 싶다.",
                message = "이게 실제로 가능한 건가요?",
                icon = "comment",
                isRead = false,
                createdAt = "2025-10-22T13:12:48.870Z"
            ),
            AlarmItem(
                id = 3,
                userId = 1,
                type = "COMMENT",
                referenceId = 3,
                title = "아이디어 댓글 알림",
                message = "댓글 내용",
                icon = "comment",
                isRead = false,
                createdAt = "2025-10-21T15:12:48.870Z"
            ),
            AlarmItem(
                id = 4,
                userId = 1,
                type = "PROPOSAL_ACCEPTED",
                referenceId = 4,
                title = "배달 어플 개발하실 분 - 제안서",
                message = "제안이 수락되었습니다.",
                icon = "accepted",
                isRead = false,
                createdAt = "2025-10-20T15:12:48.870Z"
            ),
            AlarmItem(
                id = 5,
                userId = 1,
                type = "PROPOSAL_REJECTED",
                referenceId = 5,
                title = "배달 어플 개발하실 분 - 제안서",
                message = "제안이 거절되었습니다.",
                icon = "rejected",
                isRead = false,
                createdAt = "2025-10-19T15:12:48.870Z"
            ),
            AlarmItem(
                id = 6,
                userId = 1,
                type = "FUNDING_PAYMENT_SUCCESS",
                referenceId = 6,
                title = "둥근 둥근 티셔츠 프로젝트",
                message = "펀딩 결제가 완료되었습니다.",
                icon = "success",
                isRead = true,
                createdAt = "2025-10-19T15:12:48.870Z"
            ),
            AlarmItem(
                id = 7,
                userId = 1,
                type = "FUNDING_FAILED",
                referenceId = 7,
                title = "둥근 둥근 티셔츠 프로젝트",
                message = "펀딩이 실패되었습니다.",
                icon = "failed",
                isRead = true,
                createdAt = "2025-10-19T15:12:48.870Z"
            )
        )
    }

    // 화면 진입 시 알림 조회
    LaunchedEffect(Unit) {
        viewModel.getAlarms()
    }

    // 알림 조회 상태 처리
    LaunchedEffect(getAlarmsState) {
        when (getAlarmsState) {
            is GetAlarmsState.Success -> {
                alarmItems = (getAlarmsState as GetAlarmsState.Success).alarms
            }
            is GetAlarmsState.Error -> {
                // API 실패 시 더미 데이터 사용
                alarmItems = dummyAlarms
                snackbarHostState.showSnackbar(
                    "알림을 불러오지 못했습니다. 임시 데이터를 표시합니다."
                )
            }
            else -> {}
        }
    }

    // 읽음 처리 상태 처리
    LaunchedEffect(markAsReadState) {
        when (markAsReadState) {
            is MarkAsReadState.Success -> {
                val readId = (markAsReadState as MarkAsReadState.Success).notificationId
                // 로컬 상태 업데이트 - 읽음으로 변경
                alarmItems = alarmItems.map { item ->
                    if (item.id == readId) {
                        item.copy(isRead = true)
                    } else {
                        item
                    }
                }
                viewModel.resetMarkAsReadState()
            }
            is MarkAsReadState.Error -> {
                snackbarHostState.showSnackbar(
                    (markAsReadState as MarkAsReadState.Error).message
                )
                viewModel.resetMarkAsReadState()
            }
            else -> {}
        }
    }

    // 개별 삭제 상태 처리
    LaunchedEffect(deleteAlarmState) {
        when (deleteAlarmState) {
            is DeleteAlarmState.Success -> {
                snackbarHostState.showSnackbar("알림이 삭제되었습니다.")
                viewModel.resetDeleteState()
            }
            is DeleteAlarmState.Error -> {
                snackbarHostState.showSnackbar(
                    (deleteAlarmState as DeleteAlarmState.Error).message
                )
                viewModel.resetDeleteState()
            }
            else -> {}
        }
    }

    // 전체 삭제 상태 처리
    LaunchedEffect(deleteAllAlarmsState) {
        when (deleteAllAlarmsState) {
            is DeleteAllAlarmsState.Success -> {
                snackbarHostState.showSnackbar("모든 알림이 삭제되었습니다.")
                viewModel.resetDeleteAllState()
            }
            is DeleteAllAlarmsState.Error -> {
                snackbarHostState.showSnackbar(
                    (deleteAllAlarmsState as DeleteAllAlarmsState.Error).message
                )
                viewModel.resetDeleteAllState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        if (alarmItems.isNotEmpty()) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.End)
                    .clickable {
                        viewModel.deleteAllAlarms()
                        // 로컬에서도 즉시 삭제 (UI 반응성 향상)
                        alarmItems = emptyList()
                    },
                text = "전체삭제",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray_01
            )
        }

        when (getAlarmsState) {
            is GetAlarmsState.Loading -> {
                // 로딩 중
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Main_Navy)
                }
            }
            else -> {
                if (alarmItems.isEmpty()) {
                    // 알림이 없을 때 중앙에 메시지 표시
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "알림 내역이 없습니다",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Gray_01
                        )
                    }
                } else {
                    // 알림이 있을 때 리스트 표시
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(White),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(alarmItems, key = { it.id }) { item ->
                            AlarmCard(
                                item = item,
                                onClick = {
                                    if (!item.isRead) {
                                        viewModel.markAlarmAsRead(item.id)
                                    }
                                },
                                onDelete = {
                                    viewModel.deleteAlarm(item.id)
                                    // 로컬에서도 즉시 삭제 (UI 반응성 향상)
                                    alarmItems = alarmItems.filter { it.id != item.id }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AlarmCard(
    item: AlarmItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 아이콘
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (item.isRead) Sky_01 else Main_Navy,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val iconType = item.getIconType()
                when (iconType) {
                    AlarmIconType.CHAT -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_chat_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.COMMENT -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_comment_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.PROPOSAL_ACCEPTED -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_proposal_accepted_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.PROPOSAL_REJECTED -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_proposal_rejected_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_PAYMENT_SUCCESS -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_filter),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_PAYMENT_FAILED -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_failed_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_FAILED -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_proposal_rejected_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 텍스트 영역
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isRead) Light_Gray else Dark_Navy_01,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.message,
                    fontSize = 14.sp,
                    color = if (item.isRead) Light_Gray else Gray_01,
                    maxLines = 2
                )
            }

            Column {
                val noRipple = remember { MutableInteractionSource() }
                // X 버튼
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.End)
                        .clickable(
                            interactionSource = noRipple,
                            indication = null
                        ) { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "삭제",
                        tint = Gray_01,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.getTimeAgo(),
                    fontSize = 12.sp,
                    color = if (item.isRead) Light_Gray else Gray_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}