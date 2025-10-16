package com.crayon.wisl.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Dark_Navy_03
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Navy_02
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow
import com.crayon.wisl.ui.theme.Yellow_02

/* ===================== Data ===================== */

enum class ProposalStatus { BEFORE, MATCHING, DONE }

data class ProposalItem(
    val id: String,
    val author: String,
    val timeAgo: String,
    val category: String,   // 예: "홈 · 리빙"
    val title: String,
    val summary: String,
    val status: ProposalStatus
)

private fun sampleProposals() = listOf(
    ProposalItem("1","김싸피","1시간 전","홈 · 리빙",
        "새로운 배달 서비스 함께 하실 분",
        "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가하면 어떨까요? 고객과 배달원 모두에게 안전할 수 있는…",
        ProposalStatus.BEFORE),
    ProposalItem("2","김싸피","1시간 전","홈 · 리빙",
        "새로운 배달 서비스 함께 하실 분",
        "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가하면 어떨까요? 고객과 배달원 모두에게 안전할 수 있는…",
        ProposalStatus.MATCHING),
    ProposalItem("3","김싸피","1시간 전","홈 · 리빙",
        "새로운 배달 서비스 함께 하실 분",
        "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가하면 어떨까요? 고객과 배달원 모두에게 안전할 수 있는…",
        ProposalStatus.DONE),
)

private fun ProposalStatus.label() = when (this) {
    ProposalStatus.BEFORE   -> "매칭 전"
    ProposalStatus.MATCHING -> "매칭 중"
    ProposalStatus.DONE     -> "매칭 완료"
}

/* ===================== Screen ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalScreen(
    onClickAdd: () -> Unit = {},
    onClickItem: (ProposalItem) -> Unit = {}
) {
    val allItems = remember { sampleProposals() }

    var query by remember { mutableStateOf("") }

    // ▼ 정렬(단일), 상태(복수), 카테고리(복수)
    var sort by remember { mutableStateOf("최신순") }                  // 단일 선택
    var statuses by remember { mutableStateOf(setOf<ProposalStatus>()) } // 복수 선택, 비어 있으면 전체
    var categories by remember { mutableStateOf(setOf<String>()) }       // 복수 선택

    // 바텀시트
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 선택된 토큰들(표시용) — 카테고리 칩 오른쪽에 노출
    val selectedTokens = remember(sort, categories, statuses) {
        buildList {
            add(sort)
            addAll(statuses.map { it.label() })
            addAll(categories)
        }
    }

    // 간단 필터링
    val items = remember(query, sort, statuses, categories, allItems) {
        allItems
            .filter { query.isBlank() || it.title.contains(query) || it.summary.contains(query) }
            .filter { statuses.isEmpty() || statuses.contains(it.status) }
            .filter { categories.isEmpty() || categories.contains(it.category) }
            .let {
                when (sort) {
                    "인기순" -> it // TODO: 인기순 정렬
                    else -> it     // 최신순 가정
                }
            }
    }

    Column(Modifier.fillMaxSize()) {

        /* 검색바: 스샷(3) 스타일 — 옅은 회색 바, 그림자/테두리/인디케이터 없음 */
        SearchBar(
            value = query,
            onValueChange = { query = it }
        )

        /* 카테고리 칩 + (선택 토큰들) + + 버튼(배경 없음) */
        FilterBar(
            tokens = selectedTokens,
            showCategory = !showSheet,
            onClickCategory = { showSheet = true },  // ← 상단 '카테고리'로 시트 열기
            onClickAdd = onClickAdd
        )

        /* 리스트 (줄 단위 + Divider) */
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(items, key = { _, it -> it.id }) { index,item ->
                val topPad = if (index == 0) 2.dp else 14.dp
                ProposalRow(
                    item = item,
                    topPadding = topPad,
                    onClick = { onClickItem(item) }
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = Gray_01
                )
            }
        }
    }

    /* 바텀시트: 상단 핸들 제거, 두 번째 스샷 배치 */
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null, // ← 회색 바(핸들) 제거
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            FilterSheet(
                sort = sort,
                onSort = { sort = it },
                statuses = statuses,
                onToggleStatus = { s ->
                    statuses = statuses.toMutableSet().also {
                        if (it.contains(s)) it.remove(s) else it.add(s)
                    }.toSet()
                },
                categories = categories,
                onToggleCategory = { c ->
                    categories = categories.toMutableSet().also {
                        if (it.contains(c)) it.remove(c) else it.add(c)
                    }.toSet()
                }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ===================== Composables ===================== */

@Composable
private fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit
) {
    val bg = Color(0xFFF5F5F5) // 세 번째 스샷 같은 아주 옅은 회색

    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp), clip = false) // ← 부드러운 그림자
            .background(bg, RoundedCornerShape(28.dp))
            .height(36.dp)                                         // 낮은 높이
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = "검색",
                tint = Main_Navy
            )
            Spacer(Modifier.width(10.dp))

            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = Color.Black,
                    fontSize = 16.sp              // 필요시 15~17sp 조절
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Dark_Navy_01),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
//                    if (value.isEmpty()) {
//                        Text("검색어를 입력하세요", color = Black)
//                    }
                    inner()
                }
            )
        }
    }
}


@Composable
private fun FilterBar(
    tokens: List<String>,
    showCategory: Boolean,
    onClickCategory: () -> Unit,
    onClickAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 왼쪽: '카테고리' 칩 + 선택 토큰들
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // 사용자 정의 칩(리플 제거)
            if (showCategory) {      // ← 열렸을 땐 안 보이게
                ChipPill(text = "카테고리", onClick = onClickCategory, true, true)
                Spacer(Modifier.width(9.dp))
            }

            // 선택값 표시 토큰들 (가로 스크롤)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(horizontal = 8.dp), // ← 양 끝 여백 확보
                modifier = Modifier.weight(1f)                     // 오른쪽 + 버튼과 충돌 방지
            ) {
                items(tokens) { token ->
                    SelectedToken(text = token)
                }
            }
        }

        // 오른쪽: + 버튼 (배경 없는 아이콘만)
        val noRipple = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(40.dp)
                .clickable(
                    interactionSource = noRipple,
                    indication = null
                ) { onClickAdd() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_plus),
                contentDescription = "추가",
                tint = Dark_Navy_01
            )
        }
    }
}

@Composable
private fun ChipPill(
    text: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    icon: Boolean = false,
    bottom: Boolean = false
) {
    val bg = if (selected) Dark_Navy_03 else Light_Gray
    val fg = if (selected) White else Dark_Navy_01
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) { onClick() }
            .padding(horizontal = 12.dp, vertical = if(bottom) 4.dp else 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp) // ← 간격 조정
        ) {
            Text(
                text,
                color = fg,
                fontWeight = if(bottom) FontWeight.Bold else FontWeight.Medium,
                fontSize = if(bottom) 11.sp else 14.sp
            )
            if (icon) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_filter),
                    contentDescription = "필터",
                    tint = White,
                    modifier = Modifier.size(14.dp) // ← 크기 살짝 줄이기
                )
            }
        }
    }

}

@Composable
private fun SelectedToken(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Dark_Navy_03)
            .padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        Text(
            text,
            color = White,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ProposalRow(
    item: ProposalItem,
    topPadding: Dp = 14.dp,
    onClick: () -> Unit
) {
    val noRipple = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) { onClick() }
            .padding(horizontal = 16.dp)
            .padding(top = topPadding, bottom = 14.dp)
    ) {

        // 상단: 아바타/작성자/시간 + 카테고리 pill(우측)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, Black)
                        .background(Color(0xFFF2F6FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_character_1), // drawable에 넣은 이미지 이름
                        contentDescription = "아이콘",
                        modifier = Modifier.size(20.dp), // 필요 시 크기 조절
                        contentScale = ContentScale.Fit   // fit, crop, fillBounds 등 선택 가능
                    )
                }


                Spacer(Modifier.width(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.author, fontWeight = FontWeight.Bold, color = Dark_Navy_01, fontSize = 15.sp, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                    Text(item.timeAgo, fontSize = 11.sp, color = Gray_01, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                }
            }
            Pill(text = item.category, bg = Main_Navy, fg = White)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = item.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Dark_Navy_01
        )

        Spacer(Modifier.height(9.dp))

        Text(
            text = item.summary,
            fontSize = 14.sp,
            color = Color(0xFF5A6678),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(8.dp))

        // 하단: ❤ 5개 기업 제안 중  +  [상태칩]
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_heart_filled),
                contentDescription = null,
                tint = Navy_02
            )
            Spacer(Modifier.width(6.dp))
            Text("5", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Dark_Navy_01)
            Text("개 기업 제안 중", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Main_Navy)
            Spacer(Modifier.width(10.dp))
            StatusChip(item.status)
        }
    }
}

@Composable
private fun Pill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatusChip(status: ProposalStatus) {
    val (bg, fg, label) = when (status) {
        ProposalStatus.BEFORE   -> Triple(Dark_Navy_03, White, "매칭 전")
        ProposalStatus.MATCHING -> Triple(Yellow, Black, "매칭 중")
        ProposalStatus.DONE     -> Triple(Yellow_02, White, "매칭 완료")
    }
    Surface(
        color = bg,
        contentColor = fg,
        shape = CircleShape // = RoundedCornerShape(percent = 50)
    ) {
        Text(
            text = label,
            maxLines = 1,
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            // ↓↓↓ 이 두 줄이 '두께'의 핵심 원인 제거
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                // (선택) 줄간 여백까지 최대한 줄이고 싶으면:
                lineHeight = 8.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}

/* ===================== Bottom Sheet ===================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    sort: String,
    onSort: (String) -> Unit,
    statuses: Set<ProposalStatus>,
    onToggleStatus: (ProposalStatus) -> Unit,
    categories: Set<String>,
    onToggleCategory: (String) -> Unit
) {
    val noRipple = remember { MutableInteractionSource() }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(top = 16.dp)
    ) {
        // 상단 한 줄: 최신/인기 (단일) + 상태(복수)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 5
        ) {
            // 정렬(단일)
            ChipPill(
                text = "최신순",
                onClick = { onSort("최신순") },
                selected = sort == "최신순",
                bottom = true
            )
            ChipPill(
                text = "인기순",
                onClick = { onSort("인기순") },
                selected = sort == "인기순",
                bottom = true
            )

            // 상태(복수)
            SelectableMultiChip(
                label = "매칭 전",
                selected = ProposalStatus.BEFORE in statuses
            ) { onToggleStatus(ProposalStatus.BEFORE) }

            SelectableMultiChip(
                label = "매칭 중",
                selected = ProposalStatus.MATCHING in statuses
            ) { onToggleStatus(ProposalStatus.MATCHING) }

            SelectableMultiChip(
                label = "매칭 완료",
                selected = ProposalStatus.DONE in statuses
            ) { onToggleStatus(ProposalStatus.DONE) }
        }

        // 얇은 구분선
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            thickness = 1.dp,
            color = Color(0xFFF4F4F4)
        )

        // 카테고리(복수 선택)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4,
            modifier = Modifier.fillMaxWidth()
        ) {
            val cats = listOf(
                "애플리케이션", "도서", "웹툰 · 만화", "디자인 · 문구",
                "캐릭터 · 굿즈", "홈 · 리빙"
            )
            cats.forEach { c ->
                val sel = c in categories
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) Dark_Navy_03 else Light_Gray)
                        .clickable(
                            interactionSource = noRipple,
                            indication = null
                        ) { onToggleCategory(c) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        c,
                        color = if (sel) White else Dark_Navy_01,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* 공용: 멀티 선택 칩(리플 제거) */
@Composable
private fun SelectableMultiChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Dark_Navy_03 else Light_Gray
    val fg = if (selected) White else Dark_Navy_01
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) { onClick() }
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
