package com.crayon.wisl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.crayon.wisl.navigation.AppNavHost
import com.crayon.wisl.navigation.BottomNavigationBar
import com.crayon.wisl.navigation.shouldShowBottomBar
import com.crayon.wisl.ui.components.CustomTopAppBar
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.WislTheme
import androidx.navigation.NavDestination.Companion.hasRoute
import com.crayon.wisl.navigation.topLevelRoutes
import com.crayon.wisl.ui.components.TopBarActions
import com.crayon.wisl.ui.components.getTopBarTitle
import com.crayon.wisl.ui.components.shouldShowTopBar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WislTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(White)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .clearFocusOnTapOutside()
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val entry = navController.currentBackStackEntryAsState().value
    val dest = entry?.destination

    // 등록 버튼 활성화 상태
    var isRegisterEnabled by remember { mutableStateOf(false) }
    var onRegisterClick by remember { mutableStateOf({}) }

    var isEditEnabled by remember { mutableStateOf(false) }
    var onEditClick by remember { mutableStateOf({}) }

    // 🔹 현재 목적지가 topLevelRoutes 중 하나인지 확인
    val isTopLevel = dest?.hierarchy?.any { d ->
        topLevelRoutes.any { route -> d.hasRoute(route.route::class) }
    } == true

    Scaffold(
        containerColor = White,
        topBar = {
            if (shouldShowTopBar(navController)) {
                CustomTopAppBar(
                    title = getTopBarTitle(navController),
                    // 탑레벨이면 뒤로가기 제거, 아니면 popBackStack
                    onBackClick = if (isTopLevel) null else {
                        { navController.popBackStack() }
                    },
                    actions = {
                        TopBarActions(
                            navController = navController,
                            isRegisterEnabled = isRegisterEnabled,
                            onRegisterClick = onRegisterClick,
                            isEditEnabled = isEditEnabled,
                            onEditClick = onEditClick
                        )
                    }
                )
            }
        },
        bottomBar = {
            if (shouldShowBottomBar(navController)) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            Modifier.padding(innerPadding),
            onRegisterStateChanged = { enabled -> isRegisterEnabled = enabled },
            onRegisterClickChanged = { callback -> onRegisterClick = callback },
            onEditStateChanged = { enabled -> isEditEnabled = enabled },
            onEditClickChanged = { callback -> onEditClick = callback }
        )
    }
}

fun Modifier.clearFocusOnTapOutside(): Modifier = composed {
    val focus = LocalFocusManager.current
    pointerInput(Unit) {
        detectTapGestures(onTap = { focus.clearFocus() })
    }
}




