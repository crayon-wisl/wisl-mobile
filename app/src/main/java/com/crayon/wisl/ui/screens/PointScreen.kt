package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.entity.response.PointHistory
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray_02
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointScreen() {
    val allPointHistoryList = remember {
        listOf(
            PointHistory("2025.01.01. 12:12", "펀딩 후원", -3000, false),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true),
            PointHistory("2024.12.01. 12:14", "포인트 충전", 10000, true)
        )
    }

    var selectedFilter by remember { mutableStateOf("전체") }
    var expandedMenu by remember { mutableStateOf(false) }

    // 필터링된 리스트
    val filteredPointHistoryList = remember(selectedFilter, allPointHistoryList) {
        when (selectedFilter) {
            "입금만" -> allPointHistoryList.filter { it.isPlus }
            "출금만" -> allPointHistoryList.filter { !it.isPlus }
            else -> allPointHistoryList
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 포인트 카드
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(20.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(20.dp))
                .background(Main_Navy)
                .padding(6.dp)
                .border(
                    width = 1.dp,
                    color = White,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = "보유 포인트",
                    color = White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "10,000",
                            color = White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Point",
                            color = White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // 충전 버튼
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Yellow_02
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "충전",
                            color = Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_thunder),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 포인트 사용내역 헤더
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "포인트 사용내역",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Dark_Navy_01
            )

            // 필터 드롭다운 메뉴
            ExposedDropdownMenuBox(
                expanded = expandedMenu,
                onExpandedChange = { expandedMenu = it }
            ) {
                Row(
                    modifier = Modifier
                        .menuAnchor()
                        .clickable { expandedMenu = true }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedFilter,
                        color = Dark_Navy_01,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_filter),
                        contentDescription = null,
                        tint = Dark_Navy_01,
                        modifier = Modifier.size(14.dp)
                    )
                }

                ExposedDropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false },
                    modifier = Modifier
                        .width(100.dp)
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Dark_Navy_01, RoundedCornerShape(8.dp))
                ) {
                    // 전체 메뉴
                    val allInteractionSource = remember { MutableInteractionSource() }
                    val isAllPressed by allInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .background(if (isAllPressed) Main_Navy else White)
                            .clickable(
                                onClick = {
                                    selectedFilter = "전체"
                                    expandedMenu = false
                                },
                                interactionSource = allInteractionSource,
                                indication = null
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "전체",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isAllPressed) White else Dark_Navy_01
                        )
                    }

                    Divider(
                        color = Dark_Navy_01,
                        thickness = 1.dp
                    )

                    // 입금만 메뉴
                    val depositInteractionSource = remember { MutableInteractionSource() }
                    val isDepositPressed by depositInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(if (isDepositPressed) Main_Navy else White)
                            .clickable(
                                onClick = {
                                    selectedFilter = "입금만"
                                    expandedMenu = false
                                },
                                interactionSource = depositInteractionSource,
                                indication = null
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "입금만",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDepositPressed) White else Dark_Navy_01
                        )
                    }

                    Divider(
                        color = Dark_Navy_01,
                        thickness = 1.dp
                    )

                    // 출금만 메뉴
                    val withdrawInteractionSource = remember { MutableInteractionSource() }
                    val isWithdrawPressed by withdrawInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .background(if (isWithdrawPressed) Main_Navy else White)
                            .clickable(
                                onClick = {
                                    selectedFilter = "출금만"
                                    expandedMenu = false
                                },
                                interactionSource = withdrawInteractionSource,
                                indication = null
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "출금만",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isWithdrawPressed) White else Dark_Navy_01
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // 구분선
        Divider(
            color = Dark_Navy_01,
            thickness = 1.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 포인트 내역 리스트
        LazyColumn(
            modifier = Modifier.padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredPointHistoryList) { history ->
                PointHistoryItem(history)
                Spacer(modifier = Modifier.height(16.dp))
                // 구분선
                Divider(
                    color = Light_Gray_02,
                    thickness = 1.dp
                )
            }
        }
    }
}

@Composable
fun PointHistoryItem(history: PointHistory) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 아이콘
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = if (history.isPlus) painterResource(com.crayon.wisl.R.drawable.ic_point_add) else painterResource(com.crayon.wisl.R.drawable.ic_funding_point),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = history.date,
                    fontSize = 12.sp,
                    color = Gray_01,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = history.type,
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 금액
        Text(
            text = "${if (history.isPlus) "+" else ""}${String.format("%,d", history.amount)}원",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Dark_Navy_01
        )
    }
}