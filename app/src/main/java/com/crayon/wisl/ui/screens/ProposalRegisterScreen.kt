package com.crayon.wisl.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.R
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Dark_Navy_03
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.LLightGray
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.PlanningRegisterViewModel

// ui/screens/ProposalCreateScreen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalRegisterScreen(
    onBack: () -> Unit,
    onRegisterStateChanged: (Boolean) -> Unit,
    onRegisterClickChanged: (() -> Unit) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }

    val ctx = LocalContext.current
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var pdfName by remember { mutableStateOf<String?>(null) }

    val vm = hiltViewModel<PlanningRegisterViewModel>()

    val pickPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) { /* 1회성 권한일 수 있음 */ }
            pdfUri = uri
            pdfName = queryDisplayName(ctx, uri) ?: "첨부파일.pdf"
        }
    }


    // 등록 버튼 활성화: 제목 + 내용 + 카테고리 모두 채워졌을 때
    LaunchedEffect(title, body, category, pdfUri) {
        onRegisterStateChanged(title.isNotBlank() && body.isNotBlank() && category != null && pdfUri != null)
    }

    // 등록 콜백
    LaunchedEffect(Unit) {
        onRegisterClickChanged {
            val uri = pdfUri ?: return@onRegisterClickChanged
            val catEnum = uiCategoryToEnum(category)
            vm.register(
                ctx = ctx,
                title = title,
                content = body,
                category = catEnum,
                pdfUri = uri,
                onDone = { onBack() },
                onError = { msg ->
                    android.widget.Toast.makeText(
                        ctx,
                        msg ?: "등록에 실패했어요. 잠시 후 다시 시도해주세요.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show() }
            )
        }
    }

    // 화면
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // 제목 - 밑줄 텍스트필드 (기존 유틸 재사용했다면 그대로 호출)
        UnderlineTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "제목을 입력해주세요.",
            textStyle = LocalTextStyle.current.copy(
                color = Gray_01, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
            ),
            underlineColor = Dark_Navy_01,
            underlineThickness = 1.dp,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        )

        Spacer(Modifier.height(15.dp))

// 내용
        val bodyFilled = body.isNotBlank()
        val bodyBg     = if (bodyFilled) Main_Navy else LLightGray
        val bodyText   = if (bodyFilled) White else Black
        val bodyHint   = if (bodyFilled) White else Gray_01
        val bodyCursor = if (bodyFilled) White else Main_Navy

        Surface(shape = RoundedCornerShape(6.dp), color = bodyBg) {
            TextField(
                value = body,
                onValueChange = { body = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 83.dp),
                placeholder = {
                    Text(
                        "내용을 입력해주세요.",
                        color = bodyHint,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 15.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    color = bodyText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = bodyBg,
                    unfocusedContainerColor = bodyBg,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = bodyCursor
                )
            )
        }


        Spacer(Modifier.height(15.dp))

        // 카테고리
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("카테고리", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

            val selected = category != null
            val chipBg   = if (selected) Main_Navy else LLightGray
            val chipFg   = if (selected) White else Gray_01
            val arrowTint= if (selected) White else Gray_01

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(chipBg)
                    .clickable { showCategorySheet = true }
                    .padding(start = 8.dp, end = 5.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        category ?: "카테고리",
                        color = chipFg,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painterResource(R.drawable.ic_down_arrow_category),
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier.height(6.dp)
                    )
                }
            }
        }


        Spacer(Modifier.height(15.dp))

        Text("첨부파일", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(7.dp))

        if (pdfUri == null) {
            // 아직 선택 안 함 → "PDF 추가하기" 버튼 (LLightGray)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                color = LLightGray
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pickPdf.launch(arrayOf("application/pdf")) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(painterResource(R.drawable.ic_pdf), null, tint = Main_Navy)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "PDF 추가하기",
                        color = Main_Navy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 15.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                }
            }
        } else {
            // 선택됨 → 남색 칩(흰 글자) + X 버튼 (제안 모달과 동일 스타일)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                color = Main_Navy // 남색
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp , vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pdf),
                        contentDescription = null,
                        tint = White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = pdfName ?: "선택한 파일.pdf",
                        color = White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f),
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 15.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                    IconButton(
                        onClick = { pdfUri = null; pdfName = null },
                        modifier = Modifier.size(20.dp)
                    ) {
                        // ProposeSheet와 똑같이 tint 지정 안 함(아이콘 자체 색 사용)
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "삭제",
                            tint = Color.Unspecified
                        )
                    }
                }
            }
        }



        Spacer(Modifier.height(15.dp))

        Text("창작자 소개", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(7.dp))
        AuthorCard(true) // ← 기존 카드 재사용 (보기 전용)
        Spacer(Modifier.height(24.dp))
    }

    // 카테고리 바텀시트: 카테고리만, 단일 선택, 선택 즉시 닫힘
    if (showCategorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CategoryOnlySheet(
                selected = category,
                onSelect = {
                    category = it
                    showCategorySheet = false
                }
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryOnlySheet(
    selected: String?,
    onSelect: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 4
        ) {
            val cats = Category.entries.map { it.displayName }

            cats.forEach { display  ->
                val sel = display  == selected
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) Dark_Navy_03 else Light_Gray)
                        .clickable { onSelect(display ) } // ← 선택 즉시 닫힘(상위에서 처리)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        display ,
                        color = if (sel) White else Dark_Navy_01,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun uiCategoryToEnum(name: String?): Category {
    return name?.let { Category.fromDisplayName(it) } ?: Category.DIGITAL_IT
}
