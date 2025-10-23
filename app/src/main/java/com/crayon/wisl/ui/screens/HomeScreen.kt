package com.crayon.wisl.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToIdeaRegister: () -> Unit,
    onNavigateToIdeaDetail: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedSortOrder by remember { mutableStateOf<String?>("최신순") }
    var selectedCategories by remember { mutableStateOf(setOf<String>()) }

    val searchQuery by viewModel.searchQuery.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearSearchQuery()
        }
    }

    val sortOptions = listOf("최신순", "인기순")
    val categories = listOf(
        "애플리케이션", "도서", "웹툰·만화", "디자인·문구", "캐릭터·굿즈", "홈·리빙"
    )

    val popularPosts = remember {
        listOf(
            PopularPost(
                1, "한동근", "2시간 전", "아 헬스하고싶다..",
                "이것은 인기글 내용 미리보기입니다.실제로는 더 긴 내용이 들어갑니다.",
                "홈 · 리빙", 142, 5
            ),
            PopularPost(
                2, "송진", "3시간 전", "아 맥날먹고싶다..",
                "맥날먹고싶다 배고프다..", "홈 · 리빙", null, 14,
                "https://i.pravatar.cc/150?img=1"
            ),
            PopularPost(
                3, "김철수", "5시간 전", "오늘 날씨 좋네요",
                "산책하기 딱 좋은 날씨입니다", "홈 · 리빙", 95, null
            )
        )
    }

    val allIdeaPosts = remember {
        listOf(
            IdeaPost(
                1, "김싸피", "1시간 전", "독서 SNS 앱 아이디어",
                "책을 읽으면서 감명 깊은 구절을 공유하고, 같은 책을 읽는 사람들과 소통할 수 있는 플랫폼",
                "https://picsum.photos/400/300?random=1", 142, 5, "애플리케이션"
            ),
            IdeaPost(
                2, "최싸피", "2시간 전", "운동 루틴 추천 앱",
                "사용자의 체력 수준과 목표에 맞춰 개인화된 운동 루틴을 추천해주는 앱",
                null, 89, null, "애플리케이션"
            ),
            IdeaPost(
                3, "박싸피", "3시간 전", "인터랙티브 동화책",
                "아이들이 선택에 따라 이야기가 달라지는 참여형 동화책 시리즈",
                "https://picsum.photos/400/300?random=2", null, 8, "도서"
            ),
            IdeaPost(
                4, "이싸피", "4시간 전", "자기계발 단편집",
                "바쁜 현대인을 위한 10분 안에 읽을 수 있는 자기계발 컨텐츠 모음집",
                null, null, 15, "도서"
            ),
            IdeaPost(
                5, "정싸피", "5시간 전", "반려동물 웹툰",
                "반려동물과 함께하는 일상을 유머러스하게 그린 힐링 웹툰",
                "https://picsum.photos/400/300?random=3", 123, 22, "웹툰·만화"
            ),
            IdeaPost(
                6, "한싸피", "6시간 전", "SF 판타지 웹툰",
                "미래 세계를 배경으로 한 모험과 성장 이야기",
                null, 178, 31, "웹툰·만화"
            ),
            IdeaPost(
                7, "송싸피", "7시간 전", "감성 다이어리 패키지",
                "매일의 감정을 기록할 수 있는 스티커와 펜이 포함된 다이어리 세트",
                "https://picsum.photos/400/300?random=4", null, null, "디자인·문구"
            ),
            IdeaPost(
                8, "윤싸피", "8시간 전", "친환경 필기구 세트",
                "재활용 소재로 만든 세련된 디자인의 펜과 노트 세트",
                null, 72, null, "디자인·문구"
            ),
            IdeaPost(
                9, "장싸피", "9시간 전", "캐릭터 키링 컬렉션",
                "귀여운 동물 캐릭터를 테마로 한 키링과 파우치 시리즈",
                "https://picsum.photos/400/300?random=5", 156, 18, "캐릭터·굿즈"
            ),
            IdeaPost(
                10, "임싸피", "10시간 전", "레트로 감성 굿즈",
                "90년대 향수를 자극하는 빈티지 스타일의 캐릭터 상품",
                null, null, 25, "캐릭터·굿즈"
            ),
            IdeaPost(
                11, "오싸피", "11시간 전", "모듈형 수납 시스템",
                "공간에 맞춰 자유롭게 조합 가능한 미니멀 디자인 수납함",
                "https://picsum.photos/400/300?random=6", null, 14, "홈·리빙"
            ),
            IdeaPost(
                12, "강싸피", "12시간 전", "스마트 식물 화분",
                "자동 급수 기능과 성장 상태를 알려주는 IoT 화분",
                null, null, null, "홈·리빙"
            )
        )
    }

    val filteredIdeaPosts = remember(selectedSortOrder, selectedCategories, searchQuery) {
        var filtered = allIdeaPosts

        if (!searchQuery.isNullOrEmpty()) {
            filtered = filtered.filter { post ->
                post.title.contains(searchQuery!!, ignoreCase = true) ||
                        post.content.contains(searchQuery!!, ignoreCase = true)
            }
        }

        if (selectedCategories.isNotEmpty()) {
            filtered = filtered.filter { it.category in selectedCategories }
        }

        when (selectedSortOrder) {
            "최신순" -> filtered
            "인기순" -> filtered.sortedByDescending { (it.likes ?: 0) + (it.comments ?: 0) * 2 }
            else -> filtered
        }
    }

    var currentPage by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (searchQuery.isNullOrEmpty()) {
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
                        Text(
                            text = "인기글",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Dark_Navy_01
                        )
                    }
                }

                item {
                    val lazyListState = rememberLazyListState()

                    LaunchedEffect(lazyListState.firstVisibleItemIndex, lazyListState.firstVisibleItemScrollOffset) {
                        val info = lazyListState.layoutInfo
                        val viewportWidth = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
                        val offset = lazyListState.firstVisibleItemScrollOffset.toFloat()
                        val visibleIndex = lazyListState.firstVisibleItemIndex
                        currentPage = if (offset > viewportWidth / 2f) {
                            (visibleIndex + 1).coerceAtMost(popularPosts.size - 1)
                        } else {
                            visibleIndex
                        }
                    }

                    LazyRow(
                        state = lazyListState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(popularPosts) { post ->
                            PopularPostCard(
                                post,
                                onClick = { title -> onNavigateToIdeaDetail(title) },
                                modifier = Modifier.fillParentMaxWidth()
                            )
                        }
                    }
                }

                item {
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
                                    .background(if (index == currentPage) Main_Navy else Light_Gray)
                            )
                            if (index < popularPosts.size - 1) {
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                }
            }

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


                                // 검색어 칩 표시 - ViewModel 사용
                                if (!searchQuery.isNullOrEmpty()) {
                                    SelectedToken(
                                        text = searchQuery!!,
                                        onRemove = { viewModel.clearSearchQuery() }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                selectedCategories.forEach { category ->
                                    SelectedToken(
                                        text = category,
                                        onRemove = {
                                            selectedCategories = selectedCategories - category
                                        }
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

            items(filteredIdeaPosts) { post ->
                IdeaPostCard(
                    post,
                    onClick = { title -> onNavigateToIdeaDetail(title) }
                )
            }

            if (filteredIdeaPosts.isEmpty() && !searchQuery.isNullOrEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "검색 결과가 없습니다",
                            fontSize = 16.sp,
                            color = Gray_01
                        )
                    }
                }
            }
        }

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
                                        selectedSortOrder = option   // 다른 항목만 선택 전환
                                    }
                                    // 이미 선택된 항목을 눌렀다면 아무 것도 하지 않음 → 해제 불가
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
                .padding(16.dp)  // 화면 여백
        )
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
            modifier = Modifier.size(28.dp) // 기존 헤더 버튼과 같은 아이콘 크기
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
private fun SelectedToken(text: String, onRemove: () -> Unit = {}) {
    val noRipple = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Main_Navy)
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

@Composable
fun PopularPostCard(
    post: PopularPost,
    onClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val fontScale = LocalDensity.current.fontScale
    val scrollContent = fontScale >= 1.2f  // 글씨 크게 설정 시 스크롤로 전환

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 프로필 영역 그대로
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
                        text = post.author,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01
                    )
                    Text(text = post.timeAgo, fontSize = 12.sp, color = Gray_01)
                }
            }

            // ↓ 글 영역 (제목+본문)과 썸네일
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = if (scrollContent) Alignment.Top else Alignment.CenterVertically
            ) {
                val textAreaModifier =
                    if (scrollContent) Modifier
                        .weight(1f)
                        .fillMaxHeight()                    // Row 높이만큼 채우고
                        .verticalScroll(rememberScrollState()) // 내부 스크롤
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

                post.imageUrl?.let {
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

            // 하단 행(좋아요/댓글/버튼)은 그대로
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (post.likes != null || post.comments != null) {
                    Row {
                        post.likes?.let { likes ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                                    contentDescription = "좋아요",
                                    tint = Main_Navy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = likes.toString(),
                                    fontSize = 14.sp,
                                    color = Dark_Navy_01,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        if (post.likes != null && post.comments != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        post.comments?.let { comments ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(com.crayon.wisl.R.drawable.ic_comment),
                                    contentDescription = "댓글",
                                    tint = Main_Navy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = comments.toString(),
                                    fontSize = 14.sp,
                                    color = Dark_Navy_01,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = { /* 홈·리뷰 */ },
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


@Composable
fun IdeaPostCard(
    post: IdeaPost,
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
                        text = post.author,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01
                    )
                    Text(text = post.timeAgo, fontSize = 14.sp, color = Gray_01)
                }
            }

            Button(
                onClick = { /* 카테고리 */ },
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = post.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark_Navy_01
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = post.content,
                    fontSize = 14.sp,
                    color = Gray_01,
                    maxLines = 2
                )
            }

            post.imageUrl?.let { imageUrl ->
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

        if (post.likes != null || post.comments != null) {
            Row {
                post.likes?.let { likes ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Main_Navy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = likes.toString(), fontSize = 13.sp, color = Dark_Navy_01)
                    }
                }

                if (post.likes != null && post.comments != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                }

                post.comments?.let { comments ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_comment),
                            contentDescription = "댓글",
                            tint = Main_Navy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = comments.toString(), fontSize = 13.sp, color = Dark_Navy_01)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Light_Gray
        )
    }
}