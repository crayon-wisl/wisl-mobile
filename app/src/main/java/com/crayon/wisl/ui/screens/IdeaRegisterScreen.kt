package com.crayon.wisl.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.IdeaRegisterState
import com.crayon.wisl.viewmodel.IdeaRegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaRegisterScreen(
    viewModel: IdeaRegisterViewModel,
    onSuccess: (ideaId: Int) -> Unit,
    showMessage: (String) -> Unit,
    isRegisterEnabled: (Boolean) -> Unit,
    onRegisterEnabledChanged: (Boolean) -> Unit,
    provideRegisterAction: ((() -> Unit)?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }  // ✅ 리스트로 변경
    var selectedCategory by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf(false) }

    // ✅ 여러 이미지 선택 가능한 런처
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        // 최대 5개로 제한 (필요시 조정)
        val newImages = (selectedImages + uris).take(5)
        selectedImages = newImages
    }

    // 필수 입력값 검증 (제목, 내용, 카테고리)
    val isFormValid by remember {
        derivedStateOf {
            title.isNotBlank() && content.isNotBlank() && selectedCategory.isNotBlank()
        }
    }

    // 등록 상태 감시
    val uiState by viewModel.state.collectAsState()

    // 등록 액션 정의
    val onClickRegister: () -> Unit = {
        if (isFormValid) {
            viewModel.registerIdea(title.trim(), content.trim(), selectedCategory, selectedImages)
        } else {
            showMessage("필수 항목을 입력해 주세요.")
        }
    }

    // 상태 변경 시 등록 가능 여부 전달 & 등록 액션 제공
    LaunchedEffect(isFormValid) {
        onRegisterEnabledChanged(isFormValid)
        provideRegisterAction(if (isFormValid) onClickRegister else null)
    }

    // 이미지/입력값 변경 시에도 등록 액션 업데이트
    LaunchedEffect(title, content, selectedCategory, selectedImages) {
        provideRegisterAction(if (isFormValid) onClickRegister else null)
    }

    // ViewModel 상태 감시
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is IdeaRegisterState.Success -> {
                showMessage("등록되었습니다.")
                onSuccess(s.ideaId)
                viewModel.reset()
            }
            is IdeaRegisterState.Error -> {
                showMessage(s.message)
            }
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 제목 입력 필드
        Column {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                decorationBox = { innerTextField ->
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
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(
                            color = Dark_Navy_01,
                            thickness = 1.dp
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 내용 입력 필드
        androidx.compose.material3.OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            placeholder = {
                Text(
                    "내용을 입력해주세요.",
                    color = Gray_01,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Light_Gray,
                focusedBorderColor = Main_Navy,
                unfocusedContainerColor = White,
                focusedContainerColor = White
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
                text = "${selectedImages.size}/5",
                fontSize = 14.sp,
                color = Gray_01
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ✅ LazyRow로 이미지 목록 표시
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 이미지 추가 버튼
            item {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Light_Gray, RoundedCornerShape(8.dp))
                        .clickable {
                            if (selectedImages.size < 5) {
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

            // 선택된 이미지들
            // 선택된 이미지들
            items(selectedImages) { uri ->
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp)  // ✅ 패딩 추가로 X 버튼 공간 확보
                ) {
                    // 이미지
                    Image(
                        painter = rememberAsyncImagePainter(uri),
                        contentDescription = "선택된 이미지",
                        modifier = Modifier
                            .fillMaxSize()  // ✅ size 대신 fillMaxSize 사용
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Light_Gray, RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // X 버튼
                    Box(
                        modifier = Modifier
                            .size(24.dp)  // ✅ 크기 약간 줄임
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)  // ✅ offset 값 줄임
                            .background(
                                Dark_Navy_01,
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                            .clickable {
                                selectedImages = selectedImages.filter { it != uri }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "이미지 삭제",
                            tint = White,
                            modifier = Modifier.size(14.dp)  // ✅ 아이콘 크기도 조정
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 카테고리 섹션
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "카테고리",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Dark_Navy_01
            )

            // ExposedDropdownMenuBox 사용
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = it }
            ) {
                // 드롭다운 버튼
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

                // 드롭다운 메뉴
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false },
                    modifier = Modifier
                        .width(140.dp)
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Dark_Navy_01, RoundedCornerShape(8.dp))
                ) {
                    // 메뉴 아이템들
                    listOf("애플리케이션", "도서·만화", "디자인·문구", "홈·리빙").forEach { category ->
                        val isSelected = selectedCategory == category

                        DropdownMenuItem(
                            text = {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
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
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 16.dp,
                                vertical = 12.dp
                            )
                        )
                        if (category != "홈·리빙") {
                            Divider(
                                color = Dark_Navy_01,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 0.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 선택된 카테고리 태그
        if (selectedCategory.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { selectedCategory = "" },
                    label = { Text(selectedCategory, fontSize = 14.sp) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "카테고리 제거",
                            modifier = Modifier.size(20.dp)
                        )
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