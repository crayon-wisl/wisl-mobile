package com.crayon.wisl.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/* ──────────────────────────────────────────────────────────────── */
/*  상세 화면                                                         */
/* ──────────────────────────────────────────────────────────────── */

// ------------- PdfSource -------------
sealed class PdfSource {
    data class Remote(val url: String) : PdfSource()   // S3 presigned GET
    data class Local(val uri: Uri) : PdfSource()
}


// ------------- PDF 리스트 뷰어 -------------
@Composable
private fun PdfListViewer(sources: List<PdfSource>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        sources.forEach { src ->
            PdfViewer(
                source = src,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE7EAF0), RoundedCornerShape(12.dp))
            )
        }
    }
}

// ------------- PDF 단일 뷰어 -------------
@Composable
private fun PdfViewer(source: PdfSource, modifier: Modifier = Modifier) {
    when (source) {
        is PdfSource.Local -> {
            LocalPdfRenderer(
                uri = source.uri,
                modifier = modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE7EAF0), RoundedCornerShape(12.dp))
            )
        }
        is PdfSource.Remote -> {
            RemotePdfToLocal(
                url = source.url,
                modifier = modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE7EAF0), RoundedCornerShape(12.dp))
            )
        }
    }
}



/* ── Local: PdfRenderer로 모든 페이지 이미지 렌더링 ─────────────── */
@Composable
private fun LocalPdfRenderer(uri: Uri, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var bitmaps by remember(uri) { mutableStateOf<List<Bitmap>>(emptyList()) }
    // 렌더링 & 정리
    DisposableEffect(uri) {
        val cr = ctx.contentResolver
        val pfd: ParcelFileDescriptor? = cr.openFileDescriptor(uri, "r")
        val renderer = pfd?.let { PdfRenderer(it) }
        val rendered = mutableListOf<Bitmap>()
        try {
            if (renderer != null) {
                for (i in 0 until renderer.pageCount) {
                    val page = renderer.openPage(i)
                    val w = (page.width * 2)      // 해상도 배수
                    val h = (page.height * 2)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    rendered.add(bmp)
                }
            }
            bitmaps = rendered
        } finally {
            onDispose {
                renderer?.close()
                pfd?.close()
                rendered.forEach { it.recycle() }
            }
        }
        onDispose { /* 위 finally에서 정리됨 */ }
    }

    Column(
        modifier = modifier.background(Color.White)
    ) {
        bitmaps.forEach { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White),
                contentScale = ContentScale.FillWidth
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RemotePdfToLocal(url: String, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var cachedUri by remember(url) { mutableStateOf<Uri?>(null) }

    LaunchedEffect(url) {
        cachedUri = withContext(Dispatchers.IO) {
            val client = OkHttpClient()
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext null
                val file = File(ctx.cacheDir, "pdf-${url.hashCode()}.pdf")
                res.body?.byteStream()?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                // FileProvider 권장
                FileProvider.getUriForFile(
                    ctx,
                    "${ctx.packageName}.provider",
                    file
                )
            }
        }
    }

    if (cachedUri != null) {
        LocalPdfRenderer(uri = cachedUri!!, modifier = modifier)
    } else {
        // 로딩 플레이스홀더
        Box(
            modifier = modifier
                .background(Color(0xFFF5F7FA))
                .heightIn(min = 220.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalDetailScreen(
    item: ProposalItem,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableStateOf(0) }          // 0: 기획, 1: 문의, 2: 제안
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = White,
        bottomBar = {
            DetailBottomBar(
                onPropose = { showSheet = true }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(inner),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            /* 헤더(카테고리/상태) */
            item {
                HeaderBlock(item = item)
            }

            /* 작성자 카드 */
            item {
                AuthorCard()
            }

            /* 탭 */
            item {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
            }

            item {
                DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it })
            }

            /* 탭 컨텐츠 */
            when (tabIndex) {
                0 -> { // 기획: PDF(미리보기 자리)
                    item {
                        Spacer(Modifier.height(8.dp))
                        // 서버에서 받은 presigned GET URL 리스트로 교체해 사용
                        val pdfs: List<PdfSource> = listOf(
                        )
                        PdfListViewer(sources = pdfs)
                    }
                }
                1 -> { // 문의: 댓글 리스트
                    items(sampleComments) { c ->
                        CommentRow(c)
                    }
                    item { CommentInputBar() }
                }
                2 -> { // 제안: 기업 제안 리스트
                    items(sampleProposalsFromCompany) { p ->
                        CompanyProposalRow(p)
                    }
                    item { Spacer(Modifier.height(84.dp)) }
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
            ProposeSheet(
                onSubmit = { title, body ->
                    // TODO: 서버 전송
                    showSheet = false
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  헤더 블록: 카테고리/상태/제목/요약/좋아요·제안수                    */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun HeaderBlock(item: ProposalItem) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(text = item.category,  modifier = Modifier.offset(y = 6.dp))
            StatusChip(item.status)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Dark_Navy_01
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = item.summary,
            fontSize = 14.sp,
            color = Gray_01,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 21.sp, // 줄 간격 조절 (작을수록 촘촘)
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_heart_filled), null, tint = Main_Navy)
            Spacer(Modifier.width(6.dp))
            Text("522", fontWeight = FontWeight.SemiBold, color = Main_Navy, fontSize = 15.sp)
            Text("개 기업 제안 중", fontWeight = FontWeight.SemiBold, color = Black, fontSize = 15.sp)
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  작성자 카드                                                       */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun AuthorCard() {
    Surface(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp,
        color = White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 25.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ic_temp_image),
                contentDescription = null,
                modifier = Modifier
                    .size(57.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(18.dp))
            Column{
                Text("둥그니 아내", fontWeight = FontWeight.SemiBold, color = Dark_Navy_01, fontSize = 15.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    "제 둥그니는 둥글고 큰 성장을 목표로 하고 있답니다 ~ 탐내지마세요 ㅎㅎ~",
                    color = Gray_01,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeight = 18.sp, // 줄 간격 조절 (작을수록 촘촘)
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    )
                )
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  탭 및 컨텐츠                                                     */
/* ──────────────────────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTabs(tabIndex: Int, onChange: (Int) -> Unit) {
    val tabs = listOf("기획", "문의", "제안")

    TabRow(
        selectedTabIndex = tabIndex,
        containerColor = White,
        contentColor = Dark_Navy_01,
        divider = {
            // 회색 전체 라인
            HorizontalDivider(
                Modifier.offset(y = (-1).dp),
                thickness = 1.dp,
                color = Color(0xFFF4F4F4)
            )
        },
        indicator = { tabPositions ->
            val currentTab = tabPositions[tabIndex]
            Box(
                Modifier
                    .tabIndicatorOffset(currentTab)
                    .padding(horizontal = currentTab.width * 0.075f) // 전체 폭의 약 85%만큼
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


/* 문의 탭: 댓글 아이템 & 입력 */
data class Comment(val id: String, val author: String, val text: String, val timeAgo: String)

private val sampleComments = listOf(
    Comment("1", "송진우", "이거 팔려요????", "1일 전"),
    Comment("2", "송진우", "비밀글입니다.", "1일 전")
)

@Composable
private fun CommentRow(c: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Image(
            painter = painterResource(R.drawable.ic_character_1),
            contentDescription = null,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(1.dp, Black, CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(c.author, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
                Spacer(Modifier.width(8.dp))
                Text(c.timeAgo, fontSize = 12.sp, color = Gray_01)
            }
            Spacer(Modifier.height(6.dp))
            Text(c.text, color = Dark_Navy_01)
        }
        IconButton(onClick = { /* more */ }) {
            Icon(painterResource(R.drawable.ic_threepoint), contentDescription = null, tint = Gray_01)
        }
    }
}

@Composable
private fun CommentInputBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = "",
            onValueChange = { /*TODO*/ },
            modifier = Modifier.weight(1f),
            placeholder = { Text("문의 남길 것~~", color = Gray_01) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = { /* send */ }) {
            Icon(painterResource(R.drawable.ic_send), contentDescription = null, tint = Main_Navy)
        }
    }
}

/* 제안 탭: 기업 제안 리스트(간단) */
data class CompanyProposal(val id: String, val author: String, val title: String, val timeAgo: String, val status: String?)

private val sampleProposalsFromCompany = listOf(
    CompanyProposal("1","송진우","협업하실래요?","1일 전",null),
    CompanyProposal("2","최운수","여긴 제목입니다","3일 전",null),
    CompanyProposal("3","송진우","협업하실래요?","1일 전","거절")
)

@Composable
private fun CompanyProposalRow(p: CompanyProposal) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_character_1),
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, Black, CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(p.author, fontWeight = FontWeight.Bold, color = Dark_Navy_01)
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = Dark_Navy_03,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        p.title,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 13.sp,
                        style = TextStyle(platformStyle = PlatformTextStyle(false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(p.timeAgo, fontSize = 12.sp, color = Gray_01)
                if (p.status != null) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = Yellow_02,
                        contentColor = White,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            p.status,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────── */
/*  하단 바 + 모달 시트                                               */
/* ──────────────────────────────────────────────────────────────── */

@Composable
private fun DetailBottomBar(onPropose: () -> Unit) {
    Surface(color = White, shadowElevation = 8.dp) {
        Column {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 0.5.dp,
                color = Main_Navy
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 왼쪽 아이콘
                Row(
                    modifier = Modifier.padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(23.dp)
                ) {
                    BottomAction(icon = R.drawable.ic_heart_empty, label = "132")
                    BottomAction(icon = R.drawable.ic_share, label = "32")
                }

                Spacer(Modifier.width(26.dp)) // 아이콘과 버튼 사이 간격

                // 오른쪽 나머지 영역 중앙 정렬
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 3.dp, bottom = 9.dp)
                ) {
                    Button(
                        onClick = onPropose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Main_Navy,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("제안하기", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}



@Composable
private fun BottomAction(icon: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Light_Gray_03,
            modifier = Modifier.size(28.dp)      // ← 아이콘 크기
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            fontSize = 10.sp,                    // ← 숫자 폰트
            fontWeight = FontWeight.Medium,
            color = Gray_01
        )
    }
}


@Composable
private fun ProposeSheet(
    onSubmit: (title: String, body: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // 상단 화살표
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)   // ← 개별 섹션에만 가로 패딩
                .padding(bottom = 4.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_down_arrow),
                contentDescription = "접기",
                tint = Main_Navy,
                modifier = Modifier.size(46.dp).offset(y = (-10).dp)
            )
        }

        // 제목
        Box(Modifier.padding(horizontal = 20.dp)) {
            UnderlineTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = "제목을 입력해주세요.",
                textStyle = LocalTextStyle.current.copy(
                    color = Gray_01, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                ),
                underlineColor = Main_Navy,
                underlineThickness = 1.dp,
                contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
            )
        }

        Spacer(Modifier.height(33.dp))

        // 내용 라벨 + PDF 박스
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("내용", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(7.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                color = LLightGray
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { /* 첨부 */ }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(painterResource(R.drawable.ic_pdf), null, tint = Main_Navy)
                    Spacer(Modifier.width(8.dp))
                    Text("PDF 추가하기", color = Main_Navy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }

        Spacer(Modifier.height(19.dp))

        // Full-bleed Divider (좌우 끝까지)
        HorizontalDivider(color = Light_Gray, thickness = 0.5.dp)

        Spacer(Modifier.height(8.dp))

        // 제안하기 버튼
        Box(Modifier.padding(horizontal = 20.dp)) {
            Button(
                onClick = { onSubmit(title, body) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(7.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Main_Navy,
                    contentColor = White
                )
            ) {
                Text(
                    text = "제안하기",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    style = LocalTextStyle.current.copy(
                        platformStyle = PlatformTextStyle(includeFontPadding = false), // 폰트 위아래 패딩 제거
                        lineHeight = 18.sp, // 행간을 글자 크기와 동일하게
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both // 위아래 여백 모두 트림
                        )
                    )
                )
            }

        }
    }
}


/**
 * 제목용 밑줄 텍스트필드: 테두리 제거 + 하단 Divider만 보이게
 */
@Composable
private fun UnderlineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    underlineColor: Color,
    underlineThickness: Dp,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val focusManager = LocalFocusManager.current
    val tightStyle = textStyle.copy(
        // ↓ 아래 여백 제거
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        // ↓ 행간 트리밍(위/아래 여백 컷)
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both
        ),
        textDecoration = TextDecoration.None
    )

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = tightStyle
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = tightStyle,
                cursorBrush = SolidColor(Main_Navy),
                singleLine = true, // 한 줄
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() } // 키보드 내리기
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 0.dp) // 필요시 0~2dp 조절
            )
        }
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-2).dp), // 더 붙이고 싶으면 -1~-3dp 범위로 올려 붙이기
            thickness = underlineThickness,
            color = underlineColor
        )
    }
}




@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color(0xFF474242),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
        // 필요하면 자간/두께 더 얇게: letterSpacing = 0.1.sp
    )
}


@Composable
private fun StatusChip(status: ProposalStatus) {
    val (bg, fg, label) = when (status) {
        ProposalStatus.BEFORE   -> Triple(Dark_Navy_03, White, "매칭 전")
        ProposalStatus.MATCHING -> Triple(Yellow, Black, "매칭 중")
        ProposalStatus.DONE     -> Triple(Yellow_02, White, "매칭 완료")
    }
    Surface(
        color = bg,
        contentColor = fg,
        shape = CircleShape // = RoundedCornerShape(percent = 50)
    ) {
        Text(
            text = label,
            maxLines = 1,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            // ↓↓↓ 이 두 줄이 '두께'의 핵심 원인 제거
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                // (선택) 줄간 여백까지 최대한 줄이고 싶으면:
                lineHeight = 8.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
    }
}
