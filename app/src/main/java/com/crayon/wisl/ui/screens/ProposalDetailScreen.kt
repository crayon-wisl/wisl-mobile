    package com.crayon.wisl.ui.screens

    import android.content.Context
    import android.content.Intent
    import android.graphics.Bitmap
    import android.graphics.pdf.PdfRenderer
    import android.media.Image
    import android.net.Uri
    import android.os.ParcelFileDescriptor
    import android.provider.OpenableColumns
    import android.webkit.WebSettings
    import android.webkit.WebView
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.Image
    import androidx.compose.foundation.LocalIndication
    import androidx.compose.foundation.background
    import androidx.compose.foundation.border
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.gestures.detectTapGestures
    import androidx.compose.foundation.interaction.MutableInteractionSource
    import androidx.compose.foundation.interaction.collectIsPressedAsState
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
    import androidx.compose.ui.draw.alpha
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.draw.shadow
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.SolidColor
    import androidx.compose.ui.graphics.asImageBitmap
    import androidx.compose.ui.input.pointer.pointerInput
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.platform.LocalDensity
    import androidx.compose.ui.platform.LocalFocusManager
    import androidx.compose.ui.platform.LocalLayoutDirection
    import androidx.compose.ui.res.painterResource
    import androidx.compose.ui.text.PlatformTextStyle
    import androidx.compose.ui.text.TextStyle
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.ImeAction
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.input.PasswordVisualTransformation
    import androidx.compose.ui.text.style.LineHeightStyle
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.text.style.TextDecoration
    import androidx.compose.ui.text.style.TextOverflow
    import androidx.compose.ui.unit.Dp
    import androidx.compose.ui.unit.DpOffset
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.compose.ui.viewinterop.AndroidView
    import androidx.compose.ui.window.PopupProperties
    import androidx.compose.ui.zIndex
    import androidx.core.content.FileProvider
    import androidx.hilt.navigation.compose.hiltViewModel
    import coil.compose.AsyncImage
    import coil.request.ImageRequest
    import com.crayon.wisl.R
    import com.crayon.wisl.data.response.PlanningDetailResponse
    import com.crayon.wisl.data.response.PlanningStatus
    import com.crayon.wisl.data.response.ProposalRegisterResponse
    import com.crayon.wisl.navigation.ProposalOffer
    import com.crayon.wisl.ui.theme.*
    import com.crayon.wisl.viewmodel.PlanningDetailViewModel
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.withContext
    import okhttp3.OkHttpClient
    import okhttp3.Request
    import okhttp3.MediaType.Companion.toMediaTypeOrNull
    import okhttp3.MultipartBody
    import okhttp3.RequestBody.Companion.asRequestBody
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
    fun PdfListViewer(sources: List<PdfSource>) {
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
            var renderer: PdfRenderer? = null
            var pfd: ParcelFileDescriptor? = null
            val rendered = mutableListOf<Bitmap>()

            try {
                val cr = ctx.contentResolver
                pfd = cr.openFileDescriptor(uri, "r")
                if (pfd != null) {
                    renderer = PdfRenderer(pfd)
                    for (i in 0 until renderer.pageCount) {
                        val page = renderer.openPage(i)
                        val w = (page.width * 2)      // 해상도 배수
                        val h = (page.height * 2)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()
                        rendered.add(bmp)
                    }
                    bitmaps = rendered
                }
            } catch (e: Exception) {
                android.util.Log.e("LocalPdfRenderer", "PDF 렌더링 실패: ${e.message}", e)
                // 에러 발생 시 빈 리스트로 유지
            }

            onDispose {
                rendered.forEach { it.recycle() }
                renderer?.close()
                pfd?.close()
            }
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
        var isLoading by remember(url) { mutableStateOf(true) }
        var error by remember(url) { mutableStateOf<String?>(null) }

        LaunchedEffect(url) {
            isLoading = true
            error = null
            cachedUri = withContext(Dispatchers.IO) {
                try {
                    android.util.Log.d("RemotePdfToLocal", "PDF 다운로드 시작: $url")
                    val client = OkHttpClient()
                    val req = Request.Builder().url(url).get().build()
                    client.newCall(req).execute().use { res ->
                        android.util.Log.d("RemotePdfToLocal", "응답 코드: ${res.code}, Content-Type: ${res.header("Content-Type")}")

                        if (!res.isSuccessful) {
                            error = "PDF 다운로드 실패: ${res.code}"
                            return@withContext null
                        }

                        val file = File(ctx.cacheDir, "pdf-${url.hashCode()}.pdf")
                        var bytesWritten = 0L
                        res.body?.byteStream()?.use { input ->
                            file.outputStream().use { output ->
                                bytesWritten = input.copyTo(output)
                            }
                        }

                        android.util.Log.d("RemotePdfToLocal", "PDF 저장 완료: ${file.absolutePath}, 크기: $bytesWritten bytes")

                        // 파일이 너무 작으면 유효한 PDF가 아님
                        if (bytesWritten < 100) {
                            error = "유효하지 않은 PDF 파일"
                            file.delete()
                            return@withContext null
                        }

                        // FileProvider 권장
                        FileProvider.getUriForFile(
                            ctx,
                            "${ctx.packageName}.provider",
                            file
                        )
                    }
                } catch (e: Exception) {
                    android.util.Log.e("RemotePdfToLocal", "PDF 다운로드/저장 실패: ${e.message}", e)
                    error = "PDF를 불러올 수 없습니다"
                    null
                } finally {
                    isLoading = false
                }
            }
        }

        when {
            cachedUri != null -> {
                LocalPdfRenderer(uri = cachedUri!!, modifier = modifier)
            }
            error != null -> {
                // 에러 표시
                Box(
                    modifier = modifier
                        .background(Color(0xFFF5F7FA))
                        .heightIn(min = 220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = error ?: "",
                            fontSize = 14.sp,
                            color = Gray_01,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            isLoading -> {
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
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ProposalDetailScreen(
        planningId: Long,
        onBack: () -> Unit,
        onOpenOffer: (CompanyProposal) -> Unit,
        viewModel: PlanningDetailViewModel = hiltViewModel()
    ) {
        val state by viewModel.state.collectAsState()
        val context = LocalContext.current

        // 초기 데이터 로딩
        LaunchedEffect(planningId) {
            viewModel.loadDetail(planningId)
            viewModel.refreshProposals(planningId)
            viewModel.refreshComments(planningId)
        }

        // Toast 메시지 처리
        LaunchedEffect(Unit) {
            viewModel.toastFlow.collect { message ->
                android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        var tabIndex by remember { mutableStateOf(0) }          // 0: 기획, 1: 문의, 2: 제안
        var showSheet by remember { mutableStateOf(false) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        // 문의 입력창(오버레이) 상태 - 화면 전체 오버레이에서 사용
        var composerOpen by remember { mutableStateOf(false) }
        var composerText by remember { mutableStateOf("") }
        var composerSecret by remember { mutableStateOf(false) }
        var composerPw by remember { mutableStateOf<String?>(null) }   // 잠금 시 전송용
        var showComposerPwDialog by remember { mutableStateOf(false) }  // 잠금 설정 다이얼로그
        var replyToCommentId by remember { mutableStateOf<Long?>(null) }  // 대댓글 작성 시 부모 댓글 ID
        val keyboardOpen = rememberKeyboardOpenState()
        val myUserId by viewModel.currentUserId.collectAsState()


        LaunchedEffect(composerOpen) {
            if (!composerOpen) {
                composerText = ""
                composerSecret = false
                composerPw = null
                showComposerPwDialog = false
                replyToCommentId = null
            }
        }

        LaunchedEffect(tabIndex) {
            composerOpen = false  // 닫히면서 위 이펙트로 초기화
        }


        Scaffold(
            containerColor = White,
            bottomBar = {
                state.item?.let {
                    DetailBottomBar(
                        likeCount = state.likeCount,
                        liked = state.liked,
                        shareCount = state.item?.shareNum ?: 0,
                        onToggleLike = { viewModel.toggleLike(planningId) },
                        onPropose = { showSheet = true },
                        it.id
                    )
                }
            }
        ) { inner ->
            when (tabIndex) {
                // 문의 탭: 루트 교체 (중첩 스크롤 제거)
    // 탭 == 1 (문의)
                1 -> {
                    val layoutDir = LocalLayoutDirection.current
                    val effectiveBottom = if (keyboardOpen) 0.dp else inner.calculateBottomPadding()
                    // 화면 전체를 덮는 컨테이너
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(White)
                            .padding(
                                start = inner.calculateLeftPadding(layoutDir),
                                top   = inner.calculateTopPadding(),
                                end   = inner.calculateRightPadding(layoutDir),
                                bottom= effectiveBottom)
                    ) {
                        // 내용(헤더/작성자/탭/리스트)은 기존대로
                        Column(Modifier.fillMaxSize()) {
                            HeaderBlock(state.item)
                            state.item?.planner?.let { AuthorCard(false, it.name, state.item!!.planner.description, state.item?.planner!!.image) }
                            Spacer(Modifier.height(20.dp))
                            HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
                            DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it })


                            val plannerOwnerId = state.item?.planner?.id  // 기획 작성자 ID (필드명은 실제 모델에 맞게)


                            // 리스트만 그리게 변경
                            Box(Modifier.fillMaxWidth().weight(1f)) {

                                val raw = state.comments.map { comment ->
                                    Inquiry(
                                        id = comment.commentId.toString(),
                                        idLong = comment.commentId,                // ✅ 숫자 ID
                                        parentId = comment.parentId,               // ✅ 서버 parentId 그대로
                                        author = comment.userName,
                                        avatarRes = R.drawable.ic_temp_image2,
                                        content = comment.comment,
                                        timeAgo = comment.createdAt,
                                        dateBadge = comment.createdAt.take(10),
                                        isSecret = comment.hasPassword,
                                        password4 = null,
                                        isMine = (comment.userId?.toString() == myUserId),
                                        isPostOwner = (plannerOwnerId?.toString() == myUserId),
                                        depth = 0
                                    )
                                }
                                // API 데이터를 Inquiry 형식으로 변환

                                val inquiries = threadify(raw)
                                // ⬇오버레이와 FAB은 내부에서 안 그리도록 flag 전달
                                InquirySection(
                                    list = inquiries,
                                    onReplyClick = { inquiry ->
                                        replyToCommentId = inquiry.id.toLongOrNull()
                                        composerOpen = true
                                    },
                                    onSend = { text, isSecret, password4 ->
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            viewModel.postComment(planningId, text, password4, null)
                                        }
                                    },
                                    drawOverlayInside = false,   // NEW
                                    onRequestOpenComposer = { composerOpen = true },  // NEW
                                    onRequestCloseComposer = { composerOpen = false }, // NEW
                                    onCheckPassword = { commentId, password, onSuccess ->
                                        viewModel.checkCommentPassword(commentId.toLong(), password, onSuccess)
                                    },
                                    onEditComment = { commentId ->
                                        // TODO: 수정 다이얼로그 표시
                                    },
                                    onDeleteComment = { commentId ->
                                        viewModel.deleteComment(commentId.toLong())
                                    }
                                )
                            }
                        }

                        // ⬇여기부터가 "화면 전체"에 그려지는 오버레이(입력창/스크림/FAB)
                        // 스크림: 바깥 터치로 닫기
                        if (composerOpen) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .zIndex(1f) // 스크롤 위
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) { composerOpen = false }
                            )
                        }

    // 입력창(항상 화면 하단 기준)
                        if (composerOpen) {
                            InquiryComposerBar(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .imePadding()
                                    .zIndex(2f),
                                text = composerText,
                                onTextChange = { composerText = it },
                                secret = composerSecret,
                                onLockClick = {
                                    if (composerSecret) {
                                        composerSecret = false
                                        composerPw = null
                                    } else {
                                        showComposerPwDialog = true
                                    }
                                },
                                onSend = {
                                    if (composerText.isNotBlank()) {
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                            viewModel.postComment(
                                                planningId = planningId,
                                                text = composerText.trim(),
                                                password4 = composerPw,
                                                parentId = replyToCommentId
                                            )
                                        }
                                        composerText = ""
                                        composerSecret = false
                                        composerPw = null
                                        replyToCommentId = null
                                        composerOpen = false
                                    }
                                }
                            )
                        }

    // (선택) 입력창 잠금 설정 다이얼로그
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


                        // FAB (입력창 열리면 감춤)
                        if (!composerOpen) {
                            FloatingActionButton(
                                onClick = { composerOpen = true },
                                containerColor = Main_Navy,
                                contentColor = White,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp, 20.dp)
                                    .zIndex(2f) // 리스트 위
                            ) {
                                Icon(painterResource(R.drawable.ic_send), contentDescription = "문의 작성")
                            }
                        }
                    }
                }



                // 그 외 탭(기획/제안): 기존처럼 바깥 LazyColumn 유지
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(White)
                            .padding(inner),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        /* 헤더(카테고리/상태) */
                        item { HeaderBlock(item = state.item) }

                        /* 작성자 카드 */
                        item {   state.item?.planner?.let { AuthorCard(false, it.name, state.item!!.planner.description, state.item?.planner!!.image) }}

                        /* 탭 */
                        item {
                            Spacer(Modifier.height(20.dp))
                            HorizontalDivider(color = Color(0xFFF4F4F4), thickness = 5.dp)
                        }
                        item { DetailTabs(tabIndex = tabIndex, onChange = { tabIndex = it }) }

                        /* 탭 컨텐츠 */
                        when (tabIndex) {
                            0 -> { // 기획
                                item(key = "planning_pdf") {
                                    Spacer(Modifier.height(8.dp))
                                    val pdfs: List<PdfSource> = state.item?.planningFile?.let { fileUrl ->
                                        android.util.Log.d("ProposalDetail", "planningFile: $fileUrl")
                                        val fullUrl = if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
                                            fileUrl
                                        } else {
                                            "http://prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com/$fileUrl"
                                        }
                                        android.util.Log.d("ProposalDetail", "fullUrl: $fullUrl")
                                        listOf(PdfSource.Remote(fullUrl))
                                    } ?: run {
                                        android.util.Log.d("ProposalDetail", "planningFile is null, state.item: ${state.item}")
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
                            2 -> { // 제안
                                // ViewModel의 실제 제안 데이터 사용
                                items(state.proposals, key = { it.id }) { proposal ->
                                    ProposalRowItem(
                                        proposal = proposal,
                                        onOpenOffer = { onOpenOffer(CompanyProposal(
                                            id = proposal.id.toString(),
                                            author = "기업명",
                                            title = proposal.title,
                                            timeAgo = "최근",
                                            status = proposal.status,
                                            isMine = true
                                        )) },
                                        onAccept = {
                                            viewModel.acceptProposal(proposal.id, planningId)
                                        },
                                        onReject = {
                                            viewModel.rejectProposal(proposal.id, planningId)
                                        }
                                    )
                                }
                                item { Spacer(Modifier.height(84.dp)) }
                            }
                        }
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
                    onSubmit = { title, pdfUri ->
                        // PDF URI를 MultipartBody.Part로 변환
                        pdfUri?.let { uri ->
                            try {
                                val inputStream = context.contentResolver.openInputStream(uri)
                                val file = File(context.cacheDir, "proposal_${System.currentTimeMillis()}.pdf")
                                inputStream?.use { input ->
                                    file.outputStream().use { output ->
                                        input.copyTo(output)
                                    }
                                }
                                val requestFile = file.asRequestBody("application/pdf".toMediaTypeOrNull())
                                val pdfPart = MultipartBody.Part.createFormData("pdf", file.name, requestFile)

                                viewModel.registerProposal(planningId, title, pdfPart)
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "PDF 업로드 실패: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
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
    private fun HeaderBlock(item: PlanningDetailResponse?) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 카테고리 라벨: 상세 응답의 displayName
                SectionLabel(text = item?.category?.displayName ?: "카테고리", modifier = Modifier.offset(y = 6.dp))
                // 상태 칩: 상세 응답의 status -> UI enum 매핑
                StatusChip(item?.status?.toUi() ?: ProposalStatus.BEFORE)
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = item?.title ?: "",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Dark_Navy_01
            )

            Spacer(Modifier.height(14.dp))

            // 요약/설명: 상세 응답의 content 사용
            Text(
                text = item?.content ?: "",
                fontSize = 14.sp,
                color = Gray_01,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 21.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )

            Spacer(Modifier.height(8.dp))

            // 제안 수 표시
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_heart_filled), null, tint = Main_Navy)
                Spacer(Modifier.width(6.dp))
                Text(
                    (item?.suggestNum ?: 0).toString(),
                    fontWeight = FontWeight.SemiBold, color = Main_Navy, fontSize = 15.sp
                )
                Text("개 기업 제안 중", fontWeight = FontWeight.SemiBold, color = Black, fontSize = 15.sp)
            }
        }
    }


    /* ──────────────────────────────────────────────────────────────── */
    /*  작성자 카드                                                       */
    /* ──────────────────────────────────────────────────────────────── */

    @Composable
    fun AuthorCard(register : Boolean = false, title : String = "", des : String = "", img : String = "") {
        Surface(
            modifier = Modifier
                .padding(horizontal = if(register) 0.dp else 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 6.dp,
            color = White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 25.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(img)
                        .crossfade(true)
                        .fallback(R.drawable.ic_default_profile)     // img == null 일 때
                        .error(R.drawable.ic_default_profile)        // 로드 실패 시
                        .placeholder(R.drawable.ic_default_profile)  // 로딩 중
                        .build(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(57.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(18.dp))
                Column{
                    Text(title, fontWeight = FontWeight.SemiBold, color = Dark_Navy_01, fontSize = 15.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        des,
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
    /* ──────────────────────────────────────────────────────────────── */
    /*  문의 탭 섹션 (FAB + 입력 바 + 리스트 + 비번 다이얼로그)            */
    /* ──────────────────────────────────────────────────────────────── */

    data class Inquiry(
        val id: String,
        val author: String,
        val avatarRes: Int,
        val content: String,
        val timeAgo: String,      // "1일 전"
        val dateBadge: String,    // "2025.10.19"
        val isSecret: Boolean,
        val password4: String? = null,
        val isMine: Boolean,
        val isPostOwner: Boolean,
        // 👇 추가
        val idLong: Long,             // 숫자 ID (정렬/매핑 편의)
        val parentId: Long?,          // 부모 댓글 ID (대댓글이면 값 존재)
        val depth: Int = 0            // 들여쓰기 레벨
    )

    @Composable
    fun InquirySection(
        list: List<Inquiry>,
        onReplyClick: (Inquiry) -> Unit = {},
        onMenuClick: (Inquiry) -> Unit = {},
        onSend: (text: String, isSecret: Boolean, password4: String?) -> Unit = { _,_,_ -> },
        drawOverlayInside: Boolean = true,
        onRequestOpenComposer: () -> Unit = {},
        onRequestCloseComposer: () -> Unit = {},
        onCheckPassword: (commentId: String, password: String, onSuccess: () -> Unit) -> Unit = { _, _, _ -> },
        onEditComment: (commentId: String) -> Unit = {},
        onDeleteComment: (commentId: String) -> Unit = {}
    ) {
        var composerOpen by remember { mutableStateOf(false) }
        var text by remember { mutableStateOf("") }

        // 입력창 잠금 상태/비번
        var composerSecret by remember { mutableStateOf(false) }
        var composerPw by remember { mutableStateOf<String?>(null) }
        var showComposerPwDialog by remember { mutableStateOf(false) }

        // 목록 비밀글 해제용
        var needPwFor by remember { mutableStateOf<Inquiry?>(null) }
        val unlocked = remember { mutableStateMapOf<String, Boolean>() }

        val composerBottomSpace = if (composerOpen) 88.dp else 16.dp

        Box(Modifier.fillMaxSize()) {

            // 리스트
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = composerBottomSpace
                ),
                reverseLayout = false
            ) {
                items(list, key = { it.id }) { q ->
                    val canBypass = q.isMine || q.isPostOwner             // ✅ 우회 조건
                    val canRead = !q.isSecret || canBypass || unlocked[q.id] == true

                    Column(Modifier.padding(start = (q.depth * 16).dp)) {
                        InquiryItem(
                            item = q,
                            canRead = canRead,
                            onSecretClick = {
                                if (q.isSecret && !canRead) needPwFor = q
                            },
                            onMenuClick = { onMenuClick(q) },
                            onReplyClick = { onReplyClick(q) },   // ✅ 여기를 누르면
                            onEdit = { onEditComment(q.id) },
                            onDelete = { onDeleteComment(q.id) }
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFF4F4F4), modifier = Modifier.height(1.dp).fillMaxWidth())
                    Spacer(Modifier.height(20.dp))
                }

            }
            if (drawOverlayInside) {
                // 스크림: 입력창 외 영역 터치 시 닫힘
                if (composerOpen) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                composerOpen = false
                            }
                    )
                }

                // 하단 입력창 (오버레이)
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
                            if (composerSecret) {
                                // 잠금 해제
                                composerSecret = false
                                composerPw = null
                            } else {
                                // 잠금 설정: 비번 입력 다이얼로그 호출
                                showComposerPwDialog = true
                            }
                        },
                        onSend = {
                            if (text.isNotBlank()) {
                                onSend(text.trim(), composerSecret, composerPw)
                                text = ""
                                composerSecret = false
                                composerPw = null
                                composerOpen = false
                            }
                        }
                    )
                }

                // FAB (입력창 열리면 숨김)
                if (!composerOpen) {
                    FloatingActionButton(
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

        // 목록 비밀글 해제 다이얼로그
        if (needPwFor != null) {
            PasswordDialog(
                onDismiss = { needPwFor = null },
                onConfirm = { typed ->
                    val target = needPwFor!!
                    onCheckPassword(target.id, typed) {
                        unlocked[target.id] = true
                        needPwFor = null
                    }
                }
            )
        }

        // 입력창 잠금 설정 다이얼로그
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



    @Composable
    private fun InquiryItem(
        item: Inquiry,
        canRead: Boolean,
        onSecretClick: () -> Unit,
        onMenuClick: () -> Unit,
        onReplyClick: () -> Unit,
        onEdit: () -> Unit = {},
        onDelete: () -> Unit = {}
    ) {

        var expanded by remember { mutableStateOf(false) }

        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // 프로필
                Image(
                    painter = painterResource(item.avatarRes),
                    contentDescription = null,
                    modifier = Modifier.size(50.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))

                // 본문
                Column(Modifier.weight(1f)) {
                    Text(item.author, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Black,
                        style = TextStyle(platformStyle = PlatformTextStyle(false),
                            lineHeight = 14.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ))

                    if (item.isSecret && !canRead) {
                        // 🔒 아이콘 제거: 텍스트만
                        Spacer(Modifier.height(5.dp))
                        Text("비밀글입니다.", color = Gray_01, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            style = TextStyle(platformStyle = PlatformTextStyle(false),
                                lineHeight = 13.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
                    } else {
                        Spacer(Modifier.height(1.dp))
                        Text(item.content, color = Black, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            style = TextStyle(platformStyle = PlatformTextStyle(false),
                                lineHeight = 13.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
                    }

                    Spacer(Modifier.height(4.dp))
                    // 하단 한 줄
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.isSecret && !canRead) {
                            // 🔒 제거: 오른쪽은 비워 둠
                        } else {
                            Text(item.timeAgo, fontSize = 10.sp, color = Color(0xFF898989), fontWeight = FontWeight.Medium,
                                style = TextStyle(platformStyle = PlatformTextStyle(false),
                                    lineHeight = 10.sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both
                                    )
                                ))
                            if (item.isPostOwner) {
                                Text(
                                    "답변하기",
                                    color = Dark_Navy_01,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clickable { onReplyClick() }
                                        .offset(x = 20.dp),
                                    style = TextStyle(
                                        platformStyle = PlatformTextStyle(false),
                                        lineHeight = 10.sp,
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

                if (item.isSecret && !canRead) {
                    Surface(color = White) {
                        // 필요 시 최소 터치 크기 축소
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

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            // 아이콘의 오른쪽 위 기준으로 붙이기
                            modifier = Modifier.align(Alignment.TopEnd),
                            // 아래로 살짝 내림 (아이콘 높이에 맞춰 조절)
                            containerColor = Color.Transparent,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Dark_Navy_01)
                            ) {
                                Column() {
                                    PressableMenuItem("수정", topRounded = true, bottomRounded = false) {
                                        expanded = false
                                        onEdit()
                                    }
                                    HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)
                                    PressableMenuItem("삭제", topRounded = false, bottomRounded = true) {
                                        expanded = false
                                        onDelete()
                                    }
                                }
                            }
                        }
                    }
                }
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
                .background(if (pressed) Dark_Navy_01 else Color.White)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            try {
                                // 손가락이 올라갈 때까지 pressed 유지
                                tryAwaitRelease()
                            } finally {
                                pressed = false
                            }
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
                style = TextStyle(platformStyle = PlatformTextStyle(false),
                    lineHeight = 13.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
            ))
        }
    }




    @OptIn(ExperimentalMaterial3Api::class)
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
                    modifier = Modifier.weight(1f).padding(vertical = 0.dp),
                    decorationBox = { inner ->
                        if (text.isEmpty()) Text("내용을 입력해주세요.", color = Gray_01, fontSize = 15.sp,
                            style = TextStyle(platformStyle = PlatformTextStyle(false),
                                lineHeight = 15.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
                        inner()
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() })
                )

                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides 30.dp
                ) {
                    IconButton(
                        onClick = onLockClick,
                        modifier = Modifier.size(24.dp) // 버튼 프레임 축소
                    ) {
                        Icon(
                            painter = painterResource(if (secret) R.drawable.ic_lock_filled else R.drawable.ic_lock_open),
                            contentDescription = null,
                            tint = Main_Navy,
                            modifier = Modifier.size(18.dp) // 내부 아이콘 크기
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onSend,
                        modifier = Modifier.size(36.dp)
                    ) {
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
                    OutlinedTextField(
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
                TextButton(
                    onClick = { if (typed.length == 4) onConfirm(typed) },
                    enabled = typed.length == 4
                ) { Text("완료", color = Main_Navy) }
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



    /* 제안 탭: 기업 제안 리스트(간단) */
    data class CompanyProposal(
        val id: String,
        val author: String,
        val title: String,     // 칩에 보일 텍스트
        val timeAgo: String,
        val status: String? = null, // 필요 시 유지
        val isMine: Boolean    // 내 글 여부
    )


    private val sampleProposalsFromCompany = listOf(
        CompanyProposal("1","송진우","협업하실래요?","1일 전", isMine = true),
        CompanyProposal("2","최운수","여긴 제목입니다","3일 전", isMine = false),
        CompanyProposal("3","최운수","협업하실래요?","3일 전","거절", isMine = false)
    )

    @Composable
    private fun PdfChip(
        text: String,
        filled: Boolean,
        enabled: Boolean,
        onClick: () -> Unit
    ) {
        val bg = if (filled) Main_Navy else Color.Transparent
        val fg = if (filled) White else Dark_Navy_01
        val border = if (filled) null else BorderStroke(1.dp, Dark_Navy_01)

        val base = Modifier
            .clip(RoundedCornerShape(7.dp))
            .then(if (border != null) Modifier.border(border, RoundedCornerShape(7.dp)) else Modifier)
            .background(bg)
            .padding(top = 4.dp, bottom = 5.dp, start = 10.dp, end = 10.dp)

        val clickableMod = if (enabled) base.clickable { onClick() } else base

        Row(clickableMod, verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_pdf),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                style = TextStyle(platformStyle = PlatformTextStyle(false),
                    lineHeight = 12.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )))
        }
    }



    @Composable
    private fun ProposalRowItem(
        proposal: ProposalRegisterResponse,
        onOpenOffer: () -> Unit,
        onAccept: () -> Unit,
        onReject: () -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        val isWaiting = proposal.status == "WAITING"

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 아바타
            Image(
                painter = painterResource(R.drawable.ic_temp_image),
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            // 가운데: 작성자 + PDF 칩
            Column(modifier = Modifier.weight(1f)) {
                Text("기업명", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Black,
                    style = TextStyle(platformStyle = PlatformTextStyle(false),
                        lineHeight = 14.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )))
                Spacer(Modifier.height(6.dp))

                // PDF 칩
                PdfChip(
                    text = proposal.title,
                    filled = true,
                    enabled = true,
                    onClick = onOpenOffer
                )

                // 수락/거절 상태 표시
                if (proposal.status == "ACCEPTED") {
                    Spacer(Modifier.height(4.dp))
                    Text("✓ 수락됨", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                } else if (proposal.status == "REJECTED") {
                    Spacer(Modifier.height(4.dp))
                    Text("✗ 거절됨", color = Color(0xFFF44336), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(Modifier.width(8.dp))

            // 오른쪽: 점3개 또는 수락/거절 버튼
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.heightIn(min = 56.dp)
            ) {
                if (isWaiting) {
                    // WAITING 상태: 수락/거절 버튼
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.height(24.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("수락", fontSize = 10.sp, color = White)
                    }
                    Button(
                        onClick = onReject,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.height(24.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("거절", fontSize = 10.sp, color = Dark_Navy_01)
                    }
                } else {
                    Box(Modifier.wrapContentSize()) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LLightGray) {
                            IconButton(onClick = { expanded = true }, modifier = Modifier.size(22.dp)) {
                                Icon(painterResource(R.drawable.ic_threepoint), contentDescription = "메뉴", tint = Main_Navy)
                            }
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.align(Alignment.TopEnd),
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
                                    PressableMenuItem("삭제", topRounded = true, bottomRounded = true) {
                                        expanded = false
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("최근", fontSize = 10.sp, color = Gray_01, fontWeight = FontWeight.Medium,
                    style = TextStyle(platformStyle = PlatformTextStyle(false),
                        lineHeight = 10.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )))
            }
        }
        // 행 간 구분선
        HorizontalDivider(color = Color(0xFFF0F0F0))
    }

    @Composable
    private fun CompanyProposalRow(    p: CompanyProposal,
                                       onOpenOffer: ((CompanyProposal) -> Unit)? = null) {
        var expanded by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 아바타
            Image(
                painter = if(p.id == "1") painterResource(R.drawable.ic_temp_image2) else painterResource(R.drawable.ic_temp_image),
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            // 가운데: 작성자 + PDF 칩
            Column(modifier = Modifier.weight(1f)) {
                Text(p.author, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Black,                         style = TextStyle(platformStyle = PlatformTextStyle(false),
                    lineHeight = 14.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )))
                Spacer(Modifier.height(6.dp))

                // 내 글이면: 채움 + 클릭 가능 / 남의 글이면: 외곽선 + 비활성
                PdfChip(
                    text = p.title,
                    filled = p.isMine,
                    enabled = p.isMine,
                    onClick = { onOpenOffer?.invoke(p) }
                )
            }

            Spacer(Modifier.width(8.dp))

            // 오른쪽: 점3개(내 글만) + 시간
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.heightIn(min = 56.dp)
            ) {
                if (p.isMine) {
                    Box(Modifier.wrapContentSize()) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LLightGray) {
                            IconButton(onClick = { expanded = true }, modifier = Modifier.size(22.dp)) {
                                Icon(painterResource(R.drawable.ic_threepoint), contentDescription = "메뉴", tint = Main_Navy)
                            }
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            // 아이콘의 오른쪽 위 기준으로 붙이기
                            modifier = Modifier.align(Alignment.TopEnd),
                            // 아래로 살짝 내림 (아이콘 높이에 맞춰 조절)
                            containerColor = Color.Transparent,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Dark_Navy_01)
                            ) {
                                Column() {
                                    PressableMenuItem("수정", topRounded = true, bottomRounded = false) {
                                        expanded = false
                                    }
                                    HorizontalDivider(thickness = 0.5.dp, color = Dark_Navy_01)
                                    PressableMenuItem("삭제", topRounded = false, bottomRounded = true) {
                                        expanded = false
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.height(36.dp)) // 점3개 자리 맞춤
                }

                Spacer(Modifier.height(8.dp))
                Text(p.timeAgo, fontSize = 10.sp, color = Gray_01, fontWeight = FontWeight.Medium,
                    style = TextStyle(platformStyle = PlatformTextStyle(false),
                        lineHeight = 10.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )))
            }
        }
        // 행 간 구분선(선택)
        HorizontalDivider(color = Color(0xFFF0F0F0))
    }


    /* ──────────────────────────────────────────────────────────────── */
    /*  하단 바 + 모달 시트                                               */
    /* ──────────────────────────────────────────────────────────────── */

    @Composable
    private fun DetailBottomBar(
        likeCount: Int,
        liked: Boolean,                 // 추가
        shareCount: Int,
        onToggleLike: () -> Unit,       // 추가
        onPropose: () -> Unit,
        planId: Long
    ) {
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
                        LikeAction(                      // 👈 하트 버튼 눌러서 API 호출
                            likeCount = likeCount,
                            liked = liked,
                            onToggle = onToggleLike
                        )
                        val context = LocalContext.current

                        BottomAction(
                            icon = R.drawable.ic_share,
                            label = "5",
                            onClick = {
                                val text = "이 기획을 같이 봐요! 🔗 https://kr.object.ncloudstorage.com/wisl-bucket/image/wisl_logo.png"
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
    fun BottomAction(
        icon: Int,
        label: String,
        onClick: () -> Unit = {} // ← 클릭 콜백 추가
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onClick) { // ← 클릭 가능하게
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = Light_Gray_03,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Gray_01)
        }
    }



    @Composable
    private fun ProposeSheet(
        onSubmit: (title: String, pdfUri: Uri?) -> Unit
    ) {
        val ctx = LocalContext.current

        var title by remember { mutableStateOf("") }

        // PDF 상태
        var pdfUri by remember { mutableStateOf<Uri?>(null) }
        var pdfName by remember { mutableStateOf<String?>(null) }

        // SAF: PDF 문서 선택기
        val pdfPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                // 퍼시스턴트 권한(재시작 후에도 접근 가능)
                try {
                    ctx.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) { /* 이미 보유한 경우 등 */ }

                pdfUri = uri
                pdfName = queryDisplayName(ctx, uri) ?: "선택한 파일.pdf"
            }
        }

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
                    .padding(horizontal = 20.dp)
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

            // 내용 + PDF 첨부
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("내용", color = Dark_Navy_01, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.height(7.dp))

                if (pdfUri == null) {
                    // 아직 선택 안 함 → "PDF 추가하기" 버튼
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(5.dp),
                        color = LLightGray
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { pdfPicker.launch(arrayOf("application/pdf")) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(painterResource(R.drawable.ic_pdf), null, tint = Main_Navy)
                            Spacer(Modifier.width(8.dp))
                            Text("PDF 추가하기", color = Main_Navy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                } else {
                    // 선택됨 → 파일칩 표시 + 삭제(X)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(7.dp),
                        color = Color(0xFF3E4861) /* 남색 */
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { pdfUri = null; pdfName = null },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close), // 붉은 X 아이콘(리소스 준비)
                                    contentDescription = "삭제",
                                    tint = Color.Unspecified
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(19.dp))
            HorizontalDivider(color = Light_Gray, thickness = 0.5.dp)
            Spacer(Modifier.height(8.dp))

            // 제안하기 버튼
            Box(Modifier.padding(horizontal = 20.dp)) {
                Button(
                    onClick = { onSubmit(title, pdfUri) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(7.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Main_Navy,
                        contentColor = White
                    ),
                    enabled = title.isNotBlank() && pdfUri != null
                ) {
                    Text(
                        text = "제안하기",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }



    /**
     * 제목용 밑줄 텍스트필드: 테두리 제거 + 하단 Divider만 보이게
     */
    @Composable
    fun UnderlineTextField(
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

    @Composable
    fun rememberKeyboardOpenState(): Boolean {
        val insets = WindowInsets.ime
        val imeVisible = insets.getBottom(LocalDensity.current) > 0
        return imeVisible
    }

    fun queryDisplayName(context: Context, uri: Uri): String? {
        val cr = context.contentResolver
        var name: String? = null
        cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) name = c.getString(idx)
            }
        }
        return name
    }

    private fun PlanningStatus.toUi(): ProposalStatus = when (this) {
        PlanningStatus.NOT_MATCHED -> ProposalStatus.BEFORE
        PlanningStatus.MATCHING    -> ProposalStatus.MATCHING
        PlanningStatus.MATCHED     -> ProposalStatus.DONE
    }

    // (신규) 하트 액션
    @Composable
    fun LikeAction(
        likeCount: Int,
        liked: Boolean,
        onToggle: () -> Unit
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onToggle) {
                Icon(
                    painter = painterResource(
                        if (liked) R.drawable.ic_heart_filled else R.drawable.ic_heart_empty
                    ),
                    contentDescription = "좋아요",
                    tint = if (liked) Main_Navy else Light_Gray_03,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                likeCount.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (liked) Main_Navy else Gray_01
            )
        }
    }

    fun threadify(list: List<Inquiry>): List<Inquiry> {
        val byParent = list.groupBy { it.parentId } // null = 루트
        val roots = byParent[null].orEmpty()        // 최상위 댓글들

        val result = mutableListOf<Inquiry>()
        fun walk(node: Inquiry, depth: Int) {
            result += node.copy(depth = depth)
            byParent[node.idLong].orEmpty().forEach { child ->
                walk(child, depth + 1)
            }
        }
        roots.forEach { walk(it, 0) }
        return result
    }