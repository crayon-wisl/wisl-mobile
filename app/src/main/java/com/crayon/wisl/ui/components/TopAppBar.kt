package com.crayon.wisl.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.crayon.wisl.R
import com.crayon.wisl.navigation.Alarm
import com.crayon.wisl.navigation.CompanySignUp
import com.crayon.wisl.navigation.ForgotPassword
import com.crayon.wisl.navigation.Funding
import com.crayon.wisl.navigation.FundingCheckout
import com.crayon.wisl.navigation.FundingDetail
import com.crayon.wisl.navigation.Home
import com.crayon.wisl.navigation.IdeaDetail
import com.crayon.wisl.navigation.IdeaEdit
import com.crayon.wisl.navigation.IdeaRegister
import com.crayon.wisl.navigation.IdeaSearch
import com.crayon.wisl.navigation.Login
import com.crayon.wisl.navigation.MyComments
import com.crayon.wisl.navigation.MyContracts
import com.crayon.wisl.navigation.MyFunding
import com.crayon.wisl.navigation.MyLikes
import com.crayon.wisl.navigation.MyPost
import com.crayon.wisl.navigation.Onboarding
import com.crayon.wisl.navigation.Point
import com.crayon.wisl.navigation.Profile
import com.crayon.wisl.navigation.ProfileEdit
import com.crayon.wisl.navigation.Proposal
import com.crayon.wisl.navigation.ProposalDetail
import com.crayon.wisl.navigation.ProposalOffer
import com.crayon.wisl.navigation.ProposalRegister
import com.crayon.wisl.navigation.SignUp
import com.crayon.wisl.navigation.UpdatePassword
import com.crayon.wisl.navigation.*
import com.crayon.wisl.ui.screens.ContractCompleteDialog

import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
private fun NoRippleIconButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun NoRippleTextButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    fontSize: Int = 16,
    enabledColor: Color = Main_Navy,
    disabledColor: Color = Gray_01,
    fontWeight: FontWeight = FontWeight.SemiBold,
    horizontalPadding: Dp = 12.dp,
    verticalPadding: Dp = 8.dp
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null, // ripple 제거
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize.sp,
            fontWeight = fontWeight,
            color = if (enabled) enabledColor else disabledColor
        )
    }
}

@Composable
fun NoRippleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    checkedTrackColor: Color = Main_Navy,
    uncheckedTrackColor: Color = Gray_01,
    thumbColor: Color = White,
) {
    // 트랙/썸 치수 (M3 유사)
    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val padding = 4.dp
    val thumbSize = 24.dp // 항상 고정 (크기 애니메이션 없음)

    // 좌우 오프셋 계산 (애니메이션은 위치만)
    val start = padding
    val end = trackWidth - padding - thumbSize
    val targetOffset = if (checked) end else start
    val animatedOffset by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = tween(durationMillis = 160), // 부드러운 위치 이동만
        label = "switchOffset"
    )

    val interaction = remember { MutableInteractionSource() }

    // 전체 클릭 영역
    Box(
        modifier = Modifier
            .size(trackWidth, trackHeight)
            .clip(RoundedCornerShape(999.dp))
            .background(
                color = if (checked) checkedTrackColor else uncheckedTrackColor
            )
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null, // ripple 제거
                        onClick = { onCheckedChange(!checked) }
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        // Thumb (항상 동일한 크기)
        Box(
            modifier = Modifier
                .padding(start = animatedOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = Black
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                NoRippleIconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back_btn),
                        contentDescription = "뒤로가기"
                    )
                }
            }
        },
        actions = actions, // 아래 TopBarActions에서 ripple 제거 버전 사용
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.White
        )
    )
}

@SuppressLint("RestrictedApi")
@Composable
fun shouldShowTopBar(navController: NavHostController): Boolean {
    val entry = navController.currentBackStackEntryAsState().value
    val dest = entry?.destination
    val hideRoutes = listOf(Login::class)

    val inHidden = dest?.hierarchy?.any { d ->
        hideRoutes.any { hide -> d.hasRoute(hide) }
    } == true

    return !inHidden
}

@SuppressLint("RestrictedApi")
@Composable
fun getTopBarTitle(navController: NavHostController): String {
    val dest = navController.currentBackStackEntryAsState().value?.destination ?: return ""
    val backStackEntry = navController.currentBackStackEntryAsState().value

    return when {
        dest.hasRoute(Home::class) -> "홈"
        dest.hasRoute(Proposal::class) -> "기획안"
        dest.hasRoute(ProposalDetail::class) -> backStackEntry?.toRoute<ProposalDetail>()?.title ?: "기획안 글"
        dest.hasRoute(ProposalRegister::class) -> "기획안 등록"
        dest.hasRoute(ProposalOffer::class) -> {
            val r = backStackEntry?.toRoute<ProposalOffer>()
            "${r?.author ?: ""} 제안서"
        }
        dest.hasRoute(Profile::class) -> "프로필"
        dest.hasRoute(Onboarding::class) -> "회원가입"
        dest.hasRoute(SignUp::class) -> "일반 회원가입"
        dest.hasRoute(CompanySignUp::class) -> "기업 회원가입"
        dest.hasRoute(ForgotPassword::class) -> "비밀번호 찾기"
        dest.hasRoute(IdeaSearch::class) -> "검색"
        dest.hasRoute(IdeaRegister::class) -> "아이디어 등록"
        dest.hasRoute(IdeaEdit::class) -> "아이디어 수정"
        dest.hasRoute(IdeaDetail::class) -> backStackEntry?.toRoute<IdeaDetail>()?.title ?: "아이디어 글"
        dest.hasRoute(Alarm::class) -> "알림센터"
        dest.hasRoute(ProfileEdit::class) -> "프로필 수정"
        dest.hasRoute(Point::class) -> "포인트"
        dest.hasRoute(MyPost::class) -> "작성한 글 목록"
        dest.hasRoute(MyLikes::class) -> "좋아요 한 목록"
        dest.hasRoute(MyComments::class) -> "댓글단 글 목록"
        dest.hasRoute(MyFunding::class) -> "펀딩 후원 목록"
        dest.hasRoute(Funding::class) -> "펀딩"
        dest.hasRoute(FundingRegister::class) -> "펀딩 등록"
        dest.hasRoute(MyContracts::class) -> "계약서 목록"
        dest.hasRoute(UpdatePassword::class) -> "비밀번호 변경"
        dest.hasRoute(FundingCheckout::class) -> "프로젝트 후원하기"
        dest.hasRoute(FundingDetail::class) -> {
            backStackEntry?.toRoute<FundingDetail>()?.title ?: "펀딩 글"
        }
        dest.hasRoute(Chat::class) -> "채팅"
        dest.hasRoute(ChatRoom::class) -> {
            backStackEntry?.toRoute<ChatRoom>()?.roomTitle ?: "채팅방"
        }
        else -> ""
    }
}

@Composable
fun TopBarActions(
    navController: NavHostController,
    isRegisterEnabled: Boolean = false,
    onRegisterClick: () -> Unit = {},
    isEditEnabled: Boolean = false,
    onEditClick: () -> Unit = {},
    onConfirmContract: ((roomId: Int) -> Unit)? = null,
    onExitChatRoom: ((roomId: Int) -> Unit)? = null,
    chatRoomContractStatus: String? = null,
) {
    val dest = navController.currentBackStackEntryAsState().value?.destination
    var showMenu by remember { mutableStateOf(false) }

    when {
        // 등록 버튼 (아이디어 등록)
        dest?.hasRoute(IdeaRegister::class) == true -> {
            NoRippleTextButton(
                text = "등록",
                enabled = isRegisterEnabled,
                onClick = onRegisterClick,
                fontSize = 16
            )
        }

        // 수정 버튼 (아이디어 수정)
        dest?.hasRoute(IdeaEdit::class) == true -> {
            NoRippleTextButton(
                text = "수정",
                enabled = isEditEnabled,
                onClick = onEditClick,
                fontSize = 16
            )
        }

        // 홈: 검색/알림
        dest?.hasRoute(Home::class) == true -> {
            NoRippleIconButton(onClick = { navController.navigate(IdeaSearch) }) {
                Icon(painterResource(R.drawable.ic_search), contentDescription = "검색")
            }
            NoRippleIconButton(onClick = { navController.navigate(Alarm) }) {
                Icon(painterResource(R.drawable.ic_alarm), contentDescription = "알림")
            }
        }

        // 기획안 목록: 알림
        dest?.hasRoute(Proposal::class) == true -> {
            NoRippleIconButton(onClick = { navController.navigate(Alarm) }) {
                Icon(painterResource(R.drawable.ic_alarm), contentDescription = "알림")
            }
        }

        // 기획안 등록: 등록 버튼 (사이즈만 다르게)
        dest?.hasRoute(ProposalRegister::class) == true -> {
            NoRippleTextButton(
                text = "등록",
                enabled = isRegisterEnabled,
                onClick = onRegisterClick,
                fontSize = 13
            )
        }

        // 펀딩 등록: 등록 버튼
        dest?.hasRoute(FundingRegister::class) == true -> {
            NoRippleTextButton(
                text = "등록",
                enabled = isRegisterEnabled,
                onClick = onRegisterClick,
                fontSize = 16
            )
        }

        // 프로필: 설정(메뉴) + 스위치 (커스텀 NoRippleSwitch 사용)
        dest?.hasRoute(Profile::class) == true -> {
            var isAlarmEnabled by remember { mutableStateOf(true) }

            Box {
                NoRippleIconButton(onClick = { showMenu = true }) {
                    Icon(painterResource(R.drawable.ic_setting), contentDescription = "설정")
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(White)
                        .border(1.dp, Main_Navy, RoundedCornerShape(24.dp))
                        .padding(horizontal = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "알림",
                            fontSize = 18.sp,
                            color = Main_Navy,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.width(24.dp))

                        NoRippleSwitch(
                            checked = isAlarmEnabled,
                            onCheckedChange = { isAlarmEnabled = it },
                            checkedTrackColor = Main_Navy,
                            uncheckedTrackColor = Gray_01,
                            thumbColor = White
                        )
                    }
                }
            }
        }

        // 채팅방: 점 3개 메뉴 (제안서 보기, 기획안 보기, 계약 완료, 채팅 나가기)
        dest?.hasRoute(ChatRoom::class) == true -> {
            var showContractDialog by remember { mutableStateOf(false) }
            var showExitDialog by remember { mutableStateOf(false) }
            val roomId = navController.currentBackStackEntryAsState().value
                ?.toRoute<com.crayon.wisl.navigation.ChatRoom>()?.roomId

            Box {
                NoRippleIconButton(onClick = { showMenu = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_three_one),
                        contentDescription = "메뉴",
                        modifier = Modifier.size(28.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.align(Alignment.TopEnd),
                    containerColor = Color.Transparent,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = White,
                        border = androidx.compose.foundation.BorderStroke(
                            0.5.dp,
                            com.crayon.wisl.ui.theme.Dark_Navy_01
                        )
                    ) {
                        Column {
                            ChatMenuItem(
                                text = "제안서 보기",
                                topRounded = true,
                                bottomRounded = false
                            ) {
                                showMenu = false
                                // TODO: 제안서 상세 이동
                            }

                            Divider(thickness = 0.5.dp, color = com.crayon.wisl.ui.theme.Dark_Navy_01)

                            // 채팅 나가기
                            ChatMenuItem(
                                text = "기획안 보기",
                                topRounded = false,
                                bottomRounded = false
                            ) {
                                showMenu = false
                                // TODO: 기획안 상세 이동
                            }

                            Divider(thickness = 0.5.dp, color = com.crayon.wisl.ui.theme.Dark_Navy_01)
                            if (chatRoomContractStatus == "BEFORE_CONTRACT") {
                                ChatMenuItem(
                                    text = "계약 완료",
                                    topRounded = false,
                                    bottomRounded = true
                                ) {
                                    showMenu = false
                                    showContractDialog = true   // 다이얼로그 열기
                                }
                            }
                        }
                    }
                }

                // 계약 완료 다이얼로그
                if (showContractDialog) {
                    ContractCompleteDialog(
                        onDismiss = { showContractDialog = false },
                        onConfirm = {
                            showContractDialog = false
                            roomId?.let { id ->
                                onConfirmContract?.invoke(id)   // 여기서 API 호출 콜백 실행
                            }
                        }
                    )
                }
            }
        }


        else -> { /* no-op */ }
    }
}

@Composable
private fun ChatMenuItem(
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
            .background(if (pressed) com.crayon.wisl.ui.theme.Dark_Navy_01 else White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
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
            color = if (pressed) White else com.crayon.wisl.ui.theme.Dark_Navy_01,
            style = androidx.compose.ui.text.TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(false),
                lineHeight = 13.sp,
                lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                    alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                    trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
                )
            )
        )
    }
}