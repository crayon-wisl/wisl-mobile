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
import com.crayon.wisl.data.response.AlarmListResponse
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

    var alarmItems by remember { mutableStateOf<List<AlarmListResponse>>(emptyList()) }
    val snackbarHostState = remember { SnackbarHostState() }

    // 화면 진입 시 알림 조회
    LaunchedEffect(Unit) {
        viewModel.getAlarms()
    }

    // 알림 조회 상태 처리
    LaunchedEffect(getAlarmsState) {
        when (val state = getAlarmsState) {
            is GetAlarmsState.Success -> {
                alarmItems = state.alarms
            }
            is GetAlarmsState.Error -> {
                snackbarHostState.showSnackbar(state.message)
            }
            else -> {}
        }
    }

    // 읽음 처리 상태 처리
    LaunchedEffect(markAsReadState) {
        when (val state = markAsReadState) {
            is MarkAsReadState.Success -> {
                // 로컬 상태 업데이트 - 읽음으로 변경
                alarmItems = alarmItems.map { item ->
                    if (item.notificationId == state.notificationId) {
                        item.copy(isRead = true)
                    } else {
                        item
                    }
                }
                viewModel.resetMarkAsReadState()
            }
            is MarkAsReadState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetMarkAsReadState()
            }
            else -> {}
        }
    }

    // 개별 삭제 상태 처리
    LaunchedEffect(deleteAlarmState) {
        when (val state = deleteAlarmState) {
            is DeleteAlarmState.Success -> {
                snackbarHostState.showSnackbar("알림이 삭제되었습니다.")
                viewModel.resetDeleteState()
            }
            is DeleteAlarmState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetDeleteState()
            }
            else -> {}
        }
    }

    // 전체 삭제 상태 처리
    LaunchedEffect(deleteAllAlarmsState) {
        when (val state = deleteAllAlarmsState) {
            is DeleteAllAlarmsState.Success -> {
                alarmItems = emptyList()
                snackbarHostState.showSnackbar("모든 알림이 삭제되었습니다.")
                viewModel.resetDeleteAllState()
            }
            is DeleteAllAlarmsState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetDeleteAllState()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(paddingValues)
        ) {
            when (val state = getAlarmsState) {
                is GetAlarmsState.Loading -> {
                    // 로딩 중
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Main_Navy)
                    }
                }
                is GetAlarmsState.Success, is GetAlarmsState.Error -> {
                    if (alarmItems.isEmpty()) {
                        // 알림이 없을 때 중앙에 메시지 표시
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_alarm),
                                    contentDescription = null,
                                    tint = Light_Gray,
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "알림 내역이 없습니다",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Gray_01
                                )
                            }
                        }
                    } else {
                        // 전체삭제 버튼
                        Text(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .align(Alignment.End)
                                .clickable {
                                    viewModel.deleteAllAlarms()
                                },
                            text = "전체삭제",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Gray_01
                        )

                        // 알림 리스트
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(White),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(alarmItems, key = { it.notificationId }) { item ->
                                AlarmCard(
                                    item = item,
                                    onClick = {
                                        if (!item.isRead) {
                                            viewModel.markAlarmAsRead(item.notificationId)
                                        }
                                    },
                                    onDelete = {
                                        viewModel.deleteAlarm(item.notificationId)
                                        // 로컬에서도 즉시 삭제 (UI 반응성 향상)
                                        alarmItems = alarmItems.filter { it.notificationId != item.notificationId }
                                    }
                                )
                            }
                        }
                    }
                }
                is GetAlarmsState.Idle -> {
                    // 초기 상태
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Main_Navy)
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AlarmCard(
    item: AlarmListResponse,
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
                    text = item.body,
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