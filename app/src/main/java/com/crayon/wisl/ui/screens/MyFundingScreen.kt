package com.crayon.wisl.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crayon.wisl.data.response.FundingStatus
import com.crayon.wisl.data.response.MyFundingResponse
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MyFundingScreen(
    viewModel: com.crayon.wisl.viewmodel.MyFundingViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // 샘플 데이터 (fallback)
    val sampleList = listOf(
        MyFundingResponse(
            supportId = 1,
            fundingId = 1,
            category = "DIGITAL_IT",
            image = "https://picsum.photos/200",
            title = "한동근 티셔츠 판매합니다!!!",
            items = listOf(
                com.crayon.wisl.data.response.FundingItemDetail(
                    itemId = 1,
                    title = "한동근 티셔츠 세트",
                    content = "x1",
                    amount = 3000
                ),
                com.crayon.wisl.data.response.FundingItemDetail(
                    itemId = 2,
                    title = "구성 요소 1",
                    content = "x1",
                    amount = 3000
                ),
                com.crayon.wisl.data.response.FundingItemDetail(
                    itemId = 3,
                    title = "구성 요소 2",
                    content = "x1",
                    amount = 3000
                )
            ),
            totalAmount = 9000,
            supportedAt = "2025-10-29T11:38:36.700Z",
            fundingStatus = "SUCCESS",
            deliveryDate = "2025-10-29"
        ),
        MyFundingResponse(
            supportId = 2,
            fundingId = 2,
            category = "FASHION",
            image = null,
            title = "한동근 티셔츠 판매합니다!!!",
            items = listOf(
                com.crayon.wisl.data.response.FundingItemDetail(
                    itemId = 4,
                    title = "한동근 티셔츠 세트",
                    content = "x1",
                    amount = 9000
                )
            ),
            totalAmount = 9000,
            supportedAt = "2025-09-20T10:00:00.000Z",
            fundingStatus = "ONGOING",
            deliveryDate = null
        )
    )

    // API 데이터 또는 샘플 데이터 사용
    val fundingList = when (val currentState = state) {
        is com.crayon.wisl.viewmodel.MyFundingState.Success -> currentState.fundings
        else -> sampleList
    }

    // status별로 그룹핑
    val successFundings = fundingList.filter { it.fundingStatus == "SUCCESS" }
    val ongoingFundings = fundingList.filter { it.fundingStatus == "ONGOING" || it.fundingStatus == "BEFORE_STARTING" }
    val failedFundings = fundingList.filter { it.fundingStatus == "FAILED" }

    val fundingCategories = listOf(
        "후원 성공" to successFundings,
        "후원 진행 중" to ongoingFundings,
        "후원 실패" to failedFundings
    )

    when (state) {
        is com.crayon.wisl.viewmodel.MyFundingState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Main_Navy)
            }
            return
        }
        is com.crayon.wisl.viewmodel.MyFundingState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = (state as com.crayon.wisl.viewmodel.MyFundingState.Error).message,
                    color = com.crayon.wisl.ui.theme.Red,
                    fontSize = 14.sp
                )
            }
            return
        }
        else -> {}
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        fundingCategories.forEach { (category, items) ->
            if (items.isNotEmpty()) {
                item {
                    Text(
                        text = "$category (${items.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Black,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(items) { funding ->
                    FundingCard(
                        funding = funding,
                        showCancelButton = funding.fundingStatus == "ONGOING" || funding.fundingStatus == "BEFORE_STARTING"
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun FundingCard(
    funding: MyFundingResponse,
    showCancelButton: Boolean = false
) {
    // 펼침/접힘 상태
    var isExpanded by remember { mutableStateOf(false) }
    val hasMultipleItems = funding.items.size > 1

    // 날짜 포맷팅 (ISO 8601 → yyyy/MM/dd)
    val formattedDate = try {
        val dateTime = LocalDateTime.parse(funding.supportedAt, DateTimeFormatter.ISO_DATE_TIME)
        dateTime.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
    } catch (e: Exception) {
        funding.supportedAt.substring(0, 10).replace("-", "/")
    }

    // 금액 포맷팅 (9000 → 9,000원)
    val formattedAmount = NumberFormat.getNumberInstance(Locale.KOREA).format(funding.totalAmount) + "원"

    // 카테고리 한글 변환
    val categoryText = when (funding.category) {
        "DIGITAL_IT" -> "디지털/IT"
        "FASHION" -> "패션"
        "BEAUTY" -> "뷰티"
        "FOOD" -> "식품"
        "SPORTS" -> "스포츠"
        "HOME" -> "홈/리빙"
        "CULTURE" -> "문화"
        else -> funding.category
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 이미지 영역
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(80.dp)
            ) {
                AsyncImage(
                    model = funding.image,
                    contentDescription = "펀딩 이미지",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                // 카테고리 배지
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-8).dp, y = (-8).dp),
                    color = Main_Navy,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = categoryText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 내용 영역
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 80.dp)
            ) {
                // 날짜 - 오른쪽 상단
                Text(
                    text = "$formattedDate 후원",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Light_Gray_03,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 제목
                Text(
                    text = funding.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark_Navy_01,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 아이템 리스트 (첫 번째 항목은 항상 표시)
                Column {
                    // 첫 번째 항목
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val firstItem = funding.items.first()
                        Text(
                            text = "• ${firstItem.title} (${firstItem.content})",
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        // 여러 개일 경우 펼치기/접기 버튼
                        if (hasMultipleItems) {
                            Icon(
                                imageVector = if (isExpanded)
                                    Icons.Default.KeyboardArrowUp
                                else
                                    Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "접기" else "펼치기",
                                tint = Gray_01,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { isExpanded = !isExpanded }
                            )
                        }
                    }

                    // 나머지 항목들 (펼쳤을 때만 표시)
                    AnimatedVisibility(
                        visible = isExpanded && hasMultipleItems,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            funding.items.drop(1).forEach { item ->
                                Text(
                                    text = "• ${item.title} (${item.content})",
                                    fontSize = 12.sp,
                                    color = Gray_01,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 하단: 금액과 버튼
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = formattedAmount,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Dark_Navy_01,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // 선물 전달 완료 (있을 경우에만)
                        if (funding.deliveryDate != null) {
                            val formattedDeliveryDate = funding.deliveryDate.replace("-", "/")
                            Text(
                                text = "$formattedDeliveryDate 선물 전달 완료",
                                fontSize = 10.sp,
                                color = Main_Navy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (showCancelButton) {
                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = {
                                // TODO: 후원 취소 API 호출
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Dark_Navy_01,
                                containerColor = Light_Gray
                            ),
                            contentPadding = PaddingValues(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            modifier = Modifier
                                .wrapContentWidth()
                                .heightIn(min = 32.dp)
                        ) {
                            Text(
                                text = "후원 취소",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Dark_Navy_01
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
}