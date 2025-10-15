package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crayon.wisl.entity.response.IdeaPost
import com.crayon.wisl.entity.response.PopularPost
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
fun HomeScreen() {
    // 샘플 데이터
    val popularPosts = remember {
        listOf(
            PopularPost(
                1,
                "한동근",
                "2시간 전",
                "아 헬스하고싶다..",
                "이것은 인기글 내용 미리보기입니다.실제로는 더 긴 내용이 들어갑니다.",
                "홈 · 리빙",
                142,
                5
            ),
            PopularPost(
                2,
                "송진",
                "3시간 전",
                "아 맥날먹고싶다..",
                "맥날먹고싶다 배고프다..",
                "홈 · 리빙",
                null,
                14,
                "https://i.pravatar.cc/150?img=1"
            ),
            PopularPost(
                3,
                "김철수",
                "5시간 전",
                "오늘 날씨 좋네요",
                "산책하기 딱 좋은 날씨입니다",
                "홈 · 리빙",
                95,
                null,
            )
        )
    }

    val ideaPosts = remember {
        listOf(
            // 모든 데이터 있는 경우
            IdeaPost(
                1,
                "김싸피",
                "1시간 전",
                "새로운 배달 서비스 아이디어",
                "야간 배달 시 안전을 위한 실시간 위치 공유 기능을 추가하면 어떨까요? 고객과 배달원 모두에게 안전할 수 있는 서비스",
                "https://via.placeholder.com/150",
                142,
                5
            ),
            // 이미지 없는 경우
            IdeaPost(
                2,
                "최싸피",
                "2시간 전",
                "친환경 포장 아이디어",
                "일회용 포장재 대신 재사용 가능한 용기 시스템을 도입하면 좋겠어요",
                null,
                89,
                12
            ),
            // 댓글 없는 경우
            IdeaPost(
                3,
                "박싸피",
                "3시간 전",
                "스마트 주문 시스템",
                "AI 기반으로 사용자 취향을 학습해서 메뉴를 추천해주는 시스템",
                "https://via.placeholder.com/150",
                67,
                null
            ),
            // 좋아요 없는 경우
            IdeaPost(
                4,
                "이싸피",
                "4시간 전",
                "배달 시간 예측 기능",
                "실시간 교통 상황을 반영한 정확한 배달 시간 예측 시스템을 만들면 어떨까요?",
                "https://via.placeholder.com/150",
                null,
                8
            ),
            // 이미지, 좋아요, 댓글 모두 없는 경우
            IdeaPost(
                5,
                "정싸피",
                "5시간 전",
                "음식 알레르기 필터링",
                "알레르기 정보를 등록하면 자동으로 안전한 메뉴만 표시되는 기능",
                null,
                null,
                null
            )
        )
    }

    var selectedCategory by remember { mutableStateOf("카테고리") }

    // 현재 페이지 상태 추가
    var currentPage by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // 인기글 섹션
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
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

        // 인기글 가로 스크롤
        item {
            Spacer(modifier = Modifier.width(16.dp))
            val lazyListState = rememberLazyListState()

            // 스크롤 위치에 따라 현재 페이지 계산
            LaunchedEffect(lazyListState.firstVisibleItemIndex, lazyListState.firstVisibleItemScrollOffset) {
                val itemWidth = 350f + 16f // 카드 너비 + 간격
                val offset = lazyListState.firstVisibleItemScrollOffset.toFloat()
                val visibleIndex = lazyListState.firstVisibleItemIndex

                // 현재 아이템의 절반 이상이 지나갔는지 확인
                currentPage = if (offset > itemWidth / 2) {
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
                    PopularPostCard(post)
                }
            }
        }

        // 페이지 인디케이터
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

        // 아이디어 섹션 헤더
        item {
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
                        text = "아이디어",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01
                    )
                }

                IconButton(
                    onClick = { /* 아이디어 추가 */ },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_plus),
                        contentDescription = "추가",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // 필터 버튼들
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "카테고리",
                    onClick = { selectedCategory = "카테고리" },
                    label = { Text("카테고리 ▼") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Main_Navy,
                        selectedLabelColor = White,
                        containerColor = White
                    )
                )
            }
        }

        // 아이디어 글 목록
        items(ideaPosts) { post ->
            IdeaPostCard(post)
        }
    }
}

@Composable
fun PopularPostCard(post: PopularPost) {
    Card(
        modifier = Modifier
            .width(350.dp)
            .height(240.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 작성자 정보
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(White)
                        .border(
                            width = 1.dp,
                            color = Main_Navy,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                        tint = Color.Unspecified,
                        contentDescription = "프로필 이미지",
                        modifier = Modifier.size(24.dp)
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
                    Text(
                        text = post.timeAgo,
                        fontSize = 12.sp,
                        color = Gray_01
                    )
                }
            }

            // 제목과 내용
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // 제목
                    Text(
                        text = post.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark_Navy_01,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 내용
                    Text(
                        text = post.content,
                        fontSize = 14.sp,
                        color = Gray_01,
                        maxLines = 3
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

            // 구분선 추가
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = Light_Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 좋아요 및 댓글 수, 홈·리뷰 버튼
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 좋아요 및 댓글 수 (있는 경우만 표시)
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
                    Spacer(modifier = Modifier.width(1.dp)) // 좋아요/댓글 모두 없을 때 빈 공간
                }

                Button(
                    onClick = { /* 홈·리뷰 */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Main_Navy
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp)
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
fun IdeaPostCard(post: IdeaPost) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 작성자 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF9E6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "💡", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = post.author,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = post.timeAgo,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Button(
                    onClick = { /* 홈·리뷰 */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Main_Navy
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(text = "홈 · 리뷰", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 제목
            Text(
                text = post.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 내용과 이미지
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = post.content,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    maxLines = 3,
                    modifier = Modifier.weight(1f)
                )

                post.imageUrl?.let {
                    Spacer(modifier = Modifier.width(8.dp))
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 좋아요 및 댓글 수 (있는 경우만 표시)
            if (post.likes != null || post.comments != null) {
                Row {
                    post.likes?.let { likes ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "좋아요",
                                tint = Main_Navy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = likes.toString(), fontSize = 14.sp)
                        }
                    }

                    if (post.likes != null && post.comments != null) {
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    post.comments?.let { comments ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Favorite,
                                contentDescription = "댓글",
                                tint = Main_Navy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = comments.toString(), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}