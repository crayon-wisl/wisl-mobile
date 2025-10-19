package com.crayon.wisl.ui.screens

import android.R.attr.text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crayon.wisl.entity.response.Post
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02

@Composable
fun MyPostScreen(
    onNavigateToIdeaDetail: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("아이디어", "기획안", "제안서", "펀딩")

    // 샘플 데이터
    val posts = listOf(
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
            items(posts) { post ->
                PostItem(
                    post = post,
                    onClick = { onNavigateToIdeaDetail(post.content) }
                )
            }
        }
    }
}

@Composable
fun PostItem(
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

                // 좋아요/댓글과 카테고리/날짜를 같은 Row에 배치
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 좋아요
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
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // 댓글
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
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // 가운데 공간 채우기
                    Spacer(modifier = Modifier.weight(1f))

                    // 카테고리와 날짜
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = Main_Navy,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = post.category,
                                modifier = Modifier.padding(horizontal = 10.dp),
                                fontSize = 10.sp,
                                color = White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = post.date,
                            fontSize = 12.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}