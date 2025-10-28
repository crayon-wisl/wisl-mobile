package com.crayon.wisl.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import coil.compose.AsyncImage
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.*
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// 선물 구성 데이터 클래스
data class RewardItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    var amount: String = "",
    var title: String = "",
    var description: String = "",
    var rewardDetail: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundingRegisterScreen(
    onBack: () -> Unit = {},
    onRegisterStateChanged: (Boolean) -> Unit = {},
    onRegisterClickChanged: (() -> Unit) -> Unit = {}
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var thumbnailUri by remember { mutableStateOf<Uri?>(null) }
    var category by remember { mutableStateOf<String?>(null) }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var pdfName by remember { mutableStateOf<String?>(null) }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var paymentDate by remember { mutableStateOf<LocalDate?>(null) }
    var shippingDate by remember { mutableStateOf<LocalDate?>(null) }
    var rewards by remember { mutableStateOf(listOf(RewardItem())) }

    var showCategorySheet by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showPaymentDatePicker by remember { mutableStateOf(false) }
    var showShippingDatePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var targetAmount by remember { mutableStateOf("") }                     // 숫자만(콤마X) 저장
    var targetAmountTF by remember { mutableStateOf(TextFieldValue("")) }

    // 이미지 선택 런처
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        thumbnailUri = uri
    }

    // PDF 선택 런처
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            pdfUri = it
            pdfName = "동근이 동근 티셔츠 .pdf" // TODO: 실제 파일명 가져오기
        }
    }

    // 등록 버튼 활성화 조건
    val isValid = title.isNotBlank() &&
            description.isNotBlank() &&
            thumbnailUri != null &&
            targetAmount.isNotBlank() &&
            category != null &&
            startDate != null &&
            endDate != null &&
            paymentDate != null &&
            shippingDate != null &&
            rewards.isNotEmpty()

    LaunchedEffect(isValid) {
        onRegisterStateChanged(isValid)
    }

    // 등록 버튼 클릭 시 동작
    LaunchedEffect(Unit) {
        onRegisterClickChanged {
            if (isValid) {
                // TODO: 실제 API 호출
                onBack()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        TextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "제목을 입력해주세요.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Dark_Navy_01,
                unfocusedIndicatorColor = Dark_Navy_01,
            ),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 18.sp,
                color = Black
            ),

            )

        Spacer(Modifier.height(16.dp))

        // 내용
        TextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 120.dp),
            placeholder = {
                Text(
                    "내용을 입력해주세요.",
                    color = Gray_01,
                    fontSize = 15.sp
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LLightGray,
                unfocusedContainerColor = LLightGray,
                disabledContainerColor = LLightGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(6.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 15.sp,
                color = Black
            ),
        )

        Spacer(Modifier.height(15.dp))

        // 대표 이미지
        Text(
            text = "대표 이미지",
            color = Dark_Navy_01,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(LLightGray)
                .clickable { imagePickerLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (thumbnailUri != null) {
                AsyncImage(
                    model = thumbnailUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // X 버튼
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { thumbnailUri = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "삭제",
                        tint = White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_image_add),
                    contentDescription = null,
                    tint = Main_Navy,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 목표 금액
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "목표 금액",
                color = Dark_Navy_01,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )

            TextField(
                value = targetAmountTF,
                onValueChange = { tf ->
                    val raw = tf.text.replace(",", "")

                    when {
                        raw.isEmpty() -> {
                            targetAmount = ""
                            targetAmountTF = TextFieldValue("", TextRange(0))
                        }

                        raw.all(Char::isDigit) -> {
                            // 첫 글자 '0' 금지
                            if (!raw.startsWith("0")) {
                                targetAmount = raw
                                val formatted = formatNumber(raw)
                                // 커서를 항상 맨 뒤로
                                targetAmountTF = TextFieldValue(
                                    text = formatted,
                                    selection = TextRange(formatted.length)
                                )
                            } else {
                                // '0'으로 시작하려 하면 기존 값 유지 + 커서 맨 뒤
                                val formatted = formatNumber(targetAmount)
                                targetAmountTF = TextFieldValue(
                                    text = if (targetAmount.isBlank()) "" else formatted,
                                    selection = TextRange(if (targetAmount.isBlank()) 0 else formatted.length)
                                )
                            }
                        }
                        // 숫자 이외 입력은 무시
                        else -> {
                            val formatted = formatNumber(targetAmount)
                            targetAmountTF = TextFieldValue(
                                text = if (targetAmount.isBlank()) "" else formatted,
                                selection = TextRange(if (targetAmount.isBlank()) 0 else formatted.length)
                            )
                        }
                    }
                },
                modifier = Modifier.width(200.dp),
                placeholder = {
                    Text(
                        text = "0",
                        modifier = Modifier.fillMaxWidth(),
                        color = Gray_01,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        style = TextStyle(
                            textDecoration = TextDecoration.Underline,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                },
                trailingIcon = {
                    Text(
                        "원",
                        color = Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    textAlign = TextAlign.End,
                    textDecoration = TextDecoration.Underline,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

        }

        Spacer(Modifier.height(16.dp))

        CategoryPickerRow(
            selected = category,
            onClick = { showCategorySheet = true }   // 기존 바텀시트 그대로 사용
        )

        Spacer(Modifier.height(24.dp))

        // 내용 (PDF)
        Text(
            text = "내용",
            color = Dark_Navy_01,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(8.dp))

        if (pdfUri != null && pdfName != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(LLightGray)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pdf),
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = pdfName ?: "",
                            color = White,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "삭제",
                        tint = White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                pdfUri = null
                                pdfName = null
                            }
                    )
                }
            }
        } else {
            Button(
                onClick = { pdfPickerLauncher.launch("application/pdf") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LLightGray
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pdf),
                    contentDescription = null,
                    tint = Dark_Navy_01,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "PDF 추가하기",
                    color = Dark_Navy_01,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        // 펀딩 기간
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "펀딩 기간",
                color = Dark_Navy_01,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
            Text(
                text = "최대 3개월",
                color = Gray_01,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 시작일
            DatePickerField(
                modifier = Modifier.weight(1f),
                date = startDate,
                placeholder = "날짜를 입력해주세요.",
                onClick = { showStartDatePicker = true }
            )

            Text(
                "~",
                modifier = Modifier
                    .align(Alignment.CenterVertically),
                color = Dark_Navy_01,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            // 종료일
            DatePickerField(
                modifier = Modifier.weight(1f),
                date = endDate,
                placeholder = "날짜를 입력해주세요.",
                onClick = { showEndDatePicker = true }
            )
        }

        Spacer(Modifier.height(24.dp))

        // 결제일
        Text(
            text = "결제",
            color = Dark_Navy_01,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DatePickerField(
                modifier = Modifier.weight(1f),
                date = paymentDate,
                placeholder = "날짜를 입력해주세요.",
                onClick = { showPaymentDatePicker = true }
            )

            Text(
                "~",
                modifier = Modifier
                    .align(Alignment.CenterVertically),
                color = Color.Transparent,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Box(modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // 예상 발송 시작일
        Text(
            text = "예상 발송 시작일",
            color = Dark_Navy_01,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DatePickerField(
                modifier = Modifier.weight(1f),
                date = shippingDate,
                placeholder = "날짜를 입력해주세요.",
                onClick = { showShippingDatePicker = true }
            )

            Text(
                "~",
                modifier = Modifier
                    .align(Alignment.CenterVertically),
                color = Color.Transparent,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Box(modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // 선물 구성
        Text(
            text = "선물 구성",
            color = Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(12.dp))

        // 선물 아이템 리스트
        rewards.forEachIndexed { index, reward ->
            RewardItemCard(
                reward = reward,
                onRewardChange = { updatedReward ->
                    rewards = rewards.toMutableList().apply {
                        set(index, updatedReward)
                    }
                },
                onDelete = {
                    rewards = rewards.toMutableList().apply {
                        removeAt(index)
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
        }

        // 선물 추가 버튼
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = {
                    rewards = rewards + RewardItem()
                },
                modifier = Modifier
                    .size(40.dp)
                    .background(Main_Navy, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "선물 추가",
                    tint = White
                )
            }
        }


        Spacer(Modifier.height(80.dp))
    }

    // 카테고리 선택 바텀시트
    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    "카테고리 선택",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )

                Spacer(Modifier.height(20.dp))

                val categories = listOf(
                    "애플리케이션", "도서", "웹툰 · 만화",
                    "디자인 · 문구", "캐릭터 · 굿즈", "홈 · 리빙", "굿즈"
                )

                categories.forEach { cat ->
                    Text(
                        text = cat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                category = cat
                                showCategorySheet = false
                            }
                            .padding(vertical = 16.dp),
                        color = if (category == cat) Main_Navy else Black,
                        fontSize = 16.sp,
                        fontWeight = if (category == cat) FontWeight.Bold else FontWeight.Normal
                    )
                    if (cat != categories.last()) {
                        HorizontalDivider(color = Light_Gray, thickness = 1.dp)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // DatePicker 다이얼로그들
    if (showStartDatePicker) {
        DatePickerDialog(
            onDateSelected = { startDate = it },
            onDismiss = { showStartDatePicker = false }
        )
    }
    if (showEndDatePicker) {
        DatePickerDialog(
            onDateSelected = { endDate = it },
            onDismiss = { showEndDatePicker = false }
        )
    }
    if (showPaymentDatePicker) {
        DatePickerDialog(
            onDateSelected = { paymentDate = it },
            onDismiss = { showPaymentDatePicker = false }
        )
    }
    if (showShippingDatePicker) {
        DatePickerDialog(
            onDateSelected = { shippingDate = it },
            onDismiss = { showShippingDatePicker = false }
        )
    }
}

@Composable
fun CategoryPickerRow(
    selected: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 왼쪽 라벨
        Text(
            text = "카테고리",
            color = Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )

        // 오른쪽 작은 드롭다운 버튼 (회색 배경, 둥근 모서리)
        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick),
            color = Light_Gray,            // 네가 쓰는 팔레트 유지
            contentColor = Black,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .heightIn(min = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = selected ?: "카테고리",
                    fontSize = 14.sp,
                    color = if (selected == null) Gray_01 else Black,
                    maxLines = 1
                )
                Icon(
                    painter = painterResource(R.drawable.ic_filter), // 드롭다운 아이콘
                    contentDescription = null,
                    tint = Gray_01,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
fun DatePickerField(
    modifier: Modifier = Modifier,
    date: LocalDate?,
    placeholder: String,
    onClick: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(LLightGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date?.format(dateFormatter) ?: placeholder,
                color = if (date == null) Gray_01 else Black,
                fontSize = 13.sp
            )
            Icon(
                painter = painterResource(R.drawable.ic_temp_image3), //TODO 아이콘 바꾸기
                contentDescription = null,
                tint = Gray_01,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                    val date = java.time.Instant.ofEpochMilli(millis)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(date)
                }
                onDismiss()
            }) {
                Text("확인")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun RewardItemCard(
    reward: RewardItem,
    onRewardChange: (RewardItem) -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(LLightGray)
            .padding(16.dp)
    ) {
        // 금액
        TextField(
            value = reward.amount,
            onValueChange = {
                if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                    onRewardChange(reward.copy(amount = it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "금액을 입력하세요.",
                    color = Gray_01,
                    fontSize = 14.sp
                )
            },
            trailingIcon = {
                Text(
                    "원",
                    color = Black,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LLightGray,
                unfocusedContainerColor = LLightGray,
                disabledContainerColor = LLightGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(6.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 14.sp,
                color = Black
            )
        )

        Spacer(Modifier.height(12.dp))

        // 제목
        TextField(
            value = reward.title,
            onValueChange = { onRewardChange(reward.copy(title = it)) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "선물 제목을 입력하세요. (필수X)",
                    color = Gray_01,
                    fontSize = 14.sp
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LLightGray,
                unfocusedContainerColor = LLightGray,
                disabledContainerColor = LLightGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(6.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 14.sp,
                color = Black
            )
        )

        Spacer(Modifier.height(12.dp))

        // 상세 내용
        TextField(
            value = reward.description,
            onValueChange = { onRewardChange(reward.copy(description = it)) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "선물 상세 내용을 입력하세요. (필수X)",
                    color = Gray_01,
                    fontSize = 14.sp
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LLightGray,
                unfocusedContainerColor = LLightGray,
                disabledContainerColor = LLightGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(6.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 14.sp,
                color = Black
            ),
            maxLines = 3
        )
    }
}

// 천 단위 콤마 포맷팅
fun formatNumber(number: String): String {
    if (number.isBlank()) return "0"
    val formatter = DecimalFormat("#,###")
    return try {
        formatter.format(number.toLong())
    } catch (e: Exception) {
        number
    }
}