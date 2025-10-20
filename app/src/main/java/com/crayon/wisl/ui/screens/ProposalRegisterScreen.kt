package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Dark_Navy_03
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.LLightGray
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

// ui/screens/ProposalCreateScreen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalRegisterScreen(
    onBack: () -> Unit,
    onRegisterStateChanged: (Boolean) -> Unit,
    onRegisterClickChanged: (() -> Unit) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }

    // 등록 버튼 활성화: 제목 + 내용 + 카테고리 모두 채워졌을 때
    LaunchedEffect(title, body, category) {
        onRegisterStateChanged(title.isNotBlank() && body.isNotBlank() && category != null)
    }

    // 등록 콜백
    LaunchedEffect(Unit) {
        onRegisterClickChanged {
            // TODO: API로 등록
            onBack()
        }
    }

    // 화면
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // 제목 - 밑줄 텍스트필드 (기존 유틸 재사용했다면 그대로 호출)
        UnderlineTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "제목을 입력해주세요.",
            textStyle = LocalTextStyle.current.copy(
                color = Gray_01, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
            ),
            underlineColor = Dark_Navy_01,
            underlineThickness = 1.dp,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        )

        Spacer(Modifier.height(15.dp))

        // 내용
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = LLightGray
        ) {
            TextField(
                value = body,
                onValueChange = { body = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 83.dp),
                placeholder = { Text("내용을 입력해주세요.", color = Gray_01, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeight = 15.sp, // 줄 간격 조절 (작을수록 촘촘)
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    ))},
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = LLightGray,
                    unfocusedContainerColor = LLightGray,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Main_Navy
                )
            )
        }

        Spacer(Modifier.height(15.dp))

        // 카테고리
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("카테고리", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(LLightGray)
                    .clickable { showCategorySheet = true }
                    .padding(start = 8.dp, end = 5.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(category ?: "카테고리", color = Gray_01, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 13.sp, // 줄 간격 조절 (작을수록 촘촘)
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(painterResource(R.drawable.ic_down_arrow_category), null, tint = Gray_01 , modifier = Modifier.height(6.dp))
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Text("첨부파일", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(7.dp))
        // 첨부파일 (PDF)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(5.dp),
            color = LLightGray
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { /* TODO: 파일 피커 */ }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(painterResource(R.drawable.ic_pdf), null, tint = Main_Navy)
                Spacer(Modifier.width(8.dp))
                Text("PDF 추가하기", color = Main_Navy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeight = 15.sp, // 줄 간격 조절 (작을수록 촘촘)
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    ))
            }
        }

        Spacer(Modifier.height(15.dp))

        Text("창작자 소개", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(7.dp))
        AuthorCard(true) // ← 기존 카드 재사용 (보기 전용)
        Spacer(Modifier.height(24.dp))
    }

    // 카테고리 바텀시트: 카테고리만, 단일 선택, 선택 즉시 닫힘
    if (showCategorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CategoryOnlySheet(
                selected = category,
                onSelect = {
                    category = it
                    showCategorySheet = false
                }
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryOnlySheet(
    selected: String?,
    onSelect: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4
        ) {
            val cats = listOf(
                "애플리케이션", "도서", "웹툰 · 만화", "디자인 · 문구",
                "캐릭터 · 굿즈", "홈 · 리빙"
            )
            cats.forEach { c ->
                val sel = c == selected
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) Dark_Navy_03 else Light_Gray)
                        .clickable { onSelect(c) } // ← 선택 즉시 닫힘(상위에서 처리)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        c,
                        color = if (sel) White else Dark_Navy_01,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
