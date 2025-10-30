package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.crayon.wisl.data.dummy.MatchingStatus
import com.crayon.wisl.data.dummy.Plan
import com.crayon.wisl.data.response.Funding
import com.crayon.wisl.data.response.Post
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02
import com.crayon.wisl.viewmodel.LikedFundingsState
import com.crayon.wisl.viewmodel.LikedIdeasState
import com.crayon.wisl.viewmodel.LikedPlanListState
import com.crayon.wisl.viewmodel.MyLikesViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyLikesScreen(
    onNavigateToIdeaDetail: (String) -> Unit = {},
    viewModel: MyLikesViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("아이디어", "기획안", "펀딩")

    // 화면 진입 시 좋아요 데이터 로드
    LaunchedEffect(Unit) {
        viewModel.loadLikedPlans()
        viewModel.loadLikedIdeas()
        viewModel.loadLikedFundings()
    }

    // ViewModel 상태
    val likedPlanState by viewModel.state.collectAsState()
    val likedIdeasState by viewModel.ideasState.collectAsState()
    val likedFundingsState by viewModel.fundingsState.collectAsState()

    // 샘플(아이디어/펀딩) — 기존 유지
    val posts = listOf(
        Post(1, "블루투스 샤워기 좀 누가 만들어주세요. 제발요", "1", "10", "카테고리", "2025.09.20"),
        Post(2, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(3, "뭐, 커피?", "999+", "999+", "카테고리", "2025.09.20", imageUrl = "https://picsum.photos/200"),
        Post(4, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(5, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(6, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20", imageUrl = "https://picsum.photos/201"),
        Post(7, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20")
    )

    val fundings = listOf(
        Funding(1, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20"),
        Funding(2, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20", "https://picsum.photos/201"),
        Funding(3, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20"),
        Funding(4, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20", "https://picsum.photos/203")
    )

    Column(
        modifier = Modifier.fillMaxSize().background(White)
    ) {
        // 탭
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.fillMaxWidth(),
            containerColor = White,
            edgePadding = 16.dp,
            indicator = {},
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Surface(
                        color = if (selectedTab == index) Main_Navy else White,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            color = if (selectedTab == index) White else Main_Navy,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 리스트
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                // ✅ 아이디어: ViewModel 데이터 사용
                0 -> when (val s = likedIdeasState) {
                    is LikedIdeasState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is LikedIdeasState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is LikedIdeasState.Success -> {
                        items(s.ideas) { idea ->
                            LikedIdeaItem(
                                idea = idea,
                                onClick = { onNavigateToIdeaDetail(idea.ideaId.toString()) }
                            )
                        }
                    }
                }

                // ✅ 기획안: ViewModel 데이터 사용
                1 -> when (val s = likedPlanState) {
                    is LikedPlanListState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is LikedPlanListState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is LikedPlanListState.Success -> {
                        items(s.plans) { plan ->
                            LikedPlanItem(
                                plan = plan, // PlanLikeResponse
                                onClick = { /* 상세로 이동 */ }
                            )
                        }
                    }
                }

                // ✅ 펀딩: ViewModel 데이터 사용
                2 -> when (val s = likedFundingsState) {
                    is LikedFundingsState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is LikedFundingsState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is LikedFundingsState.Success -> {
                        items(s.fundings) { funding ->
                            LikedFundingItemFromApi(
                                funding = funding,
                                onClick = { /* 상세로 이동 */ }
                            )
                        }
                    }
                }

                else -> {
                    // 기타 탭
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LikedIdeaItem(
    idea: com.crayon.wisl.data.response.LikedIdeaItem,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 썸네일 이미지
                AsyncImage(
                    model = idea.thumbnailUrl,
                    contentDescription = "아이디어 이미지",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 내용 영역
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // 제목 + 하트
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = idea.title,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Yellow_02,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 좋아요/댓글과 카테고리/날짜
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        // 좋아요 & 댓글
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                    contentDescription = "좋아요",
                                    tint = Yellow_02,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = idea.likedCount.toString(),
                                    fontSize = 12.sp,
                                    color = Yellow_02,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_post_comment),
                                    contentDescription = "댓글",
                                    tint = Yellow_02,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = idea.commentCount.toString(),
                                    fontSize = 12.sp,
                                    color = Yellow_02,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // 카테고리와 날짜
                        FlowRow(
                            verticalArrangement = Arrangement.Center,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            maxItemsInEachRow = 2
                        ) {
                            Surface(
                                color = Main_Navy,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = idea.displayCategory,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = idea.displayDate,
                                fontSize = 12.sp,
                                color = Gray_01,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LikedPostItem(
    post: Post,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 아이콘 영역
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = "게시글 이미지",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 내용 영역
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    // 제목 - 1줄로 제한
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = post.content,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f) // 남은 공간만 사용하도록 제한
                        )

                        Spacer(modifier = Modifier.width(6.dp)) // 텍스트와 하트 사이 간격

                        // 오른쪽 위 하트 아이콘
                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Yellow_02,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 좋아요/댓글과 카테고리/날짜를 같은 Row에 배치
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        // 좋아요 & 댓글
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                    contentDescription = "좋아요 아이콘",
                                    tint = Yellow_02,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = post.likes,
                                    fontSize = 12.sp,
                                    color = Yellow_02,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_post_comment),
                                    contentDescription = "댓글 아이콘",
                                    tint = Yellow_02,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = post.comments,
                                    fontSize = 12.sp,
                                    color = Yellow_02,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 카테고리와 날짜
                        FlowRow(
                            verticalArrangement = Arrangement.Center,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            maxItemsInEachRow = 2
                        ) {
                            Surface(
                                color = Main_Navy,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = post.category,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = post.date,
                                fontSize = 12.sp,
                                color = Gray_01,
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LikedPlanItem(
    plan: com.crayon.wisl.data.response.PlanLikeResponse,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

            // 제목 + 하트
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = plan.title,
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                    contentDescription = "좋아요",
                    tint = Yellow_02,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 내용(1줄)
            Text(
                text = plan.content,
                fontSize = 12.sp,
                color = Gray_01,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 하단: 제안수 + 날짜/카테고리
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                // 제안 수
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                        contentDescription = "제안 수",
                        tint = Yellow_02,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${plan.proposalNum}개 기업 제안",
                        fontSize = 12.sp,
                        color = Yellow_02,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.Center,
                    maxItemsInEachRow = 2
                ) {
                    Text(
                        text = plan.displayDate, // "YYYY.MM.DD"
                        fontSize = 12.sp,
                        color = Gray_01,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(color = Main_Navy, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = plan.category,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            color = White,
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


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LikedFundingItemFromApi(
    funding: com.crayon.wisl.data.response.LikedFundingResponse,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // 왼쪽: 이미지
                AsyncImage(
                    model = funding.thumbnailImage,
                    contentDescription = "펀딩 이미지",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 오른쪽: 정보 영역
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // 상단: 카테고리와 날짜
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(
                            color = Main_Navy,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = funding.displayCategory,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = funding.displayDate,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 제목과 하트 아이콘
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = funding.title,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Yellow_02,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 참여자 수
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "참여자",
                            tint = Yellow_02,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${funding.supportCount}명 펀딩 중",
                            fontSize = 12.sp,
                            color = Yellow_02,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 펀딩 금액과 달성률 (전체 너비)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Text(
                    text = funding.formattedAmount,
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${funding.targetPercent}%",
                    fontSize = 16.sp,
                    color = Red,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 프로그레스 바
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Light_Gray_03)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(funding.targetPercent / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Red)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LikedFundingItem(
    funding: Funding,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // 왼쪽: 이미지
                AsyncImage(
                    model = funding.imageUrl,
                    contentDescription = "펀딩 이미지",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile),
                    error = painterResource(id = com.crayon.wisl.R.drawable.ic_default_profile)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 오른쪽: 정보 영역
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // 상단: 카테고리와 날짜
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(
                            color = Main_Navy,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = funding.category,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = funding.date,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 제목과 하트 아이콘
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = funding.title,
                            fontSize = 16.sp,
                            color = Dark_Navy_01,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "좋아요",
                            tint = Yellow_02,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 참여자 수
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                            contentDescription = "참여자",
                            tint = Yellow_02,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = funding.supporterCount,
                            fontSize = 12.sp,
                            color = Yellow_02,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 펀딩 금액과 달성률 (전체 너비)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Text(
                    text = "${funding.currentAmount}원",
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${funding.percentage}%",
                    fontSize = 16.sp,
                    color = Red,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 프로그레스 바
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Light_Gray_03)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(funding.percentage / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Red)
                )
            }
        }
    }
}