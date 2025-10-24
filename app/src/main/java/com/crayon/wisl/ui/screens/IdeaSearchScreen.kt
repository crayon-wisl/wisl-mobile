package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaSearchScreen(
    onSearch: (String) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf("애플리케이션", "맥도날드") }
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = White,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 12.dp
                    )
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        leadingIcon = {
                            IconButton(
                                onClick = { onSearch(searchQuery) },
                                enabled = searchQuery.isNotEmpty()  // 검색어 없으면 비활성화
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_search),
                                    contentDescription = "검색",
                                    tint = Main_Navy
                                )
                            }
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "지우기",
                                        tint = Gray_01
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "검색어를 입력하세요",
                                color = Gray_01
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = White,
                            unfocusedContainerColor = White,
                            cursorColor = Main_Navy
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchQuery.isNotEmpty()) {
                                    if (!recentSearches.contains(searchQuery)) {
                                        recentSearches.add(0, searchQuery)
                                        if (recentSearches.size > 5) {
                                            recentSearches.removeAt(recentSearches.size - 1)
                                        }
                                    }
                                    onSearch(searchQuery)
                                    focusManager.clearFocus()
                                }
                            }
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Recent Search Header - 항상 표시
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "최근 검색어",
                    fontSize = 18.sp,
                    color = Main_Navy,
                    fontWeight = FontWeight.Bold
                )
                if (recentSearches.isNotEmpty()) {
                    val noRipple = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(
                                interactionSource = noRipple,
                                indication = null
                            ) { recentSearches.clear() }
                            .padding(horizontal = 8.dp,)
                    ) {
                        Text(
                            text = "전체삭제",
                            color = Gray_01,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 검색어 칩 영역 - 최소 높이 유지
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp)
            ) {
                if (recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { search ->
                            SearchChip(
                                text = search,
                                onRemove = { recentSearches.remove(search) },
                                onClick = {
                                    searchQuery = search
                                    onSearch(search)
                                    focusManager.clearFocus()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchChip(
    text: String,
    onRemove: () -> Unit,
    onClick: () -> Unit = {}
) {
    val noRipple = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Main_Navy,
        modifier = Modifier.height(36.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = text,
                color = White,
                fontSize = 14.sp
            )
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(
                        interactionSource = noRipple,
                        indication = null
                    ) { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "삭제",
                    tint = Color.White
                )
            }
        }
    }
}