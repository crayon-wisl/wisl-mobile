package com.crayon.wisl.ui.screens

import android.os.Build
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crayon.wisl.data.response.IdeaPost
import com.crayon.wisl.data.response.PopularPost
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.HomeViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crayon.wisl.data.response.Idea
import com.crayon.wisl.util.formatTimeAgo
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToIdeaRegister: () -> Unit,
    onNavigateToIdeaDetail: (String) -> Unit // 기존 시그니처 유지
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedSortOrder by remember { mutableStateOf<String?>("최신순") }
    var selectedCategories by remember { mutableStateOf(setOf<String>()) }

    val ideas by viewModel.ideas.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val hasNext by viewModel.hasNext.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    DisposableEffect(Unit) { onDispose { viewModel.clearSearchQuery() } }

    val sortOptions = listOf("최신순", "인기순")
    val categories = listOf("애플리케이션", "도서", "웹툰·만화", "디자인·문구", "캐릭터·굿즈", "홈·리빙")

    // 정렬/검색/카테고리 필터를 실제 데이터에 반영
    val filteredIdeaPosts by remember(ideas, selectedSortOrder, selectedCategories, searchQuery) {
        mutableStateOf(
            ideas
                .asSequence()
                .filter { idea ->
                    val q = searchQuery
                    if (q.isNullOrBlank()) true
                    else idea.title.contains(q, true) || idea.content.contains(q, true)
                }
                .filter { idea -> selectedCategories.isEmpty() || idea.category in selectedCategories }
                .let { seq ->
                    when (selectedSortOrder) {
                        "인기순" -> seq.sortedByDescending { it.likeCount }
                        else -> seq.sortedByDescending { it.createdAt } // 최신순(서버가 ISO라면 문자열 비교로도 최신 우선 가능)
                    }
                }
                .toList()
        )
    }

    // "인기글" 슬라이더용 - 좋아요 상위 5개
    val popularPosts by remember(ideas) {
        mutableStateOf(ideas.sortedByDescending { it.likeCount }.take(5))
    }

    val listState = rememberLazyListState()

    // 무한스크롤 트리거
    val scope = rememberCoroutineScope()
    LaunchedEffect(listState, hasNext, isLoading, filteredIdeaPosts) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to listState.layoutInfo.totalItemsCount
        }
            .map { (last, total) -> total > 0 && last >= total - 3 } // 끝에서 3개 남았을 때
            .distinctUntilChanged()
            .filter { it } // true일 때만
            .collectLatest {
                if (!isLoading && hasNext) {
                    viewModel.loadMoreIdeas()
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState
        ) {
            // 인기글 (검색 중일 때는 숨김)
            if (searchQuery.isNullOrEmpty() && popularPosts.isNotEmpty()) {
                item {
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
                        Text("인기글", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
                    }
                }

                item {
                    val pagerState = rememberPagerState(pageCount = { popularPosts.size })
                    Column {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            pageSpacing = 16.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            PopularPostCard(
                                post = popularPosts[page],
                                onClick = { title -> onNavigateToIdeaDetail(title) }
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
                                if (index < popularPosts.size - 1) Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                }
            }

            // 헤더(필터/칩)
            stickyHeader {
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
                                        onRemove = { selectedCategories = selectedCategories - category },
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

            // 실제 아이디어 카드 목록
            itemsIndexed(
                items = filteredIdeaPosts,
                key = { _, item -> item.ideasId }
            ) { index, post ->
                IdeaPostCard(
                    post = post,
                    onClick = { title -> onNavigateToIdeaDetail(title) }
                )
            }

            // 검색 결과 없음
            if (filteredIdeaPosts.isEmpty() && !searchQuery.isNullOrEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("검색 결과가 없습니다", fontSize = 16.sp, color = Gray_01)
                    }
                }
            }

            // 하단 로딩 인디케이터 (페이징)
            if (isLoading && filteredIdeaPosts.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        // 필터 바텀시트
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
                                    if (!isSelected) selectedSortOrder = option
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

    // 에러 토스트/스낵바 등 필요하면 여기서 처리 가능
    error?.let {
        // Snackbar 등으로 노출하고 싶다면 Scaffold로 감싼 뒤 사용
        // 또는 viewModel.clearError() 호출 포인트 추가
    }
}


@Composable
fun FloatingAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,       // 필요하면 48~60 사이로 조절
    elevation: Dp = 8.dp    // 동일한 느낌의 그림자
) {
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Main_Navy)
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) { onClick() },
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
    val bg = Main_Navy
    val fg = White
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
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text, color = fg, style = MaterialTheme.typography.labelLarge)
//            if (icon) {
//                Icon(
//                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_filter),
//                    contentDescription = "필터",
//                    tint = fg,
//                    modifier = Modifier.size(14.dp)
//                )
//            }
        }
    }
}

@Composable
private fun SelectedToken(
    text: String,
    onRemove: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Main_Navy)
            .clickable(
                interactionSource = noRipple,
                indication = null
            ) { onClick() }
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
                    .clickable(
                        interactionSource = noRipple,
                        indication = null
                    ) { onRemove() }
            )
        }
    }
}

@Composable
private fun SelectableSingleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Main_Navy else Light_Gray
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
private fun SelectableMultiChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Main_Navy else Light_Gray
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
    onClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val fontScale = LocalDensity.current.fontScale
    val scrollContent = fontScale >= 1.2f

    Card(
        modifier = modifier
            .height(240.dp)
            .clickable { onClick(post.title) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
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
                val textAreaModifier =
                    if (scrollContent) Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())
                    else Modifier.weight(1f)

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
            HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = Light_Gray)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Main_Navy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = post.likeCount.toString(),
                            fontSize = 14.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Button(
                    onClick = { /* 카테고리 */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(text = post.category, fontSize = 12.sp, color = White, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun IdeaPostCard(
    post: Idea,
    onClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(post.title) }
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top
            ) {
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
                onClick = { /* 카테고리 */ },
                colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                contentPadding = PaddingValues(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(text = post.category, fontSize = 12.sp, color = White, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = post.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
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
                painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                contentDescription = "좋아요",
                tint = Main_Navy,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = post.likeCount.toString(), fontSize = 13.sp, color = Dark_Navy_01)

            if (post.imageCount > 0) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                    contentDescription = "이미지 개수",
                    tint = Main_Navy,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = post.imageCount.toString(), fontSize = 13.sp, color = Dark_Navy_01)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = Light_Gray)
    }
}
