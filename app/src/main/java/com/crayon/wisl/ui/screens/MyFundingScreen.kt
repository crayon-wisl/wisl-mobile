package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.crayon.wisl.data.response.FundingItem
import com.crayon.wisl.data.response.FundingStatus
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import kotlin.collections.filter

@Composable
fun MyFundingScreen() {
    // 예시 데이터
    val fundingList = listOf(
        FundingItem(
            title = "한동근 티셔츠 판매합니다!!!",
            subtitle = "한동근 티셔츠 세트 (x1)",
            amount = "9,000원",
            date = "2025.10.20",
            deliveryDate = "2025.10.20",
            status = FundingStatus.SUCCESS
        ),
        FundingItem(
            title = "한동근 티셔츠 판매합니다!!!",
            subtitle = "한동근 티셔츠 세트 (x1)",
            amount = "9,000원",
            date = "2025.09.20",
            deliveryDate = null,
            status = FundingStatus.ONGOING
        ),
        FundingItem(
            title = "한동근 티셔츠 판매합니다!!!",
            subtitle = "한동근 티셔츠 세트 (x1)",
            amount = "9,000원",
            date = "2025.09.20",
            imageUrl = "https://picsum.photos/200",
            deliveryDate = null,
            status = FundingStatus.FAILED
        )
    )

    // status별로 그룹핑
    val successFundings = fundingList.filter { it.status == FundingStatus.SUCCESS }
    val ongoingFundings = fundingList.filter { it.status == FundingStatus.ONGOING }
    val failedFundings = fundingList.filter { it.status == FundingStatus.FAILED }

    val fundingCategories = listOf(
        "후원 성공" to successFundings,
        "후원 진행 중" to ongoingFundings,
        "후원 실패" to failedFundings
    )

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
                        showCancelButton = funding.status == FundingStatus.ONGOING
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun FundingCard(
    funding: FundingItem,
    showCancelButton: Boolean = false
) {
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
                    model = funding.imageUrl,
                    contentDescription = "펀딩 이미지",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                // 카테고리 배지 (왼쪽 위, 이미지 밖으로 살짝 벗어남)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-8).dp, y = (-8).dp),
                    color = Main_Navy,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "카테고리",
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
                    text = funding.date.replace(".", "/") + " 후원",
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

                Spacer(modifier = Modifier.height(2.dp))

                // 부제목
                Text(
                    text = funding.subtitle,
                    fontSize = 12.sp,
                    color = Gray_01,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.weight(1f))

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
                            text = funding.amount,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Dark_Navy_01,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // 선물 전달 완료 (있을 경우에만)
                        if (funding.deliveryDate != null) {
                            Text(
                                text = "${funding.deliveryDate} 선물 전달 완료",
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
                            onClick = { /* 취소 동작 */ },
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