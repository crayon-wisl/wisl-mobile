package com.crayon.wisl.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.crayon.wisl.viewmodel.IdeaEditState
import com.crayon.wisl.viewmodel.IdeaEditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaEditScreen(
    ideaEditDto: IdeaEditDto,
    viewModel: IdeaEditViewModel,
    onSuccess: () -> Unit,
    showMessage: (String) -> Unit,
    isEditEnabled: (Boolean) -> Unit,
    onEditEnabledChanged: (Boolean) -> Unit,
    provideEditAction: ((() -> Unit)?) -> Unit
) {
    var title by remember { mutableStateOf(ideaEditDto.title) }
    var content by remember { mutableStateOf(ideaEditDto.content) }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }  // 새로 선택한 이미지들
    var existingImageUrls by remember { mutableStateOf(ideaEditDto.imageUrls) }  // 기존 이미지 URL들
    var selectedCategory by remember { mutableStateOf(ideaEditDto.category) }
    var expandedCategory by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)

    val titleRequester = remember { BringIntoViewRequester() }
    val contentRequester = remember { BringIntoViewRequester() }

    var titleFocused by remember { mutableStateOf(false) }
    var contentFocused by remember { mutableStateOf(false) }

    // ViewModel 상태 감시
    val uiState by viewModel.state.collectAsState()
    val hasComments by viewModel.hasComments.collectAsState()

    // 댓글 확인
    LaunchedEffect(ideaEditDto.id) {
        viewModel.checkComments(ideaEditDto.id.toInt())
    }

    // 키보드 처리
    LaunchedEffect(imeBottom, titleFocused) {
        if (imeBottom > 0 && titleFocused) {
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

    // 여러 이미지 선택 가능한 런처
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        val totalImages = selectedImages.size + existingImageUrls.size
        val availableSlots = 5 - totalImages

        if (availableSlots > 0) {
            val newImages = (selectedImages + uris).take(availableSlots)
            selectedImages = newImages
        } else {
            showMessage("이미지는 최대 5개까지 추가할 수 있습니다.")
        }
    }

    // 필수값 검증
    val isFormValid by remember {
        derivedStateOf {
            title.isNotBlank() && content.isNotBlank() && selectedCategory.isNotBlank()
        }
    }

    // 수정 액션 정의
    val onClickEdit: () -> Unit = {
        when {
            hasComments -> {
                showMessage("댓글이 달린 글은 수정할 수 없습니다.")
            }
            !isFormValid -> {
                showMessage("필수 항목을 입력해 주세요.")
            }
            else -> {
                viewModel.updateIdea(
                    ideaId = ideaEditDto.id.toInt(),
                    title = title.trim(),
                    content = content.trim(),
                    category = selectedCategory,
                    newImages = selectedImages,
                    existingImageUrls = existingImageUrls
                )
            }
        }
    }

    // 상태 변경 시 저장 가능 여부 전달 & 저장 액션 제공
    LaunchedEffect(isFormValid, hasComments) {
        val canEdit = isFormValid && !hasComments
        onEditEnabledChanged(canEdit)
        provideEditAction(if (canEdit) onClickEdit else null)
    }

    // 입력값 변경 시에도 저장 액션 업데이트
    LaunchedEffect(title, content, selectedCategory, selectedImages, existingImageUrls) {
        val canEdit = isFormValid && !hasComments
        provideEditAction(if (canEdit) onClickEdit else null)
    }

    // ViewModel 상태 감시
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is IdeaEditState.Success -> {
                showMessage("수정되었습니다.")
                onSuccess()
                viewModel.reset()
            }
            is IdeaEditState.Error -> {
                showMessage(s.message)
            }
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 댓글 있을 경우 경고 메시지
        if (hasComments) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3CD)
                )
            ) {
                Text(
                    text = "⚠️ 댓글이 달린 글은 수정할 수 없습니다.",
                    modifier = Modifier.padding(16.dp),
                    color = Color(0xFF856404),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 제목 입력
        Column {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                enabled = !hasComments,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(titleRequester)
                    .onFocusChanged { fs -> titleFocused = fs.isFocused },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 16.sp,
                    color = if (hasComments) Gray_01 else Color.Black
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
            enabled = !hasComments,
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
                disabledBorderColor = Light_Gray,
                unfocusedContainerColor = White,
                focusedContainerColor = White,
                disabledContainerColor = Color(0xFFF5F5F5)
            ),
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 이미지 섹션
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "이미지",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Dark_Navy_01
            )

            Text(
                text = "${selectedImages.size + existingImageUrls.size}/5",
                fontSize = 14.sp,
                color = Gray_01
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 이미지 목록
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 이미지 추가 버튼
            if (!hasComments) {
                item {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Light_Gray, RoundedCornerShape(8.dp))
                            .clickable {
                                val totalImages = selectedImages.size + existingImageUrls.size
                                if (totalImages < 5) {
                                    imagePickerLauncher.launch("image/*")
                                } else {
                                    showMessage("이미지는 최대 5개까지 추가할 수 있습니다.")
                                }
                            }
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
                }
            }

            // 기존 이미지들
            items(existingImageUrls) { url ->
                ImageThumb(
                    painter = rememberAsyncImagePainter(url),
                    onRemove = if (!hasComments) {
                        { existingImageUrls = existingImageUrls.filter { it != url } }
                    } else null
                )
            }

            // 새로 선택한 이미지들
            items(selectedImages) { uri ->
                ImageThumb(
                    painter = rememberAsyncImagePainter(uri),
                    onRemove = if (!hasComments) {
                        { selectedImages = selectedImages.filter { it != uri } }
                    } else null
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 카테고리
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("카테고리", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Dark_Navy_01)

            ExposedDropdownMenuBox(
                expanded = expandedCategory && !hasComments,
                onExpandedChange = { if (!hasComments) expandedCategory = it }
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
                        color = if (hasComments) Gray_01.copy(alpha = 0.5f) else Gray_01,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "드롭다운",
                        tint = if (hasComments) Gray_01.copy(alpha = 0.5f) else Gray_01,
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
                            Divider(color = Dark_Navy_01, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 선택된 카테고리 태그
        if (selectedCategory.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { if (!hasComments) selectedCategory = "" },
                    enabled = !hasComments,
                    label = { Text(selectedCategory, fontSize = 14.sp) },
                    trailingIcon = {
                        if (!hasComments) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "카테고리 제거",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (hasComments) Main_Navy.copy(alpha = 0.5f) else Main_Navy,
                        labelColor = White,
                        trailingIconContentColor = White
                    )
                )
            }
        }
    }
}

@Composable
private fun ImageThumb(
    painter: androidx.compose.ui.graphics.painter.Painter,
    onRemove: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .padding(4.dp)
    ) {
        Image(
            painter = painter,
            contentDescription = "이미지",
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Light_Gray, RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        // X 버튼 (onRemove가 null이 아닐 때만 표시)
        onRemove?.let { removeAction ->
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .background(Dark_Navy_01, shape = androidx.compose.foundation.shape.CircleShape)
                    .clickable { removeAction() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "이미지 삭제",
                    tint = White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}