package com.crayon.wisl.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.crayon.wisl.R
import com.crayon.wisl.data.response.IdeaEditDto
import com.crayon.wisl.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaEditScreen(
    ideaEditDto: IdeaEditDto,            // 기존 글 데이터
    isEditEnabled: (Boolean) -> Unit     // 저장 버튼 활성/비활성 전달
) {
    // ⬇️ 등록화면과 동일한 상태 구조, 단 초기값만 dto로 세팅
    var title by remember { mutableStateOf(ideaEditDto.title) }
    var content by remember { mutableStateOf(ideaEditDto.content) }
    var selectedImage by remember { mutableStateOf<Uri?>(null) }     // 새로 고른 이미지
    var existingImageUrl by remember { mutableStateOf(ideaEditDto.imageUrl) } // 기존 이미지 URL
    var selectedCategory by remember { mutableStateOf(ideaEditDto.category) }
    var expandedCategory by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)

    val titleRequester = remember { BringIntoViewRequester() }
    val contentRequester = remember { BringIntoViewRequester() }

    var titleFocused by remember { mutableStateOf(false) }
    var contentFocused by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

// 키보드가 올라왔고 해당 필드가 포커스 중이면 스크롤로 가져오기
    LaunchedEffect(imeBottom, titleFocused) {
        if (imeBottom > 0 && titleFocused) {
            // 레이아웃/IME 애니 동기화용 약간의 양보
            kotlinx.coroutines.yield()
            runCatching { titleRequester.bringIntoView() }
        }
    }
    LaunchedEffect(imeBottom, contentFocused) {
        if (imeBottom > 0 && contentFocused) {
            kotlinx.coroutines.yield()
            runCatching { contentRequester.bringIntoView() }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImage = uri
        if (uri != null) existingImageUrl = null // 새 이미지 선택 시 기존 URL 숨김
    }

    // 필수값 검증(등록 화면과 동일)
    val isFormValid by remember {
        derivedStateOf {
            title.isNotBlank() && content.isNotBlank() && selectedCategory.isNotBlank()
        }
    }
    // 저장 버튼 활성화 전달
    isEditEnabled(isFormValid)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 제목 입력
        Column {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(titleRequester).onFocusChanged { fs -> titleFocused = fs.isFocused },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                decorationBox = { inner ->
                    Column {
                        Box {
                            if (title.isEmpty()) {
                                Text(
                                    "제목을 입력해주세요.",
                                    fontWeight = FontWeight.SemiBold,
                                    color = Gray_01,
                                    fontSize = 18.sp
                                )
                            }
                            inner()
                        }
                        Spacer(Modifier.height(8.dp))
                        Divider(color = Dark_Navy_01, thickness = 1.dp)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 내용 입력
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            placeholder = {
                Text("내용을 입력해주세요.", color = Gray_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .bringIntoViewRequester(contentRequester)
                .onFocusChanged { fs -> contentFocused = fs.isFocused },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Light_Gray,
                focusedBorderColor = Main_Navy,
                unfocusedContainerColor = White,
                focusedContainerColor = White
            ),
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 이미지
        Text("이미지", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Dark_Navy_01)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // 이미지 추가 버튼 (등록 화면과 동일)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Light_Gray, RoundedCornerShape(8.dp))
                    .clickable { imagePickerLauncher.launch("image/*") }
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_image_add),
                    contentDescription = "이미지 추가",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(44.dp)
                )
            }

            // 새로 선택한 이미지가 있으면 그걸, 없으면 기존 URL을 보여줌
            when {
                selectedImage != null -> {
                    PreviewThumb(
                        painter = rememberAsyncImagePainter(selectedImage),
                        onRemove = { selectedImage = null }
                    )
                }
                !existingImageUrl.isNullOrBlank() -> {
                    PreviewThumb(
                        painter = rememberAsyncImagePainter(existingImageUrl),
                        onRemove = { existingImageUrl = null }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 카테고리 (등록 화면과 동일)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("카테고리", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Dark_Navy_01)

            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = it }
            ) {
                Row(
                    modifier = Modifier
                        .width(140.dp)
                        .height(48.dp)
                        .menuAnchor()
                        .clip(RoundedCornerShape(8.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = if (selectedCategory.isEmpty()) "카테고리" else selectedCategory,
                        color = Gray_01,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "드롭다운",
                        tint = Gray_01,
                        modifier = Modifier.size(32.dp)
                    )
                }

                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false },
                    modifier = Modifier
                        .width(140.dp)
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Dark_Navy_01, RoundedCornerShape(8.dp))
                ) {
                    val categories = listOf("애플리케이션", "도서·만화", "디자인·문구", "홈·리빙")
                    categories.forEachIndexed { idx, category ->
                        val isSelected = selectedCategory == category
                        DropdownMenuItem(
                            text = {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        category,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) White else Dark_Navy_01
                                    )
                                }
                            },
                            onClick = {
                                selectedCategory = category
                                expandedCategory = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) Main_Navy else White),
                            colors = MenuDefaults.itemColors(
                                textColor = if (isSelected) White else Main_Navy
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        )
                        if (idx != categories.lastIndex) {
                            Divider(color = Dark_Navy_01, thickness = 1.dp, modifier = Modifier.padding(horizontal = 0.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 선택된 카테고리 태그 (등록 화면과 동일)
        if (selectedCategory.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { selectedCategory = "" },
                    label = { Text(selectedCategory, fontSize = 14.sp) },
                    trailingIcon = {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "카테고리 제거", modifier = Modifier.size(20.dp))
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Main_Navy,
                        labelColor = White,
                        trailingIconContentColor = White
                    )
                )
            }
        }
    }
}

@Composable
private fun PreviewThumb(
    painter: androidx.compose.ui.graphics.painter.Painter,
    onRemove: () -> Unit
) {
    Box(modifier = Modifier.size(80.dp)) {
        Image(
            painter = painter,
            contentDescription = "이미지 미리보기",
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Light_Gray, RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (-8).dp)
                .background(Dark_Navy_01, shape = androidx.compose.foundation.shape.CircleShape)
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "이미지 삭제", tint = White, modifier = Modifier.size(16.dp))
        }
    }
}
