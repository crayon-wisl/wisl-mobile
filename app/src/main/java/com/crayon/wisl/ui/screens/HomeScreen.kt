package com.crayon.wisl.ui.screens

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.crayon.wisl.data.response.Idea
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.util.formatTimeAgo
import com.crayon.wisl.viewmodel.HomeViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToIdeaRegister: () -> Unit,
    onNavigateToIdeaDetail: (Int, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedSortOrder by remember { mutableStateOf<String?>("최신순") }
    var selectedCategories by remember { mutableStateOf<Set<String>>(emptySet()) }

    val ideas by viewModel.ideas.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val hasNext by viewModel.hasNext.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val isInitialLoadComplete by viewModel.isInitialLoadComplete.collectAsStateWithLifecycle()
    val hasLoadFailed by viewModel.hasLoadFailed.collectAsStateWithLifecycle()

    // ⭐ Lifecycle 기반 화면 재진입 감지
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        lifecycleOwner.lifecycle.addObserver(object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                if (isInitialLoadComplete) {
                    Log.d("HomeScreen", "🔄 화면 재진입 (onResume) - 데이터 갱신")
                    viewModel.refresh()
                }
            }
        })
    }

    // 화면 진입 시 초기 데이터 로드 (한 번만)
    LaunchedEffect(Unit) {
        Log.d("HomeScreen", "🟢 화면 진입/재진입")
        if (!isInitialLoadComplete && !hasLoadFailed) {
            Log.d("HomeScreen", "📡 초기 데이터 로드")
            viewModel.loadIdeas()
        } else if (hasLoadFailed) {
            Log.d("HomeScreen", "⚠️ 이전 로드 실패 - 재시도는 수동으로만")
        } else {
            Log.d("HomeScreen", "✅ 이미 로드 완료 - 스킵")
        }
    }

    val sortOptions = listOf("최신순", "인기순")
    val categories = listOf("애플리케이션", "도서", "웹툰·만화", "디자인·문구", "캐릭터·굿즈", "홈·리빙")

    // 필터링 및 정렬된 아이디어 목록
    val filteredIdeaPosts by remember(ideas, selectedSortOrder, selectedCategories, searchQuery) {
        derivedStateOf {
            ideas.asSequence()
                .filter { idea ->
                    searchQuery.isNullOrBlank() ||
                            idea.title.contains(searchQuery!!, true) ||
                            idea.content.contains(searchQuery!!, true)
                }
                .filter { idea ->
                    selectedCategories.isEmpty() || idea.category in selectedCategories
                }
                .let { seq ->
                    when (selectedSortOrder) {
                        "인기순" -> seq.sortedByDescending { it.likedCount }
                        else -> seq
                    }
                }
                .toList()
        }
    }

    val popularPosts by remember(ideas) {
        derivedStateOf {
            ideas.sortedByDescending { it.likedCount }.take(5)
        }
    }

    val listState = rememberLazyListState()

    // ⭐ 무한 스크롤 로직 (에러 체크 포함)
    LaunchedEffect(listState, isInitialLoadComplete, hasNext, isLoading, error) {
        if (!isInitialLoadComplete) {
            Log.d("HomeScreen", "⏸️ 초기 로드 미완료 - 무한스크롤 대기")
            return@LaunchedEffect
        }

        if (error != null) {
            Log.d("HomeScreen", "⏸️ 에러 발생 - 무한스크롤 중단")
            return@LaunchedEffect
        }

        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            val lastVisibleItem = visibleItems.lastOrNull()
            val totalItems = layoutInfo.totalItemsCount

            lastVisibleItem != null &&
                    totalItems > 0 &&
                    lastVisibleItem.index == totalItems - 1
        }
            .distinctUntilChanged()
            .filter { shouldLoadMore -> shouldLoadMore }
            .collect {
                if (!isLoading && hasNext && error == null) {
                    Log.d("HomeScreen", "🔄 무한스크롤 트리거 - 마지막 아이템 도달")
                    viewModel.loadMoreIdeas()
                } else {
                    Log.d("HomeScreen", "⏸️ 로딩 조건 불충족 (hasNext=$hasNext, isLoading=$isLoading)")
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState
        ) {
            // 인기글 섹션
            if (searchQuery.isNullOrEmpty()) {
                item(key = "popular_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_hot),
                            contentDescription = "인기글",
                            tint = Main_Navy,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "인기글",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Dark_Navy_01
                        )
                    }
                }

                if (popularPosts.isNotEmpty()) {
                    item(key = "popular_pager") {
                        val pagerState = rememberPagerState(pageCount = { popularPosts.size })
                        Column {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                pageSpacing = 16.dp,
                                modifier = Modifier.fillMaxWidth(),
                                key = { index -> "popular_${popularPosts[index].ideaId}_$index" }
                            ) { page ->
                                PopularPostCard(
                                    post = popularPosts[page],
                                    onClick = { ideaId, title ->
                                        onNavigateToIdeaDetail(
                                            ideaId,
                                            title
                                        )
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                repeat(popularPosts.size) { index ->
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (index == pagerState.currentPage) Main_Navy else Light_Gray)
                                    )
                                    if (index < popularPosts.size - 1) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                }
                            }
                        }
                    }
                } else if (!isLoading) {
                    item(key = "popular_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(com.crayon.wisl.R.drawable.ic_hot),
                                    contentDescription = null,
                                    tint = Light_Gray,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "아직 인기글이 없습니다",
                                    fontSize = 16.sp,
                                    color = Gray_01,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "첫 인기글의 주인공이 되어보세요!",
                                    fontSize = 14.sp,
                                    color = Light_Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // 헤더 (sticky)
            stickyHeader(key = "idea_header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(com.crayon.wisl.R.drawable.ic_idea),
                                    contentDescription = "아이디어",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (searchQuery.isNullOrEmpty()) "아이디어" else "검색 결과",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Dark_Navy_01
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                selectedSortOrder?.let { sortOrder ->
                                    ChipPill(
                                        text = sortOrder,
                                        onClick = { showBottomSheet = true },
                                        selected = false,
                                        icon = true
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                if (!searchQuery.isNullOrEmpty()) {
                                    SelectedToken(
                                        text = searchQuery!!,
                                        onRemove = { viewModel.clearSearchQuery() },
                                        onClick = { showBottomSheet = true }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                selectedCategories.forEach { category ->
                                    SelectedToken(
                                        text = category,
                                        onRemove = {
                                            selectedCategories = selectedCategories - category
                                        },
                                        onClick = { showBottomSheet = true }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                            }
                        }

                        if (!searchQuery.isNullOrEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "\"$searchQuery\"",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Main_Navy
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "결과 ${filteredIdeaPosts.size}개",
                                    fontSize = 14.sp,
                                    color = Gray_01
                                )
                            }
                        }
                    }
                }
            }

            // 에러 발생 시
            if (error != null && ideas.isEmpty()) {
                item(key = "error_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(com.crayon.wisl.R.drawable.ic_hot),
                                contentDescription = null,
                                tint = Light_Gray,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "서버 연결 오류",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Dark_Navy_01,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = error!!,
                                fontSize = 14.sp,
                                color = Gray_01,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Button(
                                onClick = {
                                    viewModel.clearError()
                                    viewModel.refresh()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Main_Navy,
                                    contentColor = White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .width(200.dp)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "다시 시도",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
            // 초기 로딩 중일 때
            else if (isLoading && ideas.isEmpty()) {
                item(key = "initial_loading") {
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
            // 아이디어 목록
            else if (filteredIdeaPosts.isNotEmpty()) {
                itemsIndexed(
                    items = filteredIdeaPosts,
                    key = { index, item ->
                        val id = item.ideaId
                        "idea-${if (id > 0) id else "tmp-${item.hashCode()}-$index"}"
                    }
                ) { index, post ->
                    IdeaPostCard(
                        post = post,
                        onClick = { ideaId, title -> onNavigateToIdeaDetail(ideaId, title) }
                    )
                }

                // 하단 로딩 인디케이터 (추가 로딩 중)
                if (isLoading) {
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
            // 데이터가 없을 때
            else if (!isLoading) {
                item(key = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(com.crayon.wisl.R.drawable.ic_idea),
                                contentDescription = null,
                                tint = Light_Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (!searchQuery.isNullOrEmpty()) {
                                    "검색 결과가 없습니다"
                                } else {
                                    "아직 등록된 아이디어가 없습니다"
                                },
                                fontSize = 16.sp,
                                color = Gray_01,
                                textAlign = TextAlign.Center
                            )
                            if (searchQuery.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "첫 아이디어를 등록해보세요!",
                                    fontSize = 14.sp,
                                    color = Light_Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // 바텀시트
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = White,
                dragHandle = null,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .padding(top = 16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        sortOptions.forEach { option ->
                            val isSelected = selectedSortOrder == option
                            SelectableSingleChip(
                                label = option,
                                selected = isSelected,
                                onClick = {
                                    if (!isSelected) {
                                        selectedSortOrder = option
                                        Log.d("HomeScreen", "정렬 변경: $option")
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Light_Gray, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        maxItemsInEachRow = 4,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { category ->
                            val isSelected = selectedCategories.contains(category)
                            SelectableMultiChip(
                                label = category,
                                selected = isSelected,
                                onClick = {
                                    selectedCategories = if (isSelected) {
                                        selectedCategories - category
                                    } else {
                                        selectedCategories + category
                                    }
                                    Log.d(
                                        "HomeScreen",
                                        "카테고리 토글: $category, 현재: $selectedCategories"
                                    )
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        FloatingAddButton(
            onClick = onNavigateToIdeaRegister,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    // 에러 로깅
    error?.let { errorMessage ->
        Log.e("HomeScreen", "❌ 에러 발생: $errorMessage")
    }
}

@Composable
fun FloatingAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    elevation: Dp = 8.dp
) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Main_Navy)
            .clickable(interactionSource = noRipple, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(com.crayon.wisl.R.drawable.ic_plus),
            contentDescription = "추가",
            tint = Color.White,
        )
    }
}

@Composable
private fun ChipPill(
    text: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    icon: Boolean = false
) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Main_Navy)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = White, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SelectedToken(text: String, onRemove: () -> Unit = {}, onClick: () -> Unit = {}) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Main_Navy)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text, color = White, style = MaterialTheme.typography.labelLarge)
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "삭제",
                tint = White,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(interactionSource = noRipple, indication = null) { onRemove() }
            )
        }
    }
}

@Composable
private fun SelectableSingleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) Main_Navy else Light_Gray
    val fg = if (selected) White else Dark_Navy_01
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SelectableMultiChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) Main_Navy else Light_Gray
    val fg = if (selected) White else Dark_Navy_01
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(interactionSource = noRipple, indication = null) { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PopularPostCard(
    post: Idea,
    onClick: (Int, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val fontScale = LocalDensity.current.fontScale
    val scrollContent = fontScale >= 1.2f
    Card(
        modifier = modifier
            .height(240.dp)
            .clickable { onClick(post.ideaId, post.title) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(White)
                        .border(1.dp, Main_Navy, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                        tint = Color.Unspecified,
                        contentDescription = "프로필 이미지",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = post.authorInfo.nickname,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01
                    )
                    Text(text = formatTimeAgo(post.createdAt), fontSize = 12.sp, color = Gray_01)
                }
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = if (scrollContent) Alignment.Top else Alignment.CenterVertically
            ) {
                val textAreaModifier = if (scrollContent) Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()) else Modifier.weight(1f)
                Column(modifier = textAreaModifier) {
                    Text(
                        text = post.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01,
                        maxLines = if (scrollContent) Int.MAX_VALUE else 1,
                        overflow = if (scrollContent) TextOverflow.Visible else TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = post.content,
                        fontSize = 14.sp,
                        color = Gray_01,
                        maxLines = if (scrollContent) Int.MAX_VALUE else 3,
                        overflow = if (scrollContent) TextOverflow.Visible else TextOverflow.Ellipsis
                    )
                }
                post.thumbnailUrl?.let {
                    Spacer(modifier = Modifier.width(8.dp))
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        modifier = Modifier
                            .width(80.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = Light_Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 댓글 아이콘과 개수
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_comment),
                        contentDescription = "댓글",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = (post.commentCount ?: 0).toString(),
                        fontSize = 14.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // 좋아요 아이콘과 개수
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                        contentDescription = "좋아요",
                        tint = Main_Navy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = post.likedCount.toString(),
                        fontSize = 14.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.Medium
                    )
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = post.category,
                        fontSize = 12.sp,
                        color = White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun IdeaPostCard(post: Idea, onClick: (Int, String) -> Unit = { _, _ -> }) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(post.ideaId, post.title) }
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(White)
                        .border(1.dp, Main_Navy, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                        tint = Color.Unspecified,
                        contentDescription = "프로필 이미지",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.authorInfo.nickname,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01
                    )
                    Text(text = formatTimeAgo(post.createdAt), fontSize = 14.sp, color = Gray_01)
                }
            }
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                contentPadding = PaddingValues(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = post.category,
                    fontSize = 12.sp,
                    color = White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = post.content, fontSize = 14.sp, color = Gray_01, maxLines = 2)
            }
            post.thumbnailUrl?.let { imageUrl ->
                Spacer(modifier = Modifier.width(12.dp))
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "게시글 이미지",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(com.crayon.wisl.R.drawable.ic_comment),
                contentDescription = "댓글",
                tint = Color.Unspecified,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = (post.commentCount ?: 0).toString(), fontSize = 13.sp, color = Dark_Navy_01)
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                contentDescription = "좋아요",
                tint = Main_Navy,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = post.likedCount.toString(), fontSize = 13.sp, color = Dark_Navy_01)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = Light_Gray)
    }
}