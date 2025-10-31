package com.crayon.wisl.ui.screens

import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.crayon.wisl.R
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.CommentRegisterResponse
import com.crayon.wisl.data.response.FundingDetailResponse
import com.crayon.wisl.data.response.FundingNoticeResponse
import com.crayon.wisl.data.response.FundingState
import com.crayon.wisl.navigation.FundingCheckout
import com.crayon.wisl.ui.theme.*
import com.crayon.wisl.viewmodel.FundingDetailViewModel

/* ──────────────────────────────────────────────────────────────── */
/*  데이터 모델                                                      */
/* ──────────────────────────────────────────────────────────────── */

data class FundingDetailUi(
    // 기본
    val id: Long,
    val title: String,
    val content: String,

    // 파일/이미지
    val fundingFile: String?,
    val thumbnailImage: String?,

    // 분류/상태/시간
    val categoryDisplayName: String,  // 예: "디지털·IT"
    val categoryRaw: Category,        // 원본 enum도 함께 보존
    val status: FundingState,
    val createdAtDisplay: String,     // yyyy.MM.dd
    val createdAtRaw: String,

    // 금액/진행률/기간
    val targetAmount: Long,
    val curAmount: Long,
    val targetPercent: Int,           // 0~100 가정(서버가 보장)
    val fundingStartDateDisplay: String,
    val fundingEndDateDisplay: String,
    val paymentDateDisplay: String,
    val deliveryDateDisplay: String,

    // 작성자(주최) 정보
    val ownerId: Long,
    val ownerName: String,
    val ownerDescription: String?,
    val ownerImage: String?,

    // 좋아요
    val likeCount: Int,
    val userLiked: Boolean
)
/* ──────────────────────────────────────────────────────────────── */
/*  상세 화면                                                         */
/* ──────────────────────────────────────────────────────────────── */

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundingDetailScreen(
    fundingId: Long,
    navController: NavController,
    onBack: () -> Unit = {},
    onSupportClick: (List<RewardSelection>) -> Unit = {}
) {

    val vm: FundingDetailViewModel = hiltViewModel()
    val state by vm.state.collectAsState()

    LaunchedEffect(fundingId) {
        vm.loadDetail(fundingId)
        vm.refreshComments(fundingId)
        vm.refreshNotices(fundingId)
    }

    val ui = remember(state.item) { state.item?.toUi() }
    var tabIndex by remember { mutableStateOf(0) }
    var showSheet by remember { mutableStateOf(false) }

    var composerOpen by remember { mutableStateOf(false) }
    var composerText by remember { mutableStateOf("") }
    var composerSecret by remember { mutableStateOf(false) }
    var composerPw by remember { mutableStateOf<String?>(null) }
    var showComposerPwDialog by remember { mutableStateOf(false) }
    var replyToCommentId by remember { mutableStateOf<Long?>(null) }   // 대댓글 대상
    var editTargetId by remember { mutableStateOf<Long?>(null) }       // ✨ 수정 대상 ID
    val keyboardOpen = rememberKeyboardOpenState()
    val unlockedSecretIds = remember { mutableStateSetOf<Long>() }

    LaunchedEffect(composerOpen) {
        if (!composerOpen) {
            composerText = ""
            composerSecret = false
            composerPw = null
            replyToCommentId = null
            editTargetId = null   // ✨ 수정 상태 초기화
            showComposerPwDialog = false
        }
    }
    LaunchedEffect(tabIndex) { composerOpen = false }


    var selectedMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val rewardOptions = remember {
        listOf(
            RewardOption("donation","1,000원 +","선물 없이 후원하기", emptyList(), 1_000, selectedCount = 2),
            RewardOption("set1","26,500원 +","첫 번째 꾸러미", listOf("둥근 티셔츠 (x1)","둥근 스티커 (x1)"), 26_500, selectedCount = 332)
        )
    }

    Scaffold(
        containerColor = White,
        bottomBar = {
            DetailBottomBar(
                buttonText = "후원하기",
                onButtonClick = { showSheet = true },
                likeCount = state.likeCount,
                liked = state.liked,
                onLikeClick = { state.item?.id?.let(vm::toggleLike) }
            )
        },
        //  FAB은 스크롤 바깥(고정)
        floatingActionButton = {
            if (tabIndex == 1 && !composerOpen) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = { composerOpen = true },
                    containerColor = Main_Navy,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_send), contentDescription = "문의 작성")
                }
            }
        }
    ) { inner ->

        val layoutDir = LocalLayoutDirection.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(
                    start = inner.calculateLeftPadding(layoutDir),
                    top   = inner.calculateTopPadding(),
                    end   = inner.calculateRightPadding(layoutDir),
                    bottom = if(keyboardOpen) 0.dp else inner.calculateBottomPadding()   )
        ) {
            // ───────────── 스크롤 영역: 기존 그대로 ─────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // 헤더
                item {
                    if (ui != null) {
                        FundingHeader(detail = ui)
                    }
                }

                // 작성자 카드
                item { Spacer(Modifier.height(12.dp)); if (ui != null) {
                    ui.ownerDescription?.let { ui.ownerImage?.let { it1 ->
                        AuthorCard(false, ui.ownerName, it,
                            it1
                        )
                    } }
                }
                }

                // 탭 & 인디케이터
                item {
                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
                }
                item { DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it }) }

                // ⬇ 탭 “아래만” Crossfade (리스트만 그림)
                item {
                    Crossfade(targetState = tabIndex, label = "FundingTabCrossfade") { currentTab ->
                        when (currentTab) {
                            // 0) 기획
                            0 -> {
                                Column(Modifier.fillMaxWidth()) {
                                    Spacer(Modifier.height(8.dp))
                                    val pdfs: List<PdfSource> = state.item?.fundingFile?.let { fileUrl ->
                                        val fullUrl = if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
                                            fileUrl
                                        } else {
                                            "http://prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com/$fileUrl"
                                        }
                                        listOf(PdfSource.Remote(fullUrl))
                                    } ?: run {
                                        emptyList()
                                    }

                                    if (pdfs.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("PDF 파일이 없습니다", color = Gray_01, fontSize = 14.sp)
                                        }
                                    } else {
                                        PdfListViewer(sources = pdfs)
                                    }
                                }
                            }
                            // 1) 문의 — ❗여기서는 리스트만! (입력창/스크림 없음)
                            // Crossfade 내부 when (currentTab)
// 1 -> 문의 탭
                            1 -> {
                                // 리스트만 그림: Proposal의 InquirySection 패턴 차용
                                Column(Modifier.fillMaxWidth()) {
                                    val myUserId by vm.currentUserId.collectAsState()
                                    val plannerOwnerId = state.item?.fundingOwner?.id  // 펀딩 주최자 ID

                                    val flatInquiries = remember(state.comments, myUserId, plannerOwnerId) {
                                        state.comments.mapNotNull { c ->
                                            val cid = c.commentId ?: return@mapNotNull null
                                            Inquiry(
                                                id = cid.toString(),
                                                idLong = cid,
                                                parentId = c.parentId,
                                                author = c.userName ?: "익명",
                                                avatarRes = R.drawable.ic_temp_image2,
                                                content = c.comment.orEmpty(),
                                                timeAgo = c.createdAt ?: "",
                                                dateBadge = (c.createdAt ?: "").take(10),
                                                isSecret = (c.hasPassword == true),   // ✅ secret 대신 hasPassword
                                                password4 = null,
                                                isMine = (myUserId != null && myUserId == c.userId?.toString()),
                                                isPostOwner = (plannerOwnerId?.toString() == myUserId),
                                                depth = 0
                                            )
                                        }
                                    }

                                    val inquiries = remember(flatInquiries) { threadify(flatInquiries) }
                                    InquirySection(
                                        list = inquiries,
                                        drawOverlayInside = false,
                                        onRequestOpenComposer = { composerOpen = true },
                                        onRequestCloseComposer = { composerOpen = false },

                                        onReplyClick = { q ->
                                            replyToCommentId = q.idLong
                                            composerOpen = true
                                            editTargetId = null
                                        },

                                        onCheckPassword = { commentIdStr, password, onSuccess ->
                                            val cid = commentIdStr.toLongOrNull() ?: return@InquirySection
                                            vm.checkCommentPassword(cid, password) {
                                                unlockedSecretIds += cid
                                                onSuccess() // InquiryItem이 내용 펼치도록
                                            }
                                        },

                                        onEditComment = { commentIdStr ->
                                            val tgt = state.comments.firstOrNull { it.commentId?.toString() == commentIdStr }
                                            composerText   = tgt?.comment.orEmpty()        // ✅ String
                                            composerSecret = tgt?.hasPassword == true
                                            composerPw     = null
                                            editTargetId   = tgt?.commentId
                                            replyToCommentId = null
                                            composerOpen   = true
                                        },

                                        onDeleteComment = { commentIdStr ->
                                            commentIdStr.toLongOrNull()?.let { vm.deleteComment(it) }  // VM이 내부에서 갱신
                                        }
                                    )
                                }
                            }

                            // 2) 업데이트
                            2 -> {
                                Column(Modifier.fillMaxWidth()) {
                                    val authorName = state.item?.fundingOwner?.name ?: "운영팀"
                                    state.notices.forEach { notice ->
                                        UpdateItem(notice.toUpdatePost(authorName))
                                    }
                                    Spacer(Modifier.height(84.dp))
                                }
                            }
                        }
                    }
                }
            }

            // ───────────── 오버레이 영역: 스크롤 바깥, 고정 ─────────────
            if (tabIndex == 1 && composerOpen) {
                    InquiryComposerBar(
                        // …기존 UI props 그대로…
                        text = composerText,
                        onTextChange = { composerText = it },
                        secret = composerSecret,
                        onLockClick = {
                            if (composerSecret) { composerSecret = false; composerPw = null }
                            else { showComposerPwDialog = true }
                        },
                        onSend = {
                            val text = composerText.trim()
                            if (text.isEmpty()) return@InquiryComposerBar

                            if (editTargetId != null) {
                                // ✨ 수정: VM에 newText만 보냄 (onSuccess 없음)
                                vm.updateComment(
                                    commentId = editTargetId!!,
                                    newText = text
                                )
                            } else {
                                // ✨ 등록: VM이 내부에서 refreshComments 호출
                                vm.postComment(
                                    fundingId = fundingId,
                                    text = text,
                                    password4 = if (composerSecret) composerPw else null,
                                    parentId = replyToCommentId
                                )
                            }

                            // 입력창/상태 초기화
                            composerText = ""
                            composerSecret = false
                            composerPw = null
                            replyToCommentId = null
                            editTargetId = null
                            composerOpen = false
                        }
                    )
                }

// 비번 입력 다이얼로그
                if (showComposerPwDialog) {
                    SetPasswordDialog(
                        onDismiss = { showComposerPwDialog = false },
                        onConfirm = { typed ->
                            composerPw = typed
                            composerSecret = true
                            showComposerPwDialog = false
                        }
                    )
                }

            }
    }

    // 하단 선택 시트(복수 선택 유지)
    if (showSheet) {
        RewardSelectSheet(
            options = rewardOptions,
            selectedMap = selectedMap,
            onToggleSelect = { id ->
                selectedMap = if (selectedMap.containsKey(id)) {
                    selectedMap - id
                } else {
                    selectedMap + (id to 1)
                }
            },
            onQtyChange = { id, qty ->
                selectedMap = selectedMap.toMutableMap().apply { put(id, qty) }
            },
            onConfirm = { selections ->
                showSheet = false
                onSupportClick(selections)
                navController.navigate(FundingCheckout)
            },
            onClose = { showSheet = false },
            onResetSelection = { selectedMap = emptyMap() }
        )
    }
}







/* ──────────────────────────────────────────────────────────────── */
/*  헤더 블록: 큰 이미지 + 카테고리 + 타이틀 + 요약 + 펀딩요약          */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun FundingHeader(detail: FundingDetailUi?) {
    Column(Modifier.padding(bottom = 8.dp)) {

        // 히어로 이미지 (파란 보더)
        if (detail != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(detail.thumbnailImage)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp),
                contentScale = ContentScale.Crop,
                // URL이 null/빈값이면 기본 이미지로
                placeholder = painterResource(R.drawable.ic_temp_image3),
                error = painterResource(R.drawable.ic_temp_image3),
                fallback = painterResource(R.drawable.ic_temp_image3)
            )
        }

        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(10.dp))
            if (detail != null) {
                SectionLabel(text = detail.categoryDisplayName)
            }
            Spacer(Modifier.height(8.dp))
            if (detail != null) {
                Text(detail.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
            }
            Spacer(Modifier.height(10.dp))
            if (detail != null) {
                Text(
                    detail.content,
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
            }
            Spacer(Modifier.height(14.dp))
            Text("모인금액", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF474242))
            Spacer(Modifier.height(2.dp))
            if (detail != null) {
                FundingSummaryBlock(
                    raised = detail.curAmount,                 // ← Long로 변경
                    percent = detail.targetPercent,
                    supporters = 3,                            // 상세엔 지원자 수 없음 → 0
                    goal = detail.targetAmount,                // ← Long
                    period = "${detail.fundingStartDateDisplay} ~ ${detail.fundingEndDateDisplay}",
                    billing = "목표금액 달성 시 ${detail.paymentDateDisplay} 결제 진행",
                    shippingStart = detail.deliveryDateDisplay
                )
            }
        }
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), color = LLightGray, thickness = 1.dp)
        Spacer(Modifier.height(6.dp))
        Column(Modifier.padding(horizontal = 18.dp))  {
            if (detail != null) {
                SummaryRow("목표금액", "%,d원".format(detail.targetAmount))
            }
            if (detail != null) {
                SummaryRow("펀딩 기간", "${detail.fundingStartDateDisplay} ~ ${detail.fundingEndDateDisplay}")
            }
            if (detail != null) {
                SummaryRow("결제", "목표금액 달성 시 ${detail.paymentDateDisplay} 결제 진행")
            }
            if (detail != null) {
                SummaryRow("예상 발송 시작일", detail.deliveryDateDisplay)
            }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), color = LLightGray, thickness = 1.dp)
    }
}

@Composable
private fun FundingSummaryBlock(
    raised: Long,
    percent: Int,
    supporters: Int,
    goal: Long,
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
    val imageRes: String? = null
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
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(up.imageRes)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.FillWidth,
                placeholder = painterResource(R.drawable.ic_temp_image3),
                error = painterResource(R.drawable.ic_temp_image3)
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
private fun InquiryItem(
    item: Inquiry,
    canRead: Boolean,
    onSecretClick: () -> Unit,
    onMenuClick: () -> Unit,
    onReplyClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val offsetPx = with(LocalDensity.current) { 20.dp.toPx() }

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
                            modifier = Modifier
                                .graphicsLayer { translationX = offsetPx }
                                .clickable(
                                indication = null, // 리플 제거
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onReplyClick() },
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
        title = { Text("비밀번호") },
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
    onButtonClick: () -> Unit,
    likeCount: Int,
    liked: Boolean,
    onLikeClick: () -> Unit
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
                    LikeAction(                      // 👈 하트 버튼 눌러서 API 호출
                        likeCount = likeCount,
                        liked = liked,
                        onToggle = onLikeClick
                    )
                    val context = LocalContext.current

                    BottomAction(
                        icon = R.drawable.ic_share,
                        label = "5",
                        onClick = {
                            val text = "이 펀딩을 같이 봐요! 🔗 https://kr.object.ncloudstorage.com/wisl-bucket/image/wisl_logo.png"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                                `package` = "com.kakao.talk"  // ✅ 카카오톡 전용
                            }

                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // 카카오톡이 없으면 일반 공유창으로 fallback
                                val fallback = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(fallback, "공유하기"))
                            }
                        }
                    )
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


/* 라벨/유틸 */
@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text = text, color = Color(0xFF474242), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = modifier)
}

/* ──────────────────────────────────────────────────────────────── */
/*  바텀시트 탭 (재활용)                                                  */
/* ──────────────────────────────────────────────────────────────── */

// 리워드(선물) 옵션 모델
// 리워드(선물) 옵션 모델
data class RewardOption(
    val id: String,
    val title: String,
    val subtitle: String?,
    val items: List<String>,
    val price: Int,
    val selectedCount: Int = 0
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
    selectedMap: Map<String, Int>,  // ✅ 여러 개 선택
    onToggleSelect: (String) -> Unit,
    onQtyChange: (String, Int) -> Unit,
    onConfirm: (List<RewardSelection>) -> Unit,
    onClose: () -> Unit,
    onResetSelection: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(Unit) { sheetState.expand() }

    // 드래그로 닫힐 때 초기화
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.currentValue }.collect { value ->
            if (value == SheetValue.Hidden) onResetSelection()
        }
    }

    val density = LocalDensity.current
    val statusBarDp = with(density) {
        WindowInsets.statusBarsIgnoringVisibility.getTop(this).toDp()
    }

    ModalBottomSheet(
        onDismissRequest = {
            onResetSelection()
            onClose()
        },
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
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
                // 상단 핸들
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 4.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_down_arrow),
                        contentDescription = "닫기",
                        tint = Main_Navy,
                        modifier = Modifier
                            .size(46.dp)
                            .offset(y = (-10).dp)
                            .clickable(
                                indication = null, // 리플 제거
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                onResetSelection()
                                onClose()
                            }
                    )
                }

                // 옵션 리스트
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(options, key = { it.id }) { opt ->
                        val selectedQty = selectedMap[opt.id] ?: 0
                        val selected = selectedQty > 0

                        RewardOptionCard(
                            option = opt,
                            selected = selected,
                            qty = selectedQty.coerceAtLeast(1),
                            onSelect = { onToggleSelect(opt.id) },
                            onQtyChange = { onQtyChange(opt.id, it.coerceAtLeast(1)) }
                        )

                        HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.dp)
                    }
                }

                // 하단 CTA (선택 항목 있을 때만 노출)
                AnimatedVisibility(visible = selectedMap.isNotEmpty()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .navigationBarsPadding()
                    ) {
                        Button(
                            onClick = {
                                val selectedList = options.mapNotNull { opt ->
                                    selectedMap[opt.id]?.let { qty ->
                                        RewardSelection(opt, qty)
                                    }
                                }
                                onConfirm(selectedList)
                            },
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
            .clickable(
                indication = null, //  리플 제거
                interactionSource = remember { MutableInteractionSource() }
            ) { onSelect() }
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(18.dp).border(width = 1.dp, color = Main_Navy, CircleShape).clip(
                    CircleShape)) {
                    drawCircle(
                        color = if (selected) Main_Navy else White,
                        radius = size.minDimension / 2
                    )
                }
                Spacer(Modifier.width(12.dp))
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
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 18.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )
                        )
                    }
                    Text(option.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Black,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 18.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ))
                    option.subtitle?.let {
                        Spacer(Modifier.height(1.dp))
                        Text(it, fontSize = 10.sp, color = Black, fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 18.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
                    }
                }
            }
            if (option.items.isNotEmpty()) {
                Column(Modifier.padding(start = 28.dp)) {
                    option.items.forEach {
                        Text("• $it", fontSize = 10.sp, color = Gray_01, fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 15.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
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
        shape = RoundedCornerShape(9.dp),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        color = LLightGray       // 스샷과 유사한 연회색
    ) {
        Row(
            Modifier
                .defaultMinSize(minWidth = 71.dp, minHeight = 28.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "−",
                fontSize = 13.sp,
                color = Gray_01,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable (
                        indication = null, // 🔹 리플 제거
                        interactionSource = remember { MutableInteractionSource() }
                    ){ if (value > min) onChange(value - 1) }
                    .padding(6.dp)
            )
            Text(
                "$value",
                fontSize = 13.sp,
                color = Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 28.dp),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "+",
                fontSize = 13.sp,
                color = Dark_Navy_01,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable (
                        indication = null, // 🔹 리플 제거
                        interactionSource = remember { MutableInteractionSource() }
                    ){ onChange(value + 1) }
                    .padding(6.dp)
            )
        }
    }
}

// 날짜 표기 유틸 (ISO_DATETIME/DATE 모두 대응, 실패 시 앞 10자리 하이픈→점)
@RequiresApi(Build.VERSION_CODES.O)
private fun String.toDisplayDate(): String = runCatching {
    java.time.LocalDateTime.parse(this, java.time.format.DateTimeFormatter.ISO_DATE_TIME)
        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd"))
}.recoverCatching {
    java.time.LocalDate.parse(this, java.time.format.DateTimeFormatter.ISO_DATE)
        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd"))
}.getOrElse {
    this.take(10).replace("-", ".")
}

// 응답 → 전체 UI 모델 매핑 (모든 필드 포함)
@RequiresApi(Build.VERSION_CODES.O)
private fun FundingDetailResponse.toUi(): FundingDetailUi = FundingDetailUi(
    id = id,
    title = title,
    content = content,

    fundingFile = fundingFile,
    thumbnailImage = thumbnailImage,

    categoryDisplayName = category.displayName, // 네 enum이 제공하는 한글명
    categoryRaw = category,
    status = status,
    createdAtDisplay = createdAt.toDisplayDate(),
    createdAtRaw = createdAt,

    targetAmount = targetAmount,
    curAmount = curAmount,
    targetPercent = targetPercent.coerceIn(0, 100),
    fundingStartDateDisplay = fundingStartDate.toDisplayDate(),
    fundingEndDateDisplay = fundingEndDate.toDisplayDate(),
    paymentDateDisplay = paymentDate.toDisplayDate(),
    deliveryDateDisplay = deliveryDate.toDisplayDate(),


    ownerId = fundingOwner.id,
    ownerName = fundingOwner.name,
    ownerDescription = fundingOwner.description,
    ownerImage = fundingOwner.image,

    likeCount = likeCount,
    userLiked = userLiked
)

@RequiresApi(Build.VERSION_CODES.O)
private fun FundingNoticeResponse.toUpdatePost(
    author: String = "운영팀" // 또는 state.item?.fundingOwner?.name ?: "운영팀"
): UpdatePost {
    return UpdatePost(
        id = id.toString(),
        author = author,
        avatarRes = R.drawable.ic_character_1, // 기본 프로필 이미지
        timeAgo = createdAt.toDisplayDate(),
        title = title,
        body = content,
        imageRes = this.pdfUrl// pdfUrl은 이미지 대신 버튼으로 열 수 있음
    )
}