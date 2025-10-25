package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.data.response.Contract
import com.crayon.wisl.data.response.UserType
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Light_Gray_02
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Navy_02
import com.crayon.wisl.ui.theme.White

@Composable
fun MyContractsScreen(
    contracts: List<Contract> = getSampleContracts(),
    onContractClick: (Contract) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(contracts) { contract ->
            ContractListItem(
                contract = contract,
                onClick = { onContractClick(contract) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContractListItem(
    contract: Contract,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // 계약서 카드
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // 상단 - 회사명/작성자와 날짜 (FlowRow 사용)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.Center,
                    maxItemsInEachRow = 2
                ) {
                    // 왼쪽: 회사명 또는 작성자
                    if (contract.userType == UserType.USER && contract.companyName != null) {
                        Text(
                            text = contract.companyName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Dark_Navy_01,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Text(
                            text = "기획자 ${contract.author}",
                            fontSize = 14.sp,
                            color = Navy_02,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    // 오른쪽: 날짜
                    Text(
                        text = contract.date,
                        fontSize = 12.sp,
                        color = Light_Gray_03,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 회사명이 있을 때만 대표이사 정보 표시
                if (contract.userType == UserType.USER && contract.companyName != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "대표이사 ${contract.author}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy_02,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 회색 배경 박스
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Light_Gray_02,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 왼쪽: 이미지
                        Surface(
                            modifier = Modifier.size(60.dp),
                            shape = RoundedCornerShape(40.dp)
                        ) {
                            // 이미지 placeholder - 실제 이미지로 교체 필요
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                                    contentDescription = "계약 이미지",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // 오른쪽: 내용
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            // 내용
                            Text(
                                text = contract.title,
                                fontSize = 14.sp,
                                color = Dark_Navy_01,
                                maxLines = 1,
                                fontWeight = FontWeight.SemiBold,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // 하단 정보
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                    contentDescription = "매칭",
                                    tint = Navy_02,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${contract.matchingCount}개 기업 매칭",
                                    fontSize = 14.sp,
                                    color = Navy_02,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 샘플 데이터
fun getSampleContracts(): List<Contract> {
    return listOf(
        Contract(
            id = "2",
            userType = UserType.COMPANY,
            date = "2025.09.20",
            author = "최윤수",
            title = "블루투스 샤워기 좀 누가 만들어주세요.",
            matchingCount = 522
        ),
        Contract(
            id = "1",
            userType = UserType.USER,
            companyName = "(주) 송진주식회사",
            author = "송송진",
            date = "2025.09.20",
            title = "블루투스 샤워기 좀 누가 만들어주세요.",
            matchingCount = 522
        )
    )
}