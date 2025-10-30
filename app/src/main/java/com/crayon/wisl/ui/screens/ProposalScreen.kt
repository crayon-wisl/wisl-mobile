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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.R
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.PlanningResponse
import com.crayon.wisl.data.response.PlanningStatus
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
import com.crayon.wisl.viewmodel.PlanningViewModel

/* ===================== Data ===================== */

enum class ProposalStatus { BEFORE, MATCHING, DONE }

data class ProposalItem(
    val id: Long,
    val author: String,
    val timeAgo: String,
    val category: String,
    val title: String,
    val summary: String,
    val status: ProposalStatus
)

fun ProposalStatus.label(): String = when (this) {
    ProposalStatus.BEFORE -> "매칭 전"
    ProposalStatus.MATCHING -> "매칭 중"
    ProposalStatus.DONE -> "매칭 완료"
}

private fun PlanningStatus.toUi(): ProposalStatus = when (this) {
    PlanningStatus.NOT_MATCHED -> ProposalStatus.BEFORE
    PlanningStatus.MATCHING    -> ProposalStatus.MATCHING
    PlanningStatus.MATCHED     -> ProposalStatus.DONE
}

fun PlanningResponse.toUi(): ProposalItem = ProposalItem(
    id = id,
    author = planner?.name ?: "익명",
    timeAgo = createdAt, // TODO: ISO8601 → "n시간 전" 포맷터 적용
    category = category.displayName,
    title = title,
    summary = description,
    status = status.toUi()
)

/* ===================== Screen ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalScreen(
    onClickAdd: () -> Unit = {},
    onClickItem: (ProposalItem) -> Unit = {}
) {
    val vm: PlanningViewModel = hiltViewModel()
    val state by vm.state.collectAsState()

    // 화면 진입 시 초기 데이터 로드
    LaunchedEffect(Unit) {
        vm.refresh()
    }

    val listState = rememberLazyListState()
    // 바닥 근처 도달 시 다음 페이지
    LaunchedEffect(listState.firstVisibleItemIndex, listState.layoutInfo.totalItemsCount) {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        if (lastVisible >= state.items.lastIndex - 2) vm.loadNext()
    }

    var query by remember { mutableStateOf("") }

    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 상단 토큰(정렬 + 상태 + 카테고리)
    val selectedTokens = remember(state.sort, state.categories, state.statuses) {
        buildList {
            add(if (state.sort == SortType.LATEST) "최신순" else "인기순")
            addAll(state.statuses.map {
                when (it) {
                    com.crayon.wisl.data.response.PlanningStatus.NOT_MATCHED -> "매칭 전"
                    com.crayon.wisl.data.response.PlanningStatus.MATCHING    -> "매칭 중"
                    com.crayon.wisl.data.response.PlanningStatus.MATCHED     -> "매칭 완료"
                }
            })
            addAll(state.categories.map { it.displayName })
        }
    }

    Scaffold(
        containerColor = White,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onClickAdd,
                containerColor = Main_Navy,
                contentColor = White,
                shape = CircleShape
            ) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = "추가")
            }
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
        ) {
            SearchBar(
                value = state.query,
                onValueChange = {
                    vm.setQuery(it)
                    vm.refresh()
                }
            )


            Spacer(Modifier.height(2.dp))
            // 어떤 토큰을 눌러도 바텀시트 열기
            FilterBar(
                tokens = selectedTokens,
                onClickOpenSheet = { showSheet = true }
            )

            LazyColumn(
                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                modifier = Modifier.fillMaxSize()
            ) {
                // 로딩 중이고 데이터가 없을 때
                if (state.loading && state.items.isEmpty()) {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Main_Navy)
                        }
                    }
                }
                // 에러가 있을 때
                else if (state.error != null) {
                    item(key = "error") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "데이터를 불러올 수 없습니다",
                                    fontSize = 16.sp,
                                    color = Gray_01,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = state.error ?: "",
                                    fontSize = 14.sp,
                                    color = Light_Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                // 데이터가 없을 때
                else if (state.items.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_idea),
                                    contentDescription = null,
                                    tint = Light_Gray,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = "아직 등록된 기획안이 없습니다",
                                    fontSize = 16.sp,
                                    color = Gray_01,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "첫 기획안을 등록해보세요!",
                                    fontSize = 14.sp,
                                    color = Light_Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                // 데이터가 있을 때
                else {
                    val lastIndex = state.items.lastIndex

                    itemsIndexed(state.items, key = { _, it -> it.id }) { index, item ->
                        val topPad = if (index == 0) 14.dp else 14.dp
                        ProposalRow(
                            item = item,
                            topPadding = topPad,
                            onClick = { onClickItem(item) }
                        )
                        if (index != lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = Gray_01)
                        }
                    }

                    // 더 로딩 중일 때 하단 인디케이터
                    if (state.loading) {
                        item(key = "bottom_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Main_Navy,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false
                vm.refresh()  },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            FilterSheet(
                sort = if (state.sort == SortType.LATEST) "최신순" else "인기순",
                onSort = {
                    vm.setSort(if (it == "최신순") SortType.LATEST else SortType.POPULAR)
                },
                statuses = state.statuses.map { it.toUi() }.toSet(),   // UI 상태 변환 함수 그대로 사용
                onToggleStatus = { s ->
                    when (s) {
                        ProposalStatus.BEFORE -> vm.toggleStatus(PlanningStatus.NOT_MATCHED)
                        ProposalStatus.MATCHING -> vm.toggleStatus(PlanningStatus.MATCHING)
                        ProposalStatus.DONE -> vm.toggleStatus(PlanningStatus.MATCHED)
                    }
                },
                categories = state.categories,            // ← 그대로 enum set 전달
                onToggleCategory = { vm.toggleCategory(it) }  // ← 그대로 enum 토글
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}


/* ===================== Composables ===================== */

@Composable
fun SearchBar(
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
fun FilterBar(
    tokens: List<String>,
    onClickOpenSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth().padding(start = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 선택 토큰들 (가로 스크롤). 토큰 탭 시 바텀시트 오픈
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(tokens) { token ->
                SelectedToken(
                    text = token,
                    onClick = onClickOpenSheet
                )
            }
        }
        // 우측 + 버튼은 FAB로 이동했으므로 여기선 없음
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
private fun SelectedToken(
    text: String,
    onClick: () -> Unit
) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Dark_Navy_03)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        Text(text, color = White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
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
                        .clip(CircleShape)                               // 1) 내용(이미지) 원형 클립
                        .background(Color(0xFFF2F6FF), CircleShape)      // 2) 배경 먼저
                        .border(1.dp, Black, CircleShape),               // 3) 테두리는 마지막(가장 바깥)
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_character_1),
                        contentDescription = "아이콘",
                        modifier = Modifier.size(20.dp),                 // 클립된 Box 안이라 자동으로 동그랗게 잘림
                        contentScale = ContentScale.Fit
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
    categories: Set<Category>,
    onToggleCategory: (Category) -> Unit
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
            Category.entries.forEach { cat ->
                val sel = cat in categories
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) Dark_Navy_03 else Light_Gray)
                        .clickable(
                            interactionSource = noRipple,
                            indication = null
                        ) { onToggleCategory(cat) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat.displayName,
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
