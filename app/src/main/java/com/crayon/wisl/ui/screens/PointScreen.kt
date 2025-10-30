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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.data.response.PointHistory
import com.crayon.wisl.data.response.PointItem
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray_02
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02
import com.crayon.wisl.viewmodel.PointHistoryState
import com.crayon.wisl.viewmodel.PointViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointScreen(
    onNavigateToPointCharge: () -> Unit,
    viewModel: PointViewModel = hiltViewModel()
) {
    val pointHistoryState by viewModel.pointHistoryState.collectAsState()

    // 화면 최초 진입 시 포인트 내역 로드
    LaunchedEffect(Unit) {
        viewModel.loadPointHistory()
    }

    var selectedFilter by remember { mutableStateOf("전체") }
    var expandedMenu by remember { mutableStateOf(false) }

    // API 데이터에서 포인트 리스트 가져오기
    val allPointHistoryList = when (val state = pointHistoryState) {
        is PointHistoryState.Success -> state.data.pointList
        else -> emptyList()
    }

    // 총 포인트
    val totalPoint = when (val state = pointHistoryState) {
        is PointHistoryState.Success -> state.data.totalPoint
        else -> 0
    }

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
                            text = String.format("%,d", totalPoint),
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
                        onClick = {
                            onNavigateToPointCharge()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Yellow_02
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), // ✅ 내부 여백 최소화
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp) // ✅ 최소 높이만 지정
                    ) {
                        Text(
                            text = "충전",
                            color = Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = LocalTextStyle.current.copy(
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false
                                )
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_thunder),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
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
            when (pointHistoryState) {
                is PointHistoryState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Main_Navy)
                        }
                    }
                }
                is PointHistoryState.Error -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (pointHistoryState as PointHistoryState.Error).message,
                                color = Red,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                is PointHistoryState.Success -> {
                    items(filteredPointHistoryList) { pointItem ->
                        ApiPointHistoryItem(pointItem)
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
    }
}

@Composable
fun ApiPointHistoryItem(pointItem: PointItem) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()

    // 스타일(실제 그리는 Text와 동일하게)
    val dateStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Gray_01)
    val typeStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
    val amountStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)

    // 고정 크기 요소들 (아이콘 36dp, 아이콘-텍스트 간격 12dp)
    val iconDp = 36.dp
    val gapDp = 12.dp
    val rightStartPaddingDp = 8.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // 가용 폭(px)
        val maxWidthPx = with(density) { maxWidth.toPx() }

        // 왼쪽 텍스트 너비(px)
        val dateW = measurer.measure(pointItem.displayDate, style = dateStyle).size.width.toFloat()
        val typeW = measurer.measure(pointItem.displayType, style = typeStyle).size.width.toFloat()
        val leftTextW = maxOf(dateW, typeW)

        // 아이콘 + 간격까지 포함한 왼쪽 총 너비(px)
        val leftBlockW = with(density) { iconDp.toPx() + gapDp.toPx() } + leftTextW

        // 오른쪽 금액 텍스트 너비(px)
        val amountW = measurer.measure(
            text = pointItem.displayAmount,
            style = amountStyle
        ).size.width.toFloat()

        val rightPadPx = with(density) { rightStartPaddingDp.toPx() }

        // 한 줄 배치 가능 여부 체크
        val fitsInOneRow = leftBlockW + rightPadPx + amountW <= maxWidthPx

        if (fitsInOneRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(iconDp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = if (pointItem.isPlus)
                                painterResource(com.crayon.wisl.R.drawable.ic_point_add)
                            else
                                painterResource(com.crayon.wisl.R.drawable.ic_funding_point),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(gapDp))
                    Column {
                        Text(
                            text = pointItem.displayDate,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pointItem.displayType,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = pointItem.displayAmount,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(start = rightStartPaddingDp)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconDp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = if (pointItem.isPlus)
                                painterResource(com.crayon.wisl.R.drawable.ic_point_add)
                            else
                                painterResource(com.crayon.wisl.R.drawable.ic_funding_point),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(gapDp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = pointItem.displayDate,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pointItem.displayType,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = pointItem.displayAmount,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun PointHistoryItem(history: PointHistory) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()

    // 스타일(실제 그리는 Text와 동일하게)
    val dateStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Gray_01)
    val typeStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
    val amountStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)

    // 고정 크기 요소들 (아이콘 36dp, 아이콘-텍스트 간격 12dp)
    val iconDp = 36.dp
    val gapDp = 12.dp
    val rightStartPaddingDp = 8.dp // 금액 앞 여백(작게)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // 가용 폭(px)
        val maxWidthPx = with(density) { maxWidth.toPx() }

        // 왼쪽 텍스트 너비(px) — 위/아래 중 더 넓은 값 사용(컬럼이니까)
        val dateW = measurer.measure(history.date, style = dateStyle).size.width.toFloat()
        val typeW = measurer.measure(history.type, style = typeStyle).size.width.toFloat()
        val leftTextW = maxOf(dateW, typeW)

        // 아이콘 + 간격까지 포함한 왼쪽 총 너비(px)
        val leftBlockW = with(density) { iconDp.toPx() + gapDp.toPx() } + leftTextW

        // 오른쪽 금액 텍스트 너비(px)
        val amountW = measurer.measure(
            text = "${if (history.isPlus) "+" else ""}${String.format("%,d", history.amount)}원",
            style = amountStyle
        ).size.width.toFloat()

        val rightPadPx = with(density) { rightStartPaddingDp.toPx() }

        // 한 줄 배치 가능 여부 체크
        val fitsInOneRow = leftBlockW + rightPadPx + amountW <= maxWidthPx

        if (fitsInOneRow) {
            // ✅ 기존 UI 유지(한 줄)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(iconDp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = if (history.isPlus)
                                painterResource(com.crayon.wisl.R.drawable.ic_point_add)
                            else
                                painterResource(com.crayon.wisl.R.drawable.ic_funding_point),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(gapDp))
                    Column {
                        Text(
                            text = history.date,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = history.type,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "${if (history.isPlus) "+" else ""}${String.format("%,d", history.amount)}원",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(start = rightStartPaddingDp)
                )
            }
        } else {
            // ✅ 공간이 부족하면 금액을 다음 줄로 내려서 우측 정렬
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconDp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = if (history.isPlus)
                                painterResource(com.crayon.wisl.R.drawable.ic_point_add)
                            else
                                painterResource(com.crayon.wisl.R.drawable.ic_funding_point),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(gapDp))
                    Column(
                        modifier = Modifier.weight(1f) // 왼쪽이 가로 공간 확보
                    ) {
                        Text(
                            text = history.date,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = history.type,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // ↓ 아래줄 우측 정렬된 금액
                Text(
                    text = "${if (history.isPlus) "+" else ""}${String.format("%,d", history.amount)}원",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01,
                    textAlign = TextAlign.End,
                    maxLines = 2,          // 혹시 더 커져도 2줄까지 허용
                    softWrap = true,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}