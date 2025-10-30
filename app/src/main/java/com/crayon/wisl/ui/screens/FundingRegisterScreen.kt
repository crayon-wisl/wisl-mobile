package com.crayon.wisl.ui.screens

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.crayon.wisl.R
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.ui.theme.*
import com.crayon.wisl.viewmodel.FundingRegisterViewModel
import kotlinx.serialization.SerialName
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ------------------------------------------------------------
// 선물 구성 데이터 (UI 그대로 유지)
// ------------------------------------------------------------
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
    val vm: FundingRegisterViewModel = hiltViewModel()
    val context = LocalContext.current
    val resolver = context.contentResolver

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var thumbnailUri by remember { mutableStateOf<Uri?>(null) }

    // ✅ Category를 String이 아니라 enum으로 들고간다 (Planning과 동일 패턴)
    var category by remember { mutableStateOf<Category?>(null) }

    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var pdfName by remember { mutableStateOf<String?>(null) }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var paymentDate by remember { mutableStateOf<LocalDate?>(null) }
    var shippingDate by remember { mutableStateOf<LocalDate?>(null) }
    var rewards by remember { mutableStateOf(listOf(RewardItem())) }

    var expandedCategoryMenu by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showPaymentDatePicker by remember { mutableStateOf(false) }
    var showShippingDatePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    var targetAmount by remember { mutableStateOf("") } // 숫자만(콤마X) 저장
    var targetAmountTF by remember { mutableStateOf(TextFieldValue("")) }

    // 이미지 선택
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> thumbnailUri = uri }

    // PDF 선택
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            pdfUri = it
            pdfName = resolver.getFileName(it) ?: "attachment.pdf"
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

    LaunchedEffect(isValid) { onRegisterStateChanged(isValid) }

    // 등록 버튼 클릭 연결 (UI 변화 없음)
    LaunchedEffect(Unit) {
        onRegisterClickChanged {
            if (!isValid) return@onRegisterClickChanged
            // 👉 API 파라미터 변환 (UI는 그대로, 내부만 가공)
            val titlePart = title.toPart()
            val contentPart = description.toPart()
            val categoryPart = category!!.name.toPart() // 서버는 enum.name 수신 (Planning과 동일)
            val targetAmountPart = targetAmount.toPart()

            // 날짜는 yyyy-MM-dd로 전송(서버 포맷 맞춰 필요시 수정)
            val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val startPart = startDate!!.format(fmt).toPart()
            val endPart = endDate!!.format(fmt).toPart()
            val payPart = paymentDate!!.format(fmt).toPart()
            val shipPart = shippingDate!!.format(fmt).toPart()

            // 파일 멀티파트
            val thumbPart = thumbnailUri!!.toMultipart(
                resolver = resolver,
                partName = "thumbnail",
                fileName = resolver.getFileName(thumbnailUri!!) ?: "thumbnail.jpg"
            )
            val pdfPart = (pdfUri ?: Uri.EMPTY).let { uri ->
                if (uri == Uri.EMPTY) {
                    // 서버가 필수라면 빈 파일 대신 에러 처리 필요
                    // 여기서는 안전하게 더미 0바이트 전송
                    emptyFilePart("fundingFile", "empty.pdf")
                } else {
                    uri.toMultipart(
                        resolver = resolver,
                        partName = "fundingFile",
                        fileName = resolver.getFileName(uri) ?: "content.pdf"
                    )
                }
            }

            // TODO: 실제 값으로 치환(현재는 UI에 입력창이 없으므로 더미)
            val plannerIdPart = 1L.toPart()
            val planningIdPart = 1L.toPart()

            vm.register(
                title = titlePart,
                content = contentPart,
                category = categoryPart,
                thumbnail = thumbPart,
                targetAmount = targetAmountPart,
                fundingFile = pdfPart,
                fundingStartDate = startPart,
                fundingEndDate = endPart,
                paymentDate = payPart,
                deliveryDate = shipPart,
                plannerId = plannerIdPart,
                planningId = planningIdPart,
                onDone = { onBack() },
                onError = { /* 스낵바/토스트 연결 지점 */ }
            )
        }
    }

    // ---------------- UI (변경 없음, 단 category는 enum.displayName으로 표기) ----------------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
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
                    color = Gray_01,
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
                    fontWeight = FontWeight.SemiBold,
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

        // 목표 금액 (UI 그대로)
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
                            if (!raw.startsWith("0")) {
                                targetAmount = raw
                                val formatted = formatNumber(raw)
                                targetAmountTF = TextFieldValue(
                                    text = formatted,
                                    selection = TextRange(formatted.length)
                                )
                            } else {
                                val formatted = formatNumber(targetAmount)
                                targetAmountTF = TextFieldValue(
                                    text = if (targetAmount.isBlank()) "" else formatted,
                                    selection = TextRange(if (targetAmount.isBlank()) 0 else formatted.length)
                                )
                            }
                        }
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
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )
        }

        Spacer(Modifier.height(16.dp))

        // ✅ CategoryPickerRow: enum 사용(표시는 displayName) - UI 모양은 동일
        CategoryPickerRow(
            selected = category,
            expanded = expandedCategoryMenu,
            onExpandedChange = { expandedCategoryMenu = it },
            onCategorySelected = { selectedCategory ->
                category = selectedCategory
                expandedCategoryMenu = false
            }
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
            DatePickerField(
                modifier = Modifier.weight(1f),
                date = startDate,
                placeholder = "날짜를 입력해주세요.",
                onClick = { showStartDatePicker = true }
            )

            Text(
                "~",
                modifier = Modifier.align(Alignment.CenterVertically),
                color = Dark_Navy_01,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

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
                modifier = Modifier.align(Alignment.CenterVertically),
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
                modifier = Modifier.align(Alignment.CenterVertically),
                color = Color.Transparent,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Box(modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // 선물 구성 (UI 동일)
        Text(
            text = "선물 구성",
            color = Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
        Spacer(Modifier.height(12.dp))

        rewards.forEachIndexed { index, reward ->
            RewardItemCard(
                reward = reward,
                onRewardChange = { updated ->
                    rewards = rewards.toMutableList().apply { set(index, updated) }
                },
                onDelete = {
                    rewards = rewards.toMutableList().apply { removeAt(index) }
                }
            )
            Spacer(Modifier.height(12.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = { rewards = rewards + RewardItem() },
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

    // 🔥 오늘 날짜
    val today = LocalDate.now()

    // DatePicker 다이얼로그들 (UI 그대로)
    if (showStartDatePicker) {
        DatePickerDialog(
            onDateSelected = { startDate = it },
            onDismiss = { showStartDatePicker = false },
            minDate = today
        )
    }
    if (showEndDatePicker) {
        DatePickerDialog(
            onDateSelected = { endDate = it },
            onDismiss = { showEndDatePicker = false },
            minDate = startDate ?: today,
            maxDate = (startDate ?: today).plusMonths(3)
        )
    }
    if (showPaymentDatePicker) {
        DatePickerDialog(
            onDateSelected = { paymentDate = it },
            onDismiss = { showPaymentDatePicker = false },
            minDate = today
        )
    }
    if (showShippingDatePicker) {
        DatePickerDialog(
            onDateSelected = { shippingDate = it },
            onDismiss = { showShippingDatePicker = false },
            minDate = today
        )
    }
}

// ------------------------------------------------------------
// CategoryPickerRow : enum 기반으로 표시/선택 (UI 모양 동일)
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerRow(
    selected: Category?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onCategorySelected: (Category) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "카테고리",
            color = Dark_Navy_01,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandedChange
        ) {
            Row(
                modifier = Modifier
                    .menuAnchor()
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LLightGray)
                    .clickable { onExpandedChange(true) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = selected?.displayName ?: "카테고리",
                    fontSize = 14.sp,
                    color = Gray_01,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Icon(
                    painter = painterResource(R.drawable.ic_filter),
                    contentDescription = null,
                    tint = Gray_01,
                    modifier = Modifier.size(16.dp)
                )
            }

            val categories = Category.entries

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.widthIn(min = 150.dp),
                containerColor = Color.Transparent,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = White,
                    border = BorderStroke(0.5.dp, Dark_Navy_01)
                ) {
                    Column {
                        categories.forEachIndexed { index, cat ->
                            PressableMenuItem(
                                text = cat.displayName,
                                topRounded = index == 0,
                                bottomRounded = index == categories.lastIndex
                            ) { onCategorySelected(cat) }

                            if (index != categories.lastIndex) {
                                HorizontalDivider(
                                    color = Dark_Navy_01,
                                    thickness = 0.5.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// 나머지 공용/보조 함수들 (UI 컴포넌트/포맷팅/멀티파트 변환)
// ------------------------------------------------------------

// 천 단위 콤마
fun formatNumber(number: String): String {
    if (number.isBlank()) return "0"
    val formatter = DecimalFormat("#,###")
    return try { formatter.format(number.toLong()) } catch (_: Exception) { number }
}

// RequestBody 변환
private fun String.toPart(): RequestBody =
    this.toRequestBody("text/plain".toMediaTypeOrNull())

private fun Long.toPart(): RequestBody =
    this.toString().toRequestBody("text/plain".toMediaTypeOrNull())

// 파일명 얻기
private fun ContentResolver.getFileName(uri: Uri): String? {
    return query(uri, null, null, null, null)?.use { c ->
        val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
    }
}

// ✅ okio.source 없이 InputStream → BufferedSink 복사(호환성 최고)
private fun Uri.toMultipart(
    resolver: ContentResolver,
    partName: String,
    fileName: String
): MultipartBody.Part {
    val mime = resolver.getType(this) ?: "application/octet-stream"
    val rb = object : RequestBody() {
        override fun contentType() = mime.toMediaTypeOrNull()
        override fun writeTo(sink: okio.BufferedSink) {
            val buf = ByteArray(DEFAULT_BUFFER_SIZE)
            resolver.openInputStream(this@toMultipart)?.use { ins ->
                while (true) {
                    val read = ins.read(buf)
                    if (read == -1) break
                    sink.write(buf, 0, read)
                }
            }
        }
    }
    return MultipartBody.Part.createFormData(partName, fileName, rb)
}

// 빈 파일 파트(서버 필수인데 파일이 없을 때 대비)
private fun emptyFilePart(partName: String, fileName: String): MultipartBody.Part {
    val rb = ByteArray(0).toRequestBody("application/octet-stream".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, fileName, rb)
}

// -------- (기존 DatePicker/RewardItemCard/PressableMenuItem 등 UI 구성요소는 네 코드 그대로 사용) --------

@OptIn(ExperimentalMaterial3Api::class)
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
            .heightIn(min = 22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(LLightGray)
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date?.format(dateFormatter) ?: placeholder,
                color = Gray_01,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                painter = painterResource(R.drawable.calender_icon),
                contentDescription = null,
                tint = Dark_Navy_01,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = java.time.Instant.ofEpochMilli(utcTimeMillis)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                val isAfterMin = minDate?.let { date >= it } ?: true
                val isBeforeMax = maxDate?.let { date <= it } ?: true
                return isAfterMin && isBeforeMax
            }
        }
    )

    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(date)
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = Main_Navy)
            ) { Text("확인", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Gray_01)
            ) { Text("취소") }
        },
        shape = RoundedCornerShape(16.dp),
        colors = DatePickerDefaults.colors(containerColor = White)
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = White,
                selectedDayContainerColor = Main_Navy,
                selectedDayContentColor = White,
                todayDateBorderColor = Main_Navy,
                todayContentColor = Main_Navy,
                dayContentColor = Black,
                headlineContentColor = Black,
                weekdayContentColor = Gray_01,
                yearContentColor = Black,
                currentYearContentColor = Main_Navy,
                selectedYearContentColor = White,
                selectedYearContainerColor = Main_Navy,
                navigationContentColor = Main_Navy,
                disabledDayContentColor = Light_Gray_03,
                dividerColor = Main_Navy.copy(alpha = 0.2f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .background(White, RoundedCornerShape(16.dp))
        )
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = reward.amount,
                    onValueChange = { input ->
                        val raw = input.replace(",", "")
                        when {
                            raw.isEmpty() -> onRewardChange(reward.copy(amount = ""))
                            raw.all { it.isDigit() } && !raw.startsWith("0") ->
                                onRewardChange(reward.copy(amount = raw))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Black
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    decorationBox = { inner ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box {
                                if (reward.amount.isEmpty()) {
                                    Text(
                                        text = "금액을 입력하세요.",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Gray_01,
                                        fontSize = 14.sp
                                    )
                                } else {
                                    Text(
                                        text = formatNumber(reward.amount),
                                        fontSize = 14.sp,
                                        color = Black
                                    )
                                }
                                Box(modifier = Modifier.alpha(0f)) { inner() }
                            }
                            if (reward.amount.isNotEmpty()) {
                                Text(
                                    text = "원",
                                    fontSize = 14.sp,
                                    color = Black,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 제목
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
        ) {
            BasicTextField(
                value = reward.title,
                onValueChange = { onRewardChange(reward.copy(title = it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 14.sp,
                    color = Black
                ),
                decorationBox = { inner ->
                    if (reward.title.isEmpty()) {
                        Text(
                            text = "선물 제목을 입력하세요. (필수X)",
                            fontWeight = FontWeight.SemiBold,
                            color = Gray_01,
                            fontSize = 14.sp
                        )
                    }
                    inner()
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        // 상세 내용
        Box(modifier = Modifier.fillMaxWidth()) {
            BasicTextField(
                value = reward.description,
                onValueChange = { onRewardChange(reward.copy(description = it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 14.sp,
                    color = Black
                ),
                maxLines = 4,
                decorationBox = { inner ->
                    if (reward.description.isEmpty()) {
                        Text(
                            text = "선물 상세 내용을 입력하세요. (필수X)",
                            fontWeight = FontWeight.SemiBold,
                            color = Gray_01,
                            fontSize = 14.sp
                        )
                    }
                    inner()
                }
            )
        }
    }
}

@Composable
private fun PressableMenuItem(
    text: String,
    topRounded: Boolean,
    bottomRounded: Boolean,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(
        topStart = if (topRounded) 9.dp else 0.dp,
        topEnd = if (topRounded) 9.dp else 0.dp,
        bottomStart = if (bottomRounded) 9.dp else 0.dp,
        bottomEnd = if (bottomRounded) 9.dp else 0.dp
    )
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (pressed) Main_Navy else Color.White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try { tryAwaitRelease() } finally { pressed = false }
                        onClick()
                    }
                )
            }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (pressed) Color.White else Dark_Navy_01,
            style = LocalTextStyle.current.copy(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 13.sp,
                lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                    alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                    trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
                )
            )
        )
    }
}
