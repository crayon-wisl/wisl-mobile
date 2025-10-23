package com.crayon.wisl.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.*

/* ──────────────────────────────────────────────────────────────── */
/*  데이터 모델                                                      */
/* ──────────────────────────────────────────────────────────────── */

data class FundingDetail(
    val id: String,
    val imageRes: Int,
    val category: String,         // 예: "굿즈"
    val title: String,
    val summary: String,
    val author: String,
    val raised: Int,              // 모인금액(원)
    val percent: Int,             // 달성률(%)
    val supporters: Int,          // 후원자 수
    val goal: Int,                // 목표금액(원)
    val period: String,           // "2025.08.29 ~"
    val billing: String,          // "목표금액 달성 시 2025.10.29 결제 진행"
    val shippingStart: String     // "2025.11.05"
)

fun sampleFundingDetail() = FundingDetail(
    id = "fd-1",
    imageRes = R.drawable.ic_temp_image3,
    category = "굿즈",
    title = "둥근 둥근 티셔츠 판매 첫 프로젝트",
    summary = "둥근이의 둥글고, 큰 성장을 목표로 티셔츠를 판매합니다.\n많은 관심 부탁드립니다!! 이번이 첫번째 프로젝트",
    author = "둥그니 아내",
    raised = 25_746_400,
    percent = 65,
    supporters = 416,
    goal = 1_000_000,
    period = "2025.08.29 ~",
    billing = "목표금액 달성 시 2025.10.29 결제 진행",
    shippingStart = "2025.11.05"
)

/* ──────────────────────────────────────────────────────────────── */
/*  상세 화면                                                         */
/* ──────────────────────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundingDetailScreen(
    detail: FundingDetail,
    onBack: () -> Unit = {},
    onSupportClick: (RewardSelection) -> Unit = {}
) {
    var tabIndex by remember { mutableStateOf(0) }
    var showSheet by remember { mutableStateOf(false) }
    var selectedRewardId by remember { mutableStateOf<String?>(null) }
    var selectedQty by remember { mutableStateOf(1) }
    // 문의 입력창(오버레이) 상태
    var composerOpen by remember { mutableStateOf(false) }
    var composerText by remember { mutableStateOf("") }
    var composerSecret by remember { mutableStateOf(false) }
    var composerPw by remember { mutableStateOf<String?>(null) }
    var showComposerPwDialog by remember { mutableStateOf(false) }
    val keyboardOpen = rememberKeyboardOpenState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val rewardOptions = remember {
        listOf(
            RewardOption(
                id = "donation",
                title = "1,000원 +",
                subtitle = "선물 없이 후원하기",
                items = emptyList(),
                price = 1_000,
                selectedCount = 2
            ),
            RewardOption(
                id = "set1",
                title = "26,500원 +",
                subtitle = "첫 번째 꾸러미",
                items = listOf("둥근 티셔츠 (x1)", "둥근 스티커 (x1)"),
                price = 26_500,
                selectedCount = 332
            ))
    }

    LaunchedEffect(composerOpen) {
        if (!composerOpen) {
            composerText = ""
            composerSecret = false
            composerPw = null
            showComposerPwDialog = false
        }
    }
    LaunchedEffect(tabIndex) { composerOpen = false }

    Scaffold(
        containerColor = White,
        bottomBar = {
            DetailBottomBar(
                buttonText = "후원하기",
                onButtonClick =
                {
                    showSheet = true
                }
            )
        }
    ) { inner ->

        when (tabIndex) {
            // 1) 문의 탭: LazyColumn으로 직접 InquiryItem 그리기
// ── tabIndex == 1 분기만 교체 ───────────────────────────────────
            1 -> {
                val layoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
                val effectiveBottom = if (keyboardOpen) 0.dp else inner.calculateBottomPadding()
                val composerBottomSpace = if (composerOpen) 88.dp else 16.dp
                val listState = rememberLazyListState()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(White)
                        .padding(
                            start = inner.calculateLeftPadding(layoutDir),
                            top = inner.calculateTopPadding(),
                            end = inner.calculateRightPadding(layoutDir),
                            bottom = effectiveBottom
                        )
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = composerBottomSpace)
                    ) {
                        // 1) 헤더
                        item { FundingHeader(detail) }

                        // 2) 작성자 카드
                        item {
                            Spacer(Modifier.height(12.dp))
                            AuthorCard() }

                        // 3) 구분선 + 탭
                        item {
                            Spacer(Modifier.height(20.dp))
                            HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
                        }
                        item { DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it }) }

                        // 4) 문의 리스트
                        val demo = listOf(
                            Inquiry("1","송진우", R.drawable.ic_temp_image2, "이게 팔려요????", "1일 전", "2025.10.18", false, null),
                            Inquiry("2","송진우", R.drawable.ic_temp_image2, "비밀글입니다.", "1일 전", "2025.10.18", true, "1234")
                        )
                        items(demo, key = { it.id }) { inquiry ->
                            val canRead = !inquiry.isSecret || (inquiry.password4 != null && inquiry.password4 == composerPw)
                            Spacer(Modifier.height(10.dp))
                            InquiryItem(
                                item = inquiry,
                                canRead = canRead,
                                onSecretClick = { if (inquiry.isSecret) showComposerPwDialog = true },
                                onMenuClick = {},
                                onReplyClick = {}
                            )
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = Color(0xFFF4F4F4), modifier = Modifier.height(1.dp).fillMaxWidth())

                        }

                        // 필요하면 바닥 여유 공간
                        item { Spacer(Modifier.height(4.dp)) }
                    }

                    // 스크림
                    if (composerOpen) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { composerOpen = false }
                        )
                    }

                    // 입력창(오버레이)
                    if (composerOpen) {
                        InquiryComposerBar(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .imePadding(),
                            text = composerText,
                            onTextChange = { composerText = it },
                            secret = composerSecret,
                            onLockClick = {
                                if (composerSecret) { composerSecret = false; composerPw = null }
                                else { showComposerPwDialog = true }
                            },
                            onSend = {
                                composerText = ""; composerSecret = false; composerPw = null
                                composerOpen = false
                            }
                        )
                    }

                    // 비번 설정/입력 다이얼로그
                    if (showComposerPwDialog) {
                        SetPasswordDialog(
                            onDismiss = { showComposerPwDialog = false },
                            onConfirm = { typed ->
                                composerPw = typed; composerSecret = true; showComposerPwDialog = false
                            }
                        )
                    }

                    // FAB
                    if (!composerOpen) {
                        androidx.compose.material3.FloatingActionButton(
                            onClick = { composerOpen = true },
                            containerColor = Main_Navy,
                            contentColor = White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp, 20.dp)
                        ) {
                            Icon(painterResource(R.drawable.ic_send), contentDescription = "문의 작성")
                        }
                    }
                }
            }


            // 0, 2: 일반 스크롤
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(White)
                        .padding(inner),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // 상단 헤더
                    item { FundingHeader(detail = detail) }

                    // 작성자 카드
                    item {
                        Spacer(Modifier.height(12.dp))
                        AuthorCard()
                    }

                    // 탭 & 인디케이터
                    item {
                        Spacer(Modifier.height(20.dp))
                        HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
                    }
                    item { DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it }) }

                    // 탭 컨텐츠
                    when (tabIndex) {
                        0 -> { // 기획
                            item{Spacer(Modifier.height(8.dp))}
                            val pdfs: List<PdfSource> = listOf()
                            item{PdfListViewer(sources = pdfs)}
                        }
                        2 -> { // 업데이트
                            items(sampleUpdates, key = { it.id }) { up ->
                                UpdateItem(up)
                            }
                            item { Spacer(Modifier.height(84.dp)) }
                        }
                    }
                }
            }
        }
    }

    // 필요시 모달
    if (showSheet) {
        RewardSelectSheet(
            options = rewardOptions,
            selectedId = selectedRewardId,
            qty = selectedQty,
            onSelect = { id ->
                if (selectedRewardId != id) selectedQty = 1
                selectedRewardId = id
            },
            onQtyChange = { selectedQty = maxOf(1, it) },
            onConfirm = {
                val chosen = rewardOptions.first { it.id == selectedRewardId }
                showSheet = false
                onSupportClick(RewardSelection(chosen, selectedQty))
            },
            onClose = { showSheet = false },
            onResetSelection = {
                selectedRewardId = null
                selectedQty = 1
            }
        )
    }
}


/* ──────────────────────────────────────────────────────────────── */
/*  헤더 블록: 큰 이미지 + 카테고리 + 타이틀 + 요약 + 펀딩요약          */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun FundingHeader(detail: FundingDetail) {
    Column(Modifier.padding(bottom = 8.dp)) {

        // 히어로 이미지 (파란 보더)
        Image(
            painter = painterResource(detail.imageRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp),
            contentScale = ContentScale.FillBounds
        )

        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(10.dp))
            SectionLabel(text = detail.category)
            Spacer(Modifier.height(8.dp))
            Text(detail.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
            Spacer(Modifier.height(10.dp))
            Text(
                detail.summary,
                fontSize = 15.sp, color = Gray_01, fontWeight = FontWeight.Medium,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 21.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
            Spacer(Modifier.height(14.dp))
            Text("모인금액", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF474242))
            Spacer(Modifier.height(2.dp))
            FundingSummaryBlock(
                raised = detail.raised,
                percent = detail.percent,
                supporters = detail.supporters,
                goal = detail.goal,
                period = detail.period,
                billing = detail.billing,
                shippingStart = detail.shippingStart
            )
        }
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), color = LLightGray, thickness = 1.dp)
        Spacer(Modifier.height(6.dp))
        Column(Modifier.padding(horizontal = 18.dp))  {
            SummaryRow("목표금액", "%,d원".format(detail.goal))
            SummaryRow("펀딩 기간", detail.period)
            SummaryRow("결제", detail.billing)
            SummaryRow("예상 발송 시작일", detail.shippingStart)
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), color = LLightGray, thickness = 1.dp)
    }
}

@Composable
private fun FundingSummaryBlock(
    raised: Int,
    percent: Int,
    supporters: Int,
    goal: Int,
    period: String,
    billing: String,
    shippingStart: String
) {
    Column {

        // 모인금액 / 퍼센트
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "%,d원".format(raised),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Black
            )
            Text(
                text = "${percent}%",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Red
            )
        }

        Spacer(Modifier.height(5.dp))

        // 진행바
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = Red,
            trackColor = Light_Gray,
        )

        Spacer(Modifier.height(8.dp))

        // ⬇프로필 3개 + "416명의 후원자가 있습니다."
        Row(verticalAlignment = Alignment.CenterVertically) {
            val avatars = listOf(
                R.drawable.ic_temp_image,     // 실제 후원자 아바타로 교체
                R.drawable.ic_temp_image2,
                R.drawable.ic_temp_image3
            )
            avatars.forEachIndexed { i, res ->
                Box(Modifier.offset(x = -(i*10).dp)) { // overlap을 줄여서 이미지가 잘리지 않도록 함
                    Image(
                        painter = painterResource(res),
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, White, CircleShape)
                            .fillMaxSize(), // 사이즈 고정
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(Modifier.width(10.dp))

            // 숫자만 빨간색
            val text = buildAnnotatedString {
                withStyle(SpanStyle(color = Red, fontWeight = FontWeight.Medium, fontSize = 13.sp)) {
                    append("$supporters")
                }
                append("명의 후원자가 있습니다.")
            }
            Text(text = text, fontSize = 13.sp, color = Gray_01, fontWeight = FontWeight.Medium, modifier = Modifier.offset(x = (-25).dp))
        }


        Spacer(Modifier.height(13.dp))
    }
}


@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 왼쪽 라벨: 0.38
        Text(
            label,
            color = Black,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.3f)
        )

        // 오른쪽 값: 0.62, 왼쪽 정렬 + 살짝 안쪽으로
        Text(
            value,
            color = Black,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .weight(0.7f)
                .padding(start = 8.dp) // “중앙에서 살짝 왼쪽” 느낌
        )
    }
}


/* ──────────────────────────────────────────────────────────────── */
/*  탭                                                               */
/* ──────────────────────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTabs(tabIndex: Int, onChange: (Int) -> Unit) {
    val tabs = listOf("기획", "문의", "업데이트")

    TabRow(
        selectedTabIndex = tabIndex,
        containerColor = White,
        contentColor = Dark_Navy_01,
        divider = {
            HorizontalDivider(
                Modifier.offset(y = (-1).dp),
                thickness = 1.dp,
                color = Color(0xFFF4F4F4)
            )
        },
        indicator = { tabPositions ->
            val current = tabPositions[tabIndex]
            Box(
                Modifier
                    .tabIndicatorOffset(current)
                    .padding(horizontal = current.width * 0.075f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Dark_Navy_01)
            )
        }
    ) {
        tabs.forEachIndexed { i, title ->
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                Tab(
                    selected = tabIndex == i,
                    onClick = { onChange(i) },
                    interactionSource = remember { MutableInteractionSource() },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (tabIndex == i) FontWeight.Bold else FontWeight.Medium,
                            color = if (tabIndex == i) Dark_Navy_01 else Gray_01
                        )
                    }
                )
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  업데이트 탭                                                       */
/* ──────────────────────────────────────────────────────────────── */

data class UpdatePost(
    val id: String,
    val author: String,
    val avatarRes: Int,
    val timeAgo: String,
    val title: String,
    val body: String,
    val imageRes: Int?
)

private val sampleUpdates = listOf(
    UpdatePost(
        id = "u1",
        author = "둥그니 아내",
        avatarRes = R.drawable.ic_temp_image,
        timeAgo = "1일 전",
        title = "🎁2000% 달성 감사 얼리버드 이벤트 수정 공지🎁",
        body = "8월 31일 오픈 예정했던 둥근 티셔츠 랜덤 증정 이벤트가 ...",
        imageRes = R.drawable.ic_temp_image3
    )
)

@Composable
private fun UpdateItem(up: UpdatePost) {
    var expanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(up.avatarRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(up.author, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Black)
                Text(up.timeAgo, fontSize = 10.sp, color = Color(0xFF898989), fontWeight = FontWeight.Medium)
            }
            Box {
                Surface(shape = RoundedCornerShape(6.dp), color = LLightGray) {
                    IconButton(onClick = { expanded = true }, modifier = Modifier.size(22.dp)) {
                        Icon(painterResource(R.drawable.ic_threepoint), contentDescription = "메뉴", tint = Main_Navy)
                    }
                }
                androidx.compose.material3.DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = Color.Transparent,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = Color.White,
                        border = BorderStroke(0.5.dp, Dark_Navy_01)
                    ) {
                        Column {
                            PressableMenuItem("수정", topRounded = true, bottomRounded = false) { expanded = false }
                            HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)
                            PressableMenuItem("삭제", topRounded = false, bottomRounded = true) { expanded = false }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(up.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Black,
            style = TextStyle(
                platformStyle = PlatformTextStyle(false),
                lineHeight = 15.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            ))
        Spacer(Modifier.height(18.dp))
        Text(up.body, color = Black, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            style = TextStyle(
                platformStyle = PlatformTextStyle(false),
                lineHeight = 14.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            ))
    }
    Column{
        if (up.imageRes != null) {
            Spacer(Modifier.height(12.dp))
            Image(
                painter = painterResource(up.imageRes),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = LLightGray, thickness = 1.dp, modifier = Modifier.fillMaxWidth())
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  문의 탭 (재활용)                                                  */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun InquirySection(
    list: List<Inquiry>,
    onReplyClick: (Inquiry) -> Unit = {},
    onMenuClick: (Inquiry) -> Unit = {},
    onSend: (text: String, isSecret: Boolean, password4: String?) -> Unit = { _,_,_ -> },
    drawOverlayInside: Boolean = true,
    onRequestOpenComposer: () -> Unit = {},
    onRequestCloseComposer: () -> Unit = {}
) {
    var composerOpen by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var composerSecret by remember { mutableStateOf(false) }
    var composerPw by remember { mutableStateOf<String?>(null) }
    var showComposerPwDialog by remember { mutableStateOf(false) }
    var needPwFor by remember { mutableStateOf<Inquiry?>(null) }
    val unlocked = remember { mutableStateMapOf<String, Boolean>() }

    val composerBottomSpace = if (composerOpen) 88.dp else 16.dp

    Box(Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = composerBottomSpace)
        ) {
            items(list, key = { it.id }) { q ->
                val canRead = !q.isSecret || unlocked[q.id] == true
                InquiryItem(
                    item = q,
                    canRead = canRead,
                    onSecretClick = { if (q.isSecret && !canRead) needPwFor = q },
                    onMenuClick = { onMenuClick(q) },
                    onReplyClick = { onReplyClick(q) }
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFF4F4F4), modifier = Modifier.height(1.dp).fillMaxWidth())
                Spacer(Modifier.height(20.dp))
            }
        }

        if (drawOverlayInside) {
            if (composerOpen) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { composerOpen = false }
                )
            }
            if (composerOpen) {
                InquiryComposerBar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .imePadding(),
                    text = text,
                    onTextChange = { text = it },
                    secret = composerSecret,
                    onLockClick = {
                        if (composerSecret) { composerSecret = false; composerPw = null }
                        else { showComposerPwDialog = true }
                    },
                    onSend = {
                        if (text.isNotBlank()) {
                            onSend(text.trim(), composerSecret, composerPw)
                            text = ""; composerSecret = false; composerPw = null; composerOpen = false
                        }
                    }
                )
            }
            if (!composerOpen) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = { composerOpen = true },
                    containerColor = Main_Navy,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp, 20.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_send), contentDescription = "문의 작성")
                }
            }
        }
    }

    if (needPwFor != null) {
        PasswordDialog(
            onDismiss = { needPwFor = null },
            onConfirm = { typed ->
                val target = needPwFor!!
                if (target.password4 != null && typed == target.password4) {
                    unlocked[target.id] = true
                    needPwFor = null
                }
            }
        )
    }
    if (showComposerPwDialog) {
        SetPasswordDialog(
            onDismiss = { showComposerPwDialog = false },
            onConfirm = { typed ->
                composerPw = typed; composerSecret = true; showComposerPwDialog = false
            }
        )
    }
}

@Composable
private fun InquiryItem(
    item: Inquiry,
    canRead: Boolean,
    onSecretClick: () -> Unit,
    onMenuClick: () -> Unit,
    onReplyClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(item.avatarRes),
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.author, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Black,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(false),
                        lineHeight = 14.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    )
                )
                if (item.isSecret && !canRead) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "비밀글입니다.", color = Gray_01, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                } else {
                    Spacer(Modifier.height(1.dp))
                    Text(
                        item.content, color = Black, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.isSecret && !canRead) {
                        // 오른쪽 비움
                    } else {
                        Text(
                            item.timeAgo, fontSize = 10.sp, color = Color(0xFF898989), fontWeight = FontWeight.Medium,
                            style = TextStyle(platformStyle = PlatformTextStyle(false), lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                ))
                        )
                        Text(
                            "답변하기",
                            color = Dark_Navy_01,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { onReplyClick() }.offset(x = 20.dp),
                            style = TextStyle(platformStyle = PlatformTextStyle(false), lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                ))
                        )
                    }
                }
            }

            if (item.isSecret && !canRead) {
                Surface(color = White) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 22.dp) {
                        IconButton(onClick = onSecretClick, modifier = Modifier.size(22.dp)) {
                            Icon(
                                painter = painterResource(R.drawable.ic_lock_filled),
                                contentDescription = "비밀글",
                                tint = Main_Navy
                            )
                        }
                    }
                }
            } else {
                Box(Modifier.wrapContentSize()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = LLightGray) {
                        IconButton(onClick = { expanded = true }, modifier = Modifier.size(22.dp)) {
                            Icon(painterResource(R.drawable.ic_threepoint), contentDescription = "메뉴", tint = Main_Navy)
                        }
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = Color.Transparent,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp
                    ) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = Color.White,
                            border = BorderStroke(0.5.dp, Dark_Navy_01)
                        ) {
                            Column {
                                PressableMenuItem("수정", topRounded = true, bottomRounded = false) { expanded = false }
                                HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)
                                PressableMenuItem("삭제", topRounded = false, bottomRounded = true) { expanded = false }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  공용 위젯                                                         */
/* ──────────────────────────────────────────────────────────────── */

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
            .background(if (pressed) Dark_Navy_01 else Color.White)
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
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (pressed) Color.White else Dark_Navy_01,
            style = TextStyle(
                platformStyle = PlatformTextStyle(false),
                lineHeight = 13.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}

@Composable
private fun InquiryComposerBar(
    modifier: Modifier = Modifier,
    text: String,
    onTextChange: (String) -> Unit,
    secret: Boolean,
    onLockClick: () -> Unit,
    onSend: () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(28.dp)),
        color = Color.Transparent
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(72.dp))
                .background(LLightGray)
                .padding(vertical = 2.dp)
                .padding(start = 17.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = LocalTextStyle.current.copy(
                    color = Black, fontSize = 15.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 16.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                ),
                cursorBrush = SolidColor(Main_Navy),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (text.isEmpty()) Text(
                        "내용을 입력해주세요.", color = Gray_01, fontSize = 15.sp,
                        style = TextStyle(platformStyle = PlatformTextStyle(false),
                            lineHeight = 15.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                    inner()
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )

            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 30.dp) {
                IconButton(onClick = onLockClick, modifier = Modifier.size(24.dp)) {
                    Icon(
                        painter = painterResource(if (secret) R.drawable.ic_lock_filled else R.drawable.ic_lock_open),
                        contentDescription = null,
                        tint = Main_Navy,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onSend, modifier = Modifier.size(36.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_send),
                        contentDescription = "보내기",
                        tint = Main_Navy,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var typed by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { if (typed.length == 4) onConfirm(typed) }) { Text("확인", color = Main_Navy) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } },
        title = { Text("비밀글 보기") },
        text = {
            Column {
                Text("비밀번호 4자리를 입력하세요.")
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = typed,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) typed = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = { Icon(painterResource(R.drawable.ic_lock_filled), null, tint = Main_Navy) }
                )
            }
        }
    )
}

@Composable
private fun SetPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var typed by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { if (typed.length == 4) onConfirm(typed) }, enabled = typed.length == 4) {
                Text("완료", color = Main_Navy)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } },
        title = { Text("비밀번호 설정") },
        text = {
            OutlinedTextField(
                value = typed,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) typed = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                trailingIcon = { Icon(painterResource(R.drawable.ic_lock_filled), null, tint = Main_Navy) },
                placeholder = { Text("4자리 숫자") }
            )
        }
    )
}

/* 하단 바 */
@Composable
private fun DetailBottomBar(
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Surface(color = White, shadowElevation = 8.dp) {
        Column {
            HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 0.5.dp, color = Main_Navy)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(23.dp)
                ) {
                    BottomAction(icon = R.drawable.ic_heart_empty, label = "132")
                    BottomAction(icon = R.drawable.ic_share, label = "32")
                }
                Spacer(Modifier.width(26.dp))
                Box(modifier = Modifier.weight(1f).padding(top = 3.dp, bottom = 9.dp)) {
                    Button(
                        onClick = onButtonClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy, contentColor = White),
                        shape = RoundedCornerShape(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(buttonText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomAction(icon: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(painter = painterResource(icon), contentDescription = null, tint = Light_Gray_03, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Gray_01)
    }
}

/* 라벨/유틸 */
@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text = text, color = Color(0xFF474242), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = modifier)
}

/* ──────────────────────────────────────────────────────────────── */
/*  바텀시트 탭 (재활용)                                                  */
/* ──────────────────────────────────────────────────────────────── */

// 리워드(선물) 옵션 모델
data class RewardOption(
    val id: String,
    val title: String,
    val subtitle: String?,
    val items: List<String>,
    val price: Int,
    val selectedCount: Int = 0   // ← 이 줄 추가
)


// 바텀시트에서 선택한 결과
data class RewardSelection(
    val option: RewardOption,
    val quantity: Int
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RewardSelectSheet(
    options: List<RewardOption>,
    selectedId: String?,
    qty: Int,
    onSelect: (String) -> Unit,
    onQtyChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
    onResetSelection: () -> Unit,     // ← 닫힐 때 선택 초기화 콜백(부모에서 selected=null, qty=1)
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 열리면 항상 Expanded
    LaunchedEffect(Unit) { sheetState.expand() }

    // 드래그로 내려가 Hidden되면도 초기화 보장
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.currentValue }.collect { value ->
            if (value == SheetValue.Hidden) onResetSelection()
        }
    }

    // 상태바 높이(dp)만큼 상단에서 멈추도록
    val density = LocalDensity.current
    val statusBarDp = with(density) {
        WindowInsets.statusBarsIgnoringVisibility.getTop(this).toDp()
    }

    ModalBottomSheet(
        onDismissRequest = {
            onResetSelection()   // 닫힐 때 선택 초기화
            onClose()
        },
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null      // 기본 일자 바 제거
    ) {
        // 전체 시트 높이를 "화면 - 상태바"로 제한
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .imePadding()
        ) {
            val allowedMax = (maxHeight - statusBarDp).coerceAtLeast(0.dp)

            Column(
                Modifier
                    .heightIn(max = allowedMax)
                    .fillMaxWidth()
            ) {
                // 상단 V자 핸들(아이콘 탭 시 닫기+초기화)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp).padding(bottom = 4.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_down_arrow),
                        contentDescription = "접기",
                        tint = Main_Navy,
                        modifier = Modifier
                            .size(46.dp)
                            .offset(y = (-10).dp)
                            .clickable {
                                onResetSelection()
                                onClose()
                            }
                    )
                }

                // 옵션 리스트(아이템이 적어도 스크롤 영역은 유지)
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(options, key = { it.id }) { opt ->
                        RewardOptionCard(          // ← 너가 가진 카드/스테퍼 컴포넌트
                            option = opt,
                            selected = (opt.id == selectedId),
                            qty = qty,
                            onSelect = {
                                if (selectedId != opt.id) onQtyChange(1) // 다른 옵션 선택 시 수량 1로
                                onSelect(opt.id)
                            },
                            onQtyChange = { onQtyChange(it.coerceAtLeast(1)) }
                        )
                        HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.dp)
                    }
                }

                // 선택했을 때만 하단 CTA 노출
                AnimatedVisibility(visible = selectedId != null) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .navigationBarsPadding()
                    ) {
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Main_Navy,
                                contentColor = White
                            )
                        ) {
                            Text("후원하기", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}





@Composable
private fun RewardOptionCard(
    option: RewardOption,
    selected: Boolean,
    qty: Int,
    onSelect: () -> Unit,
    onQtyChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onSelect() }
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(18.dp).border(width = 1.dp, color = Main_Navy)) {
                    drawCircle(
                        color = if (selected) Main_Navy else White,
                        radius = size.minDimension / 2
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // ▼ 드롭다운 화살표
                        Icon(
                            painter = painterResource(R.drawable.ic_down_arrow_category),
                            contentDescription = null,
                            tint = Main_Navy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))

                        // 선택 개수
                        Text(
                            "${option.selectedCount}개 선택",
                            color = Dark_Navy_01,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(option.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Black)
                    option.subtitle?.let {
                        Spacer(Modifier.height(1.dp))
                        Text(it, fontSize = 10.sp, color = Black)
                    }
                }
            }
            if (option.items.isNotEmpty()) {
                Column(Modifier.padding(start = 28.dp)) {
                    option.items.forEach {
                        Text("• $it", fontSize = 13.sp, color = Color(0xFF666666))
                    }
                }
            }
        }

        if (selected) {
            QuantityStepperPill( // 아래 컴포넌트
                value = qty,
                onChange = onQtyChange,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
private fun QuantityStepperPill(
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        color = Color(0xFFF6F7F9)       // 스샷과 유사한 연회색
    ) {
        Row(
            Modifier
                .defaultMinSize(minWidth = 112.dp, minHeight = 42.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "−",
                fontSize = 20.sp,
                color = Color(0xFF6B6B6B),
                modifier = Modifier
                    .clickable { if (value > min) onChange(value - 1) }
                    .padding(6.dp)
            )
            Text(
                "$value",
                fontSize = 18.sp,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 28.dp)
            )
            Text(
                "+",
                fontSize = 20.sp,
                color = Main_Navy,
                modifier = Modifier
                    .clickable { onChange(value + 1) }
                    .padding(6.dp)
            )
        }
    }
}

