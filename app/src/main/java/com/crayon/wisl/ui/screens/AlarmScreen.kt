package com.crayon.wisl.ui.screens

import android.R.attr.contentDescription
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.entity.response.AlarmIconType
import com.crayon.wisl.entity.response.AlarmItem
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
fun AlarmScreen() {
    val alarmItems = listOf(
        AlarmItem(
            id = 1,
            icon = AlarmIconType.CHAT,
            title = "최운수",
            description = "계약서 확인 좀 해주세요.",
            timeAgo = "14분 전"
        ),
        AlarmItem(
            id = 2,
            icon = AlarmIconType.COMMENT,
            title = "배달 어플을 새롭게 만들고 싶다.",
            description = "이게 실제로 가능한 건가요?",
            timeAgo = "2시간 전"
        ),
        AlarmItem(
            id = 3,
            icon = AlarmIconType.COMMENT,
            title = "아이디어 댓글 알림",
            description = "댓글 내용",
            timeAgo = "1일 전"
        ),
        AlarmItem(
            id = 4,
            icon = AlarmIconType.COMMENT,
            title = "제안서 댓글 알림",
            description = "댓글 내용",
            timeAgo = "1일 전"
        ),
        AlarmItem(
            id = 5,
            icon = AlarmIconType.PROPOSAL_ACCEPTED,
            title = "배달 어플 개발하실 분 - 제안서",
            description = "제안이 수락되었습니다.",
            timeAgo = "2일 전"
        ),
        AlarmItem(
            id = 6,
            icon = AlarmIconType.PROPOSAL_REJECTED,
            title = "배달 어플 개발하실 분 - 제안서",
            description = "제안이 거절되었습니다.",
            timeAgo = "3일 전"
        ),
        AlarmItem(
            id = 7,
            icon = AlarmIconType.FUNDING_PAYMENT_SUCCESS,
            title = "둥근 둥근 티셔츠 프로젝트",
            description = "펀딩 결제가 완료되었습니다.",
            timeAgo = "3일 전",
            isRead = true
        ),
        AlarmItem(
            id = 8,
            icon = AlarmIconType.FUNDING_FAILED,
            title = "둥근 둥근 티셔츠 프로젝트",
            description = "펀딩이 실패되었습니다.",
            timeAgo = "3일 전",
            isRead = true
        ),
        AlarmItem(
            id = 9,
            icon = AlarmIconType.FUNDING_PAYMENT_FAILED,
            title = "둥근 둥근 티셔츠 프로젝트",
            description = "펀딩 결제가 실패되었습니다.",
            timeAgo = "3일 전",
            isRead = true
        )
    )

    Column(
        modifier = Modifier
        .fillMaxSize()
        .background(White)
    ) {
        if (alarmItems.isNotEmpty()) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.End),
                text = "전체삭제",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray_01
            )
        }
        if (alarmItems.isEmpty()) {
            // 알림이 없을 때 중앙에 메시지 표시
            Box(
                modifier = Modifier
                    .fillMaxSize(),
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
                items(alarmItems) { item ->
                    AlarmCard(item = item)
                }
            }
        }
    }
}

@Composable
fun AlarmCard(item: AlarmItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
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
                        color = when (item.icon) {
                            AlarmIconType.PROPOSAL_ACCEPTED -> Main_Navy
                            AlarmIconType.FUNDING_PAYMENT_SUCCESS -> Main_Navy
                            AlarmIconType.PROPOSAL_REJECTED -> Main_Navy
                            AlarmIconType.FUNDING_PAYMENT_FAILED -> Main_Navy
                            AlarmIconType.FUNDING_FAILED -> Main_Navy
                            else -> Main_Navy
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (item.icon) {
                    AlarmIconType.CHAT -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_chat_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.COMMENT -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_comment_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.PROPOSAL_ACCEPTED -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_proposal_accepted_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.PROPOSAL_REJECTED -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_proposal_rejected_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_PAYMENT_SUCCESS -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_filter),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_PAYMENT_FAILED -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_failed_alarm),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    AlarmIconType.FUNDING_FAILED -> {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_proposal_rejected_alarm),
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
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark_Navy_01
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 14.sp,
                    color = Gray_01
                )
            }

            Column {
                // X 버튼
                IconButton(
                    onClick = { /* 삭제 처리 */ },
                    modifier = Modifier.size(24.dp).align(Alignment.End)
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
                    text = item.timeAgo,
                    fontSize = 12.sp,
                    color = Gray_01,
                    fontWeight = FontWeight.SemiBold
                )
            }

        }
    }
}