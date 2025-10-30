package com.crayon.wisl.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.R
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.FundingsResponse
import com.crayon.wisl.ui.theme.*
import com.crayon.wisl.viewmodel.FundingViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/* ===================== Funding Data (UI 모델 그대로 유지) ===================== */
data class FundingItem(
    val id: String,
    val imageRes: Int,
    val author: String,
    val title: String
)

/* ===================== 라벨/ENUM 헬퍼 ===================== */
private fun sortLabel(s: SortType) = when (s) {
    SortType.LATEST -> "최신순"
    SortType.POPULAR -> "인기순"
}
private fun sortEnum(label: String) = when (label) {
    "인기순" -> SortType.POPULAR
    else -> SortType.LATEST
}

// Category ↔ Label 은 displayName을 단일 소스오브트루스로 사용
private fun labelOf(cat: Category): String = cat.displayName
private fun enumOf(label: String): Category? = Category.entries.firstOrNull { it.displayName == label }

/* ===================== Funding Screen ===================== */

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun FundingScreen(
    onClickAdd: () -> Unit = {},
    onClickItem: (FundingItem) -> Unit = {}
) {
    val viewModel: FundingViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    // 검색어
    var query by remember { mutableStateOf(state.query) }

    // 정렬/카테고리(표시는 displayName)
    var sort by remember { mutableStateOf(sortLabel(state.sort)) }
    var categories by remember { mutableStateOf(state.categories.map(::labelOf).toSet()) }

    // FundingScreen() 내부 최상단 side-effect들 근처에 추가
    LaunchedEffect(Unit) {
        Log.d("Funding", "FundingScreen: 첫번쨰")
        viewModel.refresh()

    }


    // 선택 토큰(정렬 + 카테고리)
    val selectedTokens = remember(sort, categories) {
        buildList {
            add(sort)
            addAll(categories)
        }
    }

    // 바텀시트
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 서버 데이터 → UI 모델
    val uiItems: List<FundingItem> = remember(state.items) {
        state.items.map(FundingsResponse::toUi)
    }

    // 좋아요 토글(낙관적 적용)
    var liked by remember { mutableStateOf(setOf<String>()) }
    fun toggleLike(id: String) {
        liked = liked.toMutableSet().apply { if (!add(id)) remove(id) }.toSet()
        id.toLongOrNull()?.let { viewModel.toggleLike(it) }
    }

    // 검색 디바운스
    LaunchedEffect(Unit) {
        snapshotFlow { query }
            .debounce(350)
            .distinctUntilChanged()
            .collect { q ->
                viewModel.setQuery(q)
                viewModel.refresh()
            }
    }

    // 정렬 변경 → VM
    LaunchedEffect(sort) {
        viewModel.setSort(sortEnum(sort))
        viewModel.refresh()
    }

    // 카테고리 변경 → VM (displayName → enum)
    LaunchedEffect(categories) {
        val enums: Set<Category> = categories.mapNotNull(::enumOf).toSet()
        val current = state.categories

        // 제거
        current.filter { it !in enums }.forEach { viewModel.toggleCategory(it) }
        // 추가
        enums.filter { it !in current }.forEach { viewModel.toggleCategory(it) }

        viewModel.refresh()
    }

    // 무한 스크롤
    val gridState = rememberLazyGridState()
    LaunchedEffect(gridState, state.hasNext, state.loading) {
        snapshotFlow {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = gridState.layoutInfo.totalItemsCount
            last >= total - 4 && total > 0
        }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                if (!state.loading && state.hasNext) viewModel.loadNext()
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
            ) { Icon(painterResource(R.drawable.ic_plus), contentDescription = "추가") }
        }
    ) { inner ->
        Column(Modifier.fillMaxSize()) {
            // 기존 SearchBar 사용
            SearchBar(value = query, onValueChange = { query = it })

            Spacer(Modifier.height(2.dp))

            // 기존 FilterBar 사용(토큰 클릭 → 바텀시트)
            FilterBar(
                tokens = selectedTokens,
                onClickOpenSheet = { showSheet = true }
            )

            // 2열 그리드
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                contentPadding = PaddingValues(
                    start = 12.dp, end = 12.dp,
                    top = 8.dp, bottom = inner.calculateBottomPadding() + 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    count = uiItems.size,
                    key = { uiItems[it].id }
                ) { idx ->
                    val item = uiItems[idx]
                    FundingCard(
                        item = item,
                        liked = item.id in liked,
                        onToggleLike = { toggleLike(item.id) },
                        onClick = { onClickItem(item) }
                    )
                }

                if (state.loading && state.items.isNotEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Main_Navy, modifier = Modifier.size(28.dp))
                        }
                    }
                }

                if (!state.loading && state.items.isEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_idea),
                                    contentDescription = null,
                                    tint = Light_Gray,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text("등록된 펀딩이 없습니다", fontSize = 16.sp, color = Gray_01)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            FundingFilterSheet(
                sort = sort,
                onSort = { sort = it },
                categories = categories,
                onToggleCategory = { c ->
                    categories = categories.toMutableSet().also {
                        if (c in it) it.remove(c) else it.add(c)
                    }.toSet()
                }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ===================== Funding Card (UI 그대로) ===================== */

@Composable
private fun FundingCard(
    item: FundingItem,
    liked: Boolean,
    onToggleLike: () -> Unit,
    onClick: () -> Unit
) {
    val noRipple = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(8.dp, RoundedCornerShape(8.dp), clip = false)
                .clip(RoundedCornerShape(5.dp))
        ) {
            Image(
                painter = painterResource(item.imageRes),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(interactionSource = noRipple, indication = null) { onToggleLike() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = if (liked)
                        painterResource(R.drawable.ic_heart_filled_border)
                    else
                        painterResource(R.drawable.ic_heart_empty_border),
                    contentDescription = if (liked) "좋아요 취소" else "좋아요",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = item.author,
            color = Gray_01,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = item.title,
            color = Black,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
    }
}

/* ===================== Bottom Sheet (displayName 기반) ===================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FundingFilterSheet(
    sort: String,
    onSort: (String) -> Unit,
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            thickness = 1.dp,
            color = Color(0xFFF4F4F4)
        )

        val cats = remember { Category.entries.map(::labelOf) }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4,
            modifier = Modifier.fillMaxWidth()
        ) {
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

/* ===================== 재사용 칩 ===================== */

@Composable
private fun ChipPill(
    text: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    bottom: Boolean = false
) {
    val bg = if (selected) Main_Navy else Light_Gray
    val fg = if (selected) White else Dark_Navy_01
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 12.dp, vertical = if (bottom) 4.dp else 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = fg,
            fontWeight = if (bottom) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (bottom) 11.sp else 14.sp
        )
    }
}

/* ===================== DTO → UI 매퍼 ===================== */

fun FundingsResponse.toUi(): FundingItem = FundingItem(
    id = id.toString(),
    imageRes = R.drawable.ic_temp_image3, // 서버 썸네일 붙기 전까지 플레이스홀더
    author = fundingOwner ?: "익명",
    title = title
)
