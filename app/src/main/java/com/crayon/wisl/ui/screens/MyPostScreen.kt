package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.crayon.wisl.data.response.Funding
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.data.response.Post
import com.crayon.wisl.data.response.Proposal
import com.crayon.wisl.data.response.ProposalState
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Light_Gray_02
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Navy_02
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow
import com.crayon.wisl.ui.theme.Yellow_02
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.viewmodel.MyPostViewModel
import com.crayon.wisl.viewmodel.PlanListState
import androidx.compose.foundation.layout.FlowRow
import com.crayon.wisl.viewmodel.ProposalsState
import com.crayon.wisl.viewmodel.FundingsState
import com.crayon.wisl.viewmodel.IdeasState

@Composable
fun MyPostScreen(
    onNavigateToIdeaDetail: (Int, String) -> Unit = { _, _ -> },
    viewModel: MyPostViewModel = hiltViewModel(),
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("아이디어", "기획안", "제안서", "펀딩")

    // 화면 최초 진입 시 아이디어/기획안/제안서/펀딩 목록 로드
    LaunchedEffect(Unit) {
        viewModel.loadMyIdeas()
        viewModel.loadPlanList()
        viewModel.loadProposals()
        viewModel.loadFundingHistory()
    }

    // 샘플 데이터 (아이디어/제안서/펀딩은 기존 그대로)
    val posts = listOf(
        Post(1, "블루투스 샤워기 좀 누가 만들어주세요. 제발요", "1", "10", "카테고리", "2025.09.20"),
        Post(2, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(3, "뭐, 커피?", "999+", "999+", "카테고리", "2025.09.20", imageUrl = "https://picsum.photos/200"),
        Post(4, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(5, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20"),
        Post(6, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20", imageUrl = "https://picsum.photos/201"),
        Post(7, "블루투스 샤워기 좀 누가 만들어주세요.", "1", "10", "카테고리", "2025.09.20")
    )

    val proposals = listOf(
        Proposal(1, "카테고리", "저희 팀 능력자들 모였어요! 한 달만에 개발 가능 -", "블루투스 샤워기 좀 누가 만들어주세요.", "522", ProposalState.WAITING, "2025.09.20", "최윤수"),
        Proposal(2, "카테고리", "저희 팀 능력자들 모였어요! 한 달만에 개발 가능 -", "블루투스 샤워기 좀 누가 만들어주세요.", "522", ProposalState.ACCEPTED, "2025.09.20", "최윤수"),
        Proposal(3, "카테고리", "저희 팀 능력자들 모였어요! 한 달만에 개발 가능 -", "블루투스 샤워기 좀 누가 만들어주세요.", "522", ProposalState.REJECTED, "2025.09.20", "최윤수"),
        Proposal(4, "카테고리", "저희 팀 능력자들 모였어요! 한 달만에 개발 가능 -", "블루투스 샤워기 좀 누가 만들어주세요.", "522", ProposalState.WAITING, "2025.09.20", "최윤수")
    )

    val fundings = listOf(
        Funding(1, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20"),
        Funding(2, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20", "https://picsum.photos/201"),
        Funding(3, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20"),
        Funding(4, "한동근 티셔츠 판매합니다!!!", "카테고리", "10,000,000", "10,000,000", 65, "44명 펀딩 중", "2025.09.20", "https://picsum.photos/203")
    )

    val ideasState by viewModel.ideasState.collectAsState()
    val planListState by viewModel.planListState.collectAsState()
    val proposalsState by viewModel.proposalsState.collectAsState()
    val fundingsState by viewModel.fundingsState.collectAsState()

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

        // 리스트
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                // 아이디어: API 사용
                0 -> {
                    when (val s = ideasState) {
                        is IdeasState.Loading -> {
                            item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                        }
                        is IdeasState.Error -> {
                            item {
                                Text(
                                    text = s.message,
                                    color = Red,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is IdeasState.Success -> {
                            items(s.items) { idea ->
                                IdeaPostItem(
                                    idea = idea,
                                    onClick = { id, title -> onNavigateToIdeaDetail(id, title) }
                                )
                            }
                        }
                    }
                }

                // ✅ 기획안: ViewModel의 planListState 사용
                1 -> {
                    when (val state = planListState) {
                        is PlanListState.Loading -> {
                            item {
                                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                            }
                        }
                        is PlanListState.Error -> {
                            item {
                                Text(
                                    text = state.message,
                                    color = Red,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is PlanListState.Success -> {
                            items(state.plans) { plan ->
                                PlanPostItem(
                                    plan = plan,
                                    onClick = { /* 기획안 상세로 이동 */ }
                                )
                            }
                        }
                    }
                }

                // 제안서: 샘플 사용
                2 -> {
                    when (val s = proposalsState) {
                        is ProposalsState.Loading -> {
                            item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                        }
                        is ProposalsState.Error -> {
                            item {
                                Text(
                                    text = s.message,
                                    color = Red,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is ProposalsState.Success -> {
                            items(s.items) { item ->
                                ProposalPostItem( // 아래 새 시그니처
                                    data = item,
                                    onClick = { /* 제안서 상세 이동 */ }
                                )
                            }
                        }
                    }
                }

                // 펀딩: API 사용
                3 -> {
                    when (val s = fundingsState) {
                        is FundingsState.Loading -> {
                            item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                        }
                        is FundingsState.Error -> {
                            item {
                                Text(
                                    text = s.message,
                                    color = Red,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is FundingsState.Success -> {
                            items(s.items) { item ->
                                FundingHistoryItem(
                                    funding = item,
                                    onClick = { /* 펀딩 상세로 이동 */ }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdeaPostItem(
    idea: com.crayon.wisl.data.response.Idea,
    onClick: (Int, String) -> Unit = { _, _ -> }
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick(idea.ideaId, idea.title) },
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = idea.title,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.Center,
                    maxItemsInEachRow = 2
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                contentDescription = "좋아요",
                                tint = Yellow_02,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = idea.displayLikes,
                                fontSize = 12.sp,
                                color = Yellow_02,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = com.crayon.wisl.R.drawable.ic_post_comment),
                                contentDescription = "댓글",
                                tint = Yellow_02,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = idea.displayComments,
                                fontSize = 12.sp,
                                color = Yellow_02,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostItem(
    post: Post,
    onClick: (Int, String) -> Unit = {_, _ ->}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable{onClick(post.id, post.content)},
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.content,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 16.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.Center,
                    maxItemsInEachRow = 2
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                contentDescription = "좋아요",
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = com.crayon.wisl.R.drawable.ic_post_comment),
                                contentDescription = "댓글",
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

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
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
fun PlanPostItem(
    plan: PlanListResponse,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {

            // 상단: 카테고리 & 매칭상태
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = plan.displayCategory,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        color = White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val statusColor = when (plan.status) {
                    "NOT_MATCHED" -> Light_Gray
                    "IN_PROGRESS" -> Yellow
                    "MATCHED" -> Main_Navy
                    else -> Light_Gray
                }

                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = plan.displayStatus, // "매칭 전"/"진행 중"/"완료"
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

            // 내용: 1줄 (description 사용)
            Text(
                text = plan.description,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 14.sp,
                color = Gray_01,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 하단 정보: 제안 수 + 날짜
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalArrangement = Arrangement.SpaceBetween,
                maxItemsInEachRow = 2
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                        contentDescription = "제안 수",
                        tint = Yellow_02,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (plan.status == "IN_PROGRESS")
                            "${plan.suggestNum}개 기업 제안 중" else "${plan.suggestNum}개 기업 제안",
                        fontSize = 12.sp,
                        color = Yellow_02,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = plan.displayDate, // "YYYY.MM.DD"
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
fun ProposalPostItem(
    data: com.crayon.wisl.data.response.ProposalHistoryResponse,
    onClick: () -> Unit = {}
) {
    val planning = data.planning
    val proposal = data.proposal

    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

            // 상단: 카테고리 + 상태 + 날짜
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = Main_Navy, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = planning.displayCategory,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            color = White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val statusColor = when (proposal.status) {
                        "WAITING" -> Light_Gray
                        "ACCEPTED" -> Yellow
                        "REJECTED" -> Red
                        else -> Light_Gray
                    }
                    Surface(color = statusColor, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = proposal.displayStatusKo, // "응답 대기 중"/"수락"/"거절"
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            color = if (proposal.status == "WAITING") Dark_Navy_01 else White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = proposal.displayDate,
                    fontSize = 12.sp,
                    color = Gray_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 제안서 제목
            Text(
                text = proposal.title,
                fontSize = 16.sp,
                color = Dark_Navy_01,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 기획안 박스 (기획안 제목/제안 수/기획자)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Light_Gray_02,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = planning.title,
                        fontSize = 14.sp,
                        color = Dark_Navy_01,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = com.crayon.wisl.R.drawable.ic_heart_filled),
                                contentDescription = "제안 수",
                                tint = Navy_02,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${planning.suggestNum}개 기업 제안",
                                fontSize = 12.sp,
                                color = Navy_02,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = planning.plannerName, // 기획자 이름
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
fun FundingHistoryItem(
    funding: com.crayon.wisl.data.response.FundingHistoryResponse,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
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

                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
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

                    Text(
                        text = funding.title,
                        fontSize = 16.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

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
                            text = funding.displaySupportCount,
                            fontSize = 12.sp,
                            color = Yellow_02,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.Center,
                maxItemsInEachRow = 2
            ) {
                Text(
                    text = "${funding.displayAmount}원",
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
fun FundingPostItem(
    funding: Funding,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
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

                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                        maxItemsInEachRow = 2
                    ) {
                        Surface(color = Main_Navy, shape = RoundedCornerShape(16.dp)) {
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

                    Text(
                        text = funding.title,
                        fontSize = 16.sp,
                        color = Dark_Navy_01,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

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
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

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
