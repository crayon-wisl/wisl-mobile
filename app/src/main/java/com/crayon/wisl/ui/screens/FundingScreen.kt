package com.crayon.wisl.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Navy_02
import com.crayon.wisl.ui.theme.White
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.shadow
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_03
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray_03

/* ===================== Funding Data ===================== */

data class FundingItem(
    val id: String,
    val imageRes: Int,
    val author: String,
    val title: String
)

fun sampleFundings() = listOf(
    FundingItem("1", R.drawable.ic_temp_image3, "최은수", "뭐, 커피?! 한 정도로 맛있는 커피 프로젝트"),
    FundingItem("2", R.drawable.ic_temp_image3, "최은수", "뭐, 커피?! 한 정도로 맛있는 커피 프로젝트"),
    FundingItem("3", R.drawable.ic_temp_image3, "최은수", "뭐, 커피?! 한 정도로 맛있는 커피 프로젝트"),
    FundingItem("4", R.drawable.ic_temp_image3, "최은수", "뭐, 커피?! 한 정도로 맛있는 커피 프로젝트"),
)

/* ===================== Funding Screen ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundingScreen(
    onClickAdd: () -> Unit = {},
    onClickItem: (FundingItem) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val all = remember { sampleFundings() }

    // 좋아요 토글
    var liked by remember { mutableStateOf(setOf<String>()) }
    fun toggleLike(id: String) {
        liked = liked.toMutableSet().apply { if (!add(id)) remove(id) }.toSet()
    }

    // 필터(정렬 + 카테고리만)
    var sort by remember { mutableStateOf("최신순") }
    var categories by remember { mutableStateOf(setOf<String>()) }

    // 상단 토큰(정렬 + 카테고리)
    val selectedTokens = remember(sort, categories) {
        buildList {
            add(sort)
            addAll(categories)
        }
    }

    // 바텀시트
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 필터 적용
    val items = remember(query, sort, categories, all) {
        all
            .filter { query.isBlank() || it.title.contains(query) || it.author.contains(query) }
            .filter { categories.isEmpty() || fakeCategoryOf(it) in categories }
            .let { list ->
                when (sort) { "인기순" -> list /* TODO: 인기 정렬 */ else -> list }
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
            // 기존 SearchBar 재사용
            SearchBar(value = query, onValueChange = { query = it })

            Spacer(Modifier.height(2.dp))

            // 기존 FilterBar 재사용(토큰 클릭 시 바텀시트)
            FilterBar(
                tokens = selectedTokens,
                onClickOpenSheet = { showSheet = true }
            )

            // 2열 그리드
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 12.dp, end = 12.dp,
                    top = 8.dp, bottom = inner.calculateBottomPadding() + 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items.size, key = { items[it].id }) { idx ->
                    val item = items[idx]
                    FundingCard(
                        item = item,
                        liked = item.id in liked,
                        onToggleLike = { toggleLike(item.id) },
                        onClick = { onClickItem(item) }
                    )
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
            // 상태칩(매칭 전/중/완료) 제거된 버전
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

/* 카테고리 샘플: 실제 모델에 맞춰 교체 */
private fun fakeCategoryOf(item: FundingItem): String =
    listOf("애플리케이션", "도서", "웹툰 · 만화", "디자인 · 문구", "캐릭터 · 굿즈", "홈 · 리빙")
        .let { cats -> cats[item.id.toInt() % cats.size] }

/* ===================== Funding Card ===================== */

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
        // 대표 이미지 (정사각, 라운드)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(
                    elevation = 8.dp,                      // 그림자 강도
                    shape = RoundedCornerShape(8.dp),      // 그림자 모양
                    clip = false                           // clip 끄기 (그림자 보이게)
                )
                .clip(RoundedCornerShape(5.dp))
        ) {
            Image(
                painter = painterResource(item.imageRes),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

            // 우하단 하트: 배경/보더 완전 제거(투명)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = noRipple,
                        indication = null
                    ) { onToggleLike() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = if(liked) painterResource(R.drawable.ic_heart_filled_border) else painterResource(R.drawable.ic_heart_empty_border),
                    contentDescription = if (liked) "좋아요 취소" else "좋아요",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // author → 제목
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

/* ===================== Bottom Sheet (상태칩 제거 버전) ===================== */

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
        // 정렬(단일)만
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

        // 카테고리(복수 선택)
        val cats = listOf(
            "애플리케이션", "도서", "웹툰 · 만화", "디자인 · 문구",
            "캐릭터 · 굿즈", "홈 · 리빙"
        )

        // 카테고리(복수 선택)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4,
            modifier = Modifier.fillMaxWidth()
        ) {
            val cats = listOf(
                "애플리케이션", "도서", "웹툰 · 만화", "디자인 · 문구",
                "캐릭터 · 굿즈", "홈 · 리빙"
            )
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

/* ===================== 재사용: 칩 ===================== */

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
