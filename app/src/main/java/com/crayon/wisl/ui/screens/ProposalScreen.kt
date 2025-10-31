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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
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
import com.crayon.wisl.viewmodel.ProposalViewModel

/* ===================== Data ===================== */

enum class ProposalStatus { BEFORE, MATCHING, DONE }

data class ProposalItem(
    val id: Long,
    val author: String,
    val timeAgo: String,
    val category: String,
    val title: String,
    val summary: String,
    val status: ProposalStatus,
    val proposalNum: Int,
    val image: String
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

fun PlanningResponse.toUi(): ProposalItem? = planner?.let {
    ProposalItem(
        id = id,
        author = planner?.name ?: "익명",
        timeAgo = createdAt, // TODO: ISO8601 → "n시간 전" 포맷터 적용
        category = category.displayName,
        title = title,
        summary = description,
        status = status.toUi(),
        proposalNum = proposalNum,
        image = it.profile
    )
}

/* ===================== Screen ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalScreen(
    onClickAdd: () -> Unit = {},
    onClickItem: (ProposalItem) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
) {
    val planningVm: PlanningViewModel = hiltViewModel()
    val proposalVm: ProposalViewModel = hiltViewModel()

    val state by planningVm.state.collectAsState()
    val copyrightState by proposalVm.copyrightState.collectAsState()

    // 화면 진입 시 저작권 동의 체크
    LaunchedEffect(Unit) {
        proposalVm.getAllPlannings()
    }

    // 저작권 미동의 시 다이얼로그 표시
    when (copyrightState) {
        is ProposalViewModel.CopyrightState.NotAgreed -> {
            CopyrightDialog(
                onAgree = {
                    proposalVm.registerSignature()
                },
                onDisagree = { onNavigateToHome() },
                onNavigateToHome = { onNavigateToHome() }
            )
        }
        is ProposalViewModel.CopyrightState.Error -> {
            // 에러 시에도 다이얼로그로 안내
            ErrorDialog(
                message = (copyrightState as ProposalViewModel.CopyrightState.Error).message,
                onDismiss = { onNavigateToHome() }
            )
        }
        else -> {
            // Loading 또는 Agreed 상태일 때만 화면 표시
        }
    }

    // 화면 진입 시 초기 데이터 로드
    LaunchedEffect(Unit) {
        planningVm.refresh()
    }

    val listState = rememberLazyListState()
    // 바닥 근처 도달 시 다음 페이지
    LaunchedEffect(listState.firstVisibleItemIndex, listState.layoutInfo.totalItemsCount) {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        if (lastVisible >= state.items.lastIndex - 2) planningVm.loadNext()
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

    // 저작권 동의 완료된 경우에만 화면 표시
    if (copyrightState is ProposalViewModel.CopyrightState.Agreed) {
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
                        planningVm.setQuery(it)
                        planningVm.refresh()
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

                        itemsIndexed(state.items, key = { _, it -> it?.id!! }) { index, item ->
                            val topPad = if (index == 0) 14.dp else 14.dp
                            if (item != null) {
                                ProposalRow(
                                    item = item,
                                    topPadding = topPad,
                                    onClick = { onClickItem(item) }
                                )
                            }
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
                onDismissRequest = {
                    showSheet = false
                    planningVm.refresh()
                },
                sheetState = sheetState,
                containerColor = White,
                dragHandle = null,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                FilterSheet(
                    sort = if (state.sort == SortType.LATEST) "최신순" else "인기순",
                    onSort = {
                        planningVm.setSort(if (it == "최신순") SortType.LATEST else SortType.POPULAR)
                    },
                    statuses = state.statuses.map { it.toUi() }.toSet(),
                    onToggleStatus = { s ->
                        when (s) {
                            ProposalStatus.BEFORE -> planningVm.toggleStatus(PlanningStatus.NOT_MATCHED)
                            ProposalStatus.MATCHING -> planningVm.toggleStatus(PlanningStatus.MATCHING)
                            ProposalStatus.DONE -> planningVm.toggleStatus(PlanningStatus.MATCHED)
                        }
                    },
                    categories = state.categories,
                    onToggleCategory = { planningVm.toggleCategory(it) }
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/* ===================== Copyright Dialog ===================== */

@Composable
private fun CopyrightDialog(
    onAgree: () -> Unit,
    onDisagree: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    Dialog(onDismissRequest = { /* 뒤로가기로 닫히지 않도록 */ }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "저작권 보호 동의",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "기획안을 열람하기 위해서는\n저작권 보호에 동의하셔야 합니다.\n\n동의하지 않으실 경우\n해당 서비스는 이용하실 수 없습니다.",
                    fontSize = 14.sp,
                    color = Gray_01,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 동의 안함 버튼
                    Button(
                        onClick = onDisagree,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Light_Gray,
                            contentColor = Dark_Navy_01
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "동의 안함",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // 동의 버튼
                    Button(
                        onClick = onAgree,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Main_Navy,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "동의",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorDialog(
    message: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "오류 발생",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Red
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = Gray_01,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Main_Navy,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "확인",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}


/* ===================== Composables ===================== */

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit
) {
    val bg = Color(0xFFF5F5F5)

    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp), clip = false)
            .background(bg, RoundedCornerShape(28.dp))
            .height(36.dp)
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
                    fontSize = 16.sp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Dark_Navy_01),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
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
            .fillMaxWidth()
            .padding(start = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(tokens) { index, token ->
                SelectedToken(
                    text = token,
                    onClick = onClickOpenSheet
                )
            }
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
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                    modifier = Modifier.size(14.dp)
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
                        .background(Color(0xFFF2F6FF), CircleShape)
                        .border(1.dp, Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = item.image,
                        contentDescription = "아이콘",
                        placeholder = painterResource(R.drawable.ic_character_1),
                        error = painterResource(R.drawable.ic_character_1),
                        modifier = Modifier.size(20.dp),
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

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_heart_filled),
                contentDescription = null,
                tint = Navy_02
            )
            Spacer(Modifier.width(6.dp))
            Text(item.proposalNum.toString(), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Dark_Navy_01)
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
        shape = CircleShape
    ) {
        Text(
            text = label,
            maxLines = 1,
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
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
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 5
        ) {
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

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            thickness = 1.dp,
            color = Color(0xFFF4F4F4)
        )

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