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
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Yellow
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02
import com.crayon.wisl.viewmodel.FundingCommentsState
import com.crayon.wisl.viewmodel.IdeaCommentsState
import com.crayon.wisl.viewmodel.MyCommentsViewModel
import com.crayon.wisl.viewmodel.PlanningCommentsState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyCommentsScreen(
    onNavigateToIdeaDetail: (String) -> Unit = {},
    viewModel: MyCommentsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("아이디어", "기획안", "펀딩")

    // 화면 진입 시 데이터 로드
    LaunchedEffect(Unit) {
        viewModel.loadIdeaComments()
        viewModel.loadPlanningComments()
        viewModel.loadFundingComments()
    }

    // ViewModel 상태
    val ideaCommentsState by viewModel.ideaCommentsState.collectAsState()
    val planningCommentsState by viewModel.planningCommentsState.collectAsState()
    val fundingCommentsState by viewModel.fundingCommentsState.collectAsState()

    // 샘플 데이터 - 댓글 작성한 아이디어
    val commentedIdeas = listOf(
        Post(1, "블루투스 샤워기 좀 누가 만들어주세요. 제발요", "1", "10", "카테고리", "2025.09.20"),
        Post(
            2,
            "블루투스 샤워기 좀 누가 만들어주세요.",
            "1",
            "10",
            "카테고리",
            "2025.09.20"
        ),
        Post(
            3,
            "뭐, 커피?",
            "999+",
            "999+",
            "카테고리",
            "2025.09.20",
            imageUrl = "https://picsum.photos/200"
        ),
        Post(4, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(5, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(
            6,
            "블루투스 샤워기 좀 누가 만들어주세요.",
            "1",
            "10",
            "카테고리",
            "2025.09.20",
            imageUrl = "https://picsum.photos/201"
        ),
        Post(7, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20")
    )

    // 댓글 작성한 기획안 샘플 데이터
    val commentedPlans = listOf(
        Plan(
            1, "블루투스 샤워기 좀 누가 만들어주세요.",
            "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가 해주세요..",
            "522", MatchingStatus.BEFORE, "2025.09.20", "카테고리"
        ),
        Plan(2, "블루투스 샤워기 좀 누가 만들어주세요.",
            "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가 해주세요..",
            "522", MatchingStatus.IN_PROGRESS, "2025.09.20", "카테고리"),
        Plan(3, "블루투스 샤워기 좀 누가 만들어주세요.",
            "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가 해주세요..",
            "522", MatchingStatus.COMPLETED, "2025.09.20", "카테고리"),
        Plan(4, "블루투스 샤워기 좀 누가 만들어주세요.",
            "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가 해주세요..",
            "522", MatchingStatus.IN_PROGRESS, "2025.09.20", "카테고리")
    )

    // 댓글 작성한 펀딩 샘플 데이터
    val commentedFundings = listOf(
        Funding(
            1,
            "한동근 티셔츠 판매합니다!!!",
            "카테고리",
            "10,000,000",
            "10,000,000",
            65,
            "44명 펀딩 중",
            "2025.09.20"
        ),
        Funding(
            2,
            "한동근 티셔츠 판매합니다!!!",
            "카테고리",
            "10,000,000",
            "10,000,000",
            65,
            "44명 펀딩 중",
            "2025.09.20",
            "https://picsum.photos/201"
        ),
        Funding(
            3,
            "한동근 티셔츠 판매합니다!!!",
            "카테고리",
            "10,000,000",
            "10,000,000",
            65,
            "44명 펀딩 중",
            "2025.09.20"
        ),
        Funding(
            4,
            "한동근 티셔츠 판매합니다!!!",
            "카테고리",
            "10,000,000",
            "10,000,000",
            65,
            "44명 펀딩 중",
            "2025.09.20",
            "https://picsum.photos/203"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // 탭 영역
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

        // 게시글 리스트
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                // ✅ 아이디어: ViewModel 데이터 사용
                0 -> when (val s = ideaCommentsState) {
                    is IdeaCommentsState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is IdeaCommentsState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is IdeaCommentsState.Success -> {
                        items(s.ideas) { idea ->
                            LikedIdeaItem(
                                idea = idea,
                                onClick = { onNavigateToIdeaDetail(idea.ideaId.toString()) }
                            )
                        }
                    }
                }
                // ✅ 기획안: ViewModel 데이터 사용
                1 -> when (val s = planningCommentsState) {
                    is PlanningCommentsState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is PlanningCommentsState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is PlanningCommentsState.Success -> {
                        items(s.plannings) { planning ->
                            CommentedPlanCardFromApi(
                                planning = planning,
                                onClick = { /* 기획안 상세로 이동 */ }
                            )
                        }
                    }
                }
                // ✅ 펀딩: ViewModel 데이터 사용
                2 -> when (val s = fundingCommentsState) {
                    is FundingCommentsState.Loading -> {
                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                    }
                    is FundingCommentsState.Error -> {
                        item {
                            Text(
                                text = s.message,
                                color = Red,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is FundingCommentsState.Success -> {
                        items(s.fundings) { funding ->
                            CommentedFundingCardFromApi(
                                funding = funding,
                                onClick = { /* 펀딩 상세로 이동 */ }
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
fun CommentedIdeaCard(
    post: Post,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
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
                modifier = Modifier.weight(1f)
            ) {
                // 제목 - 1줄로 제한
                Text(
                    text = post.content,
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 좋아요/댓글과 카테고리/날짜를 FlowRow로 배치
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

                    // 카테고리 & 날짜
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommentedPlanCardFromApi(
    planning: com.crayon.wisl.data.response.PlanningCommentHistoryResponse,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {

            // 상단: 카테고리와 매칭상태를 같은 줄에 배치
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = planning.displayCategory,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        color = White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = when (planning.status) {
                        "NOT_MATCHED" -> Light_Gray
                        "MATCHING" -> Yellow
                        "MATCHED" -> Main_Navy
                        else -> Light_Gray
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = planning.displayStatus,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        color = White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 제목: 2줄
            Text(
                text = planning.title,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 16.sp,
                color = Dark_Navy_01,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 내용: 1줄
            Text(
                text = planning.description,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 14.sp,
                color = Gray_01,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 하단 정보
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalArrangement = Arrangement.SpaceBetween,
                maxItemsInEachRow = 2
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
                        text = if (planning.status == "MATCHING")
                            "${planning.suggestNum}개 기업 제안 중" else "${planning.suggestNum}개 기업 제안",
                        fontSize = 12.sp,
                        color = Yellow_02,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = planning.displayDate,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommentedPlanCard(
    plan: Plan,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {

            // 상단: 카테고리와 매칭상태를 같은 줄에 배치
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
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

                Surface(
                    color = when (plan.matchingStatus) {
                        MatchingStatus.BEFORE -> Light_Gray
                        MatchingStatus.IN_PROGRESS -> Yellow
                        MatchingStatus.COMPLETED -> Main_Navy
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when (plan.matchingStatus) {
                            MatchingStatus.BEFORE -> "매칭전"
                            MatchingStatus.IN_PROGRESS -> "매칭중"
                            MatchingStatus.COMPLETED -> "매칭완료"
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        color = White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 제목: 2줄
            Text(
                text = plan.title,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 16.sp,
                color = Dark_Navy_01,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 내용: 1줄
            Text(
                text = plan.content,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 14.sp,
                color = Gray_01,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 하단 정보
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalArrangement = Arrangement.SpaceBetween,
                maxItemsInEachRow = 2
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
                        text = if (plan.matchingStatus == MatchingStatus.IN_PROGRESS)
                            "${plan.likes}개 기업 제안 중" else "${plan.likes}개 기업 제안",
                        fontSize = 12.sp,
                        color = Yellow_02,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = plan.date,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommentedFundingCardFromApi(
    funding: com.crayon.wisl.data.response.FundingCommentHistoryResponse,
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

                    // 제목
                    Text(
                        text = funding.title,
                        fontSize = 16.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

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
fun CommentedFundingCard(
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

                    // 제목
                    Text(
                        text = funding.title,
                        fontSize = 16.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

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