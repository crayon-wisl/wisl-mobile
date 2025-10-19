package com.crayon.wisl.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.crayon.wisl.navigation.Home
import com.crayon.wisl.navigation.IdeaDetail
import com.crayon.wisl.navigation.IdeaEdit
import com.crayon.wisl.navigation.IdeaRegister
import com.crayon.wisl.navigation.IdeaSearch
import com.crayon.wisl.navigation.Login
import com.crayon.wisl.navigation.Onboarding
import com.crayon.wisl.navigation.Profile
import com.crayon.wisl.navigation.ProfileEdit
import com.crayon.wisl.navigation.Proposal
import com.crayon.wisl.navigation.SignUp
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy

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
        dest.hasRoute(Home::class)     -> "홈"
        dest.hasRoute(Proposal::class) -> "기획안"
        dest.hasRoute(Profile::class)  -> "프로필"
        dest.hasRoute(Onboarding::class) -> "회원가입"
        dest.hasRoute(SignUp::class) -> "일반 회원가입"
        dest.hasRoute(CompanySignUp::class) -> "기업 회원가입"
        dest.hasRoute(ForgotPassword::class) -> "비밀번호 찾기"
        dest.hasRoute(IdeaSearch::class) -> "검색"
        dest.hasRoute(IdeaRegister::class) -> "아이디어 등록"
        dest.hasRoute(IdeaEdit::class)      -> "아이디어 수정"
        dest.hasRoute(IdeaDetail::class) -> {
            backStackEntry?.toRoute<IdeaDetail>()?.title ?: "아이디어 글"
        }
        dest.hasRoute(Alarm::class) -> "알림센터"
        dest.hasRoute(ProfileEdit::class) -> "프로필 수정"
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
                Text(text = "수정", fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    color = if (isEditEnabled) Main_Navy else Gray_01)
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
        dest?.hasRoute(Profile::class) == true -> {
            IconButton(onClick = { navController.navigate(Profile) }) {
                Icon(painterResource(R.drawable.ic_setting), contentDescription = "설정")
            }
        }
        else -> { /* 다른 화면은 비움 */ }
    }
}
