package com.crayon.wisl.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.crayon.wisl.ui.screens.FundingScreen
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

// com.crayon.wisl.ui.components.CustomTopAppBar.kt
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
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back_btn),
                        contentDescription = "뒤로가기"
                    )
                }
            }
        },
        actions = actions,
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
        dest.hasRoute(ProposalDetail::class) -> {
            backStackEntry?.toRoute<ProposalDetail>()?.title ?: "기획안 글"
        }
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
        dest.hasRoute(IdeaDetail::class) -> {
            backStackEntry?.toRoute<IdeaDetail>()?.title ?: "아이디어 글"
        }
        dest.hasRoute(Alarm::class) -> "알림센터"
        dest.hasRoute(ProfileEdit::class) -> "프로필 수정"
        dest.hasRoute(Point::class) -> "포인트"
        dest.hasRoute(MyPost::class) -> "작성한 글 목록"
        dest.hasRoute(MyLikes::class) -> "좋아요 한 목록"
        dest.hasRoute(MyComments::class) -> "댓글단 글 목록"
        dest.hasRoute(MyFunding::class) -> "펀딩 후원 목록"
        dest.hasRoute(Funding::class) -> "펀딩"
        dest.hasRoute(MyContracts::class) -> "계약서 목록"
        dest.hasRoute(UpdatePassword::class) -> "비밀번호 변경"
        dest.hasRoute(FundingCheckout::class) -> "프로젝트 후원하기"
        dest.hasRoute(FundingDetail::class) -> {
            backStackEntry?.toRoute<FundingDetail>()?.title ?: "펀딩 글"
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
    onEditClick: () -> Unit = {}
) {
    val dest = navController.currentBackStackEntryAsState().value?.destination
    var showMenu by remember { mutableStateOf(false) }

    when {
        dest?.hasRoute(IdeaRegister::class) == true -> {
            // 등록 버튼
            TextButton(
                onClick = onRegisterClick,
                enabled = isRegisterEnabled
            ) {
                Text(
                    text = "등록",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isRegisterEnabled) Main_Navy else Gray_01
                )
            }
        }

        dest?.hasRoute(IdeaEdit::class) == true -> {
            TextButton(onClick = onEditClick, enabled = isEditEnabled) {
                Text(
                    text = "수정", fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    color = if (isEditEnabled) Main_Navy else Gray_01
                )
            }
        }

        dest?.hasRoute(Home::class) == true -> {
            IconButton(onClick = { navController.navigate(IdeaSearch) }) {
                Icon(painterResource(R.drawable.ic_search), contentDescription = "검색")
            }
            IconButton(onClick = { navController.navigate(Alarm) }) {
                Icon(painterResource(R.drawable.ic_alarm), contentDescription = "알림")
            }
        }

        dest?.hasRoute(Proposal::class) == true -> {
            IconButton(onClick = { navController.navigate(Alarm) }) {
                Icon(painterResource(R.drawable.ic_alarm), contentDescription = "알림")
            }
        }

        dest?.hasRoute(ProposalRegister::class) == true -> {
            // 등록 버튼
            TextButton(
                onClick = onRegisterClick,
                enabled = isRegisterEnabled
            ) {
                Text(
                    text = "등록",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isRegisterEnabled) Main_Navy else Gray_01
                )
            }
        }

        dest?.hasRoute(Profile::class) == true -> {
            var isAlarmEnabled by remember { mutableStateOf(true) }

            Box {
                IconButton(onClick = { showMenu = true }) {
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
                            .padding(horizontal = 8.dp),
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

                        Switch(
                            checked = isAlarmEnabled,
                            onCheckedChange = { isAlarmEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = White,
                                checkedTrackColor = Main_Navy,
                                uncheckedThumbColor = White,
                                uncheckedTrackColor = Gray_01
                            )
                        )
                    }
                }
            }
        }

        else -> { /* 다른 화면은 비움 */
        }
    }
}
