package com.crayon.wisl

import com.crayon.wisl.util.TokenManager
import android.content.ContentValues
import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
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
import androidx.navigation.NavHostController
import com.crayon.wisl.fcm.NotificationChannels
import com.crayon.wisl.fcm.NotificationPermissionRequester
import com.crayon.wisl.navigation.ChatRoom
import com.crayon.wisl.navigation.topLevelRoutes
import com.crayon.wisl.repository.AuthRepository
import com.crayon.wisl.ui.components.TopBarActions
import com.crayon.wisl.ui.components.getTopBarTitle
import com.crayon.wisl.ui.components.shouldShowTopBar
import com.crayon.wisl.viewmodel.ChatRoomViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    @Inject
    lateinit var authRepository: AuthRepository

    companion object {
        val deepLinkIntents = kotlinx.coroutines.flow.MutableSharedFlow<Intent>(
            extraBufferCapacity = 1
        )
        private const val TAG = "MainActivity"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationChannels.createDefaultChannel(this)

        // FCM 토큰 확인 (디버그용)
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            android.util.Log.i("FCM", "현재 토큰: $token")
        }

        // 최초 Intent 처리
        intent?.let { emitDeepLinkIntent(it) }


        enableEdgeToEdge()
        setContent {
            NotificationPermissionRequester(
                autoRequest = true,
                onGranted = {  }
            )

            WislTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(White)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .clearFocusOnTapOutside()
                ) {
                    val nav = rememberNavController()
                    MainScreen(nav)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        emitDeepLinkIntent(intent) // 포그라운드에서 알림 클릭 시
    }

    private fun emitDeepLinkIntent(intent: Intent) {
        android.util.Log.d(
            "DeepLink",
            "emit intent: action=${intent.action}, extras=${intent.extras}"
        )

        val hasDeepLinkInfo = intent.hasExtra("deeplink_type")
        if (hasDeepLinkInfo) {
            deepLinkIntents.tryEmit(intent)
        }
    }

    // FCM 토큰 등록 함수
    private fun registerFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d(ContentValues.TAG, "FCM 토큰 가져오기 성공: ${token.take(20)}...")

                lifecycleScope.launch {
                    authRepository.updateFcmToken(token).onSuccess {
                        Log.d(ContentValues.TAG, "앱 시작 시 FCM 토큰 등록 성공 ✅")
                    }.onFailure { e ->
                        Log.e(ContentValues.TAG, "앱 시작 시 FCM 토큰 등록 실패: ${e.message}")
                    }
                }
            } else {
                Log.e(ContentValues.TAG, "FCM 토큰 가져오기 실패", task.exception)
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(navController: NavHostController) {
    val entry = navController.currentBackStackEntryAsState().value
    val dest = entry?.destination

    val chatRoomViewModel: ChatRoomViewModel? =
        if (dest?.hasRoute(ChatRoom::class) == true && entry != null) {
            hiltViewModel(entry)
        } else null

    // 등록 버튼 활성화 상태
    var isRegisterEnabled by remember { mutableStateOf(false) }
    var onRegisterClick by remember { mutableStateOf({}) }

    var isEditEnabled by remember { mutableStateOf(false) }
    var onEditClick by remember { mutableStateOf({}) }

    // 현재 목적지가 topLevelRoutes 중 하나인지 확인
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
                            onEditClick = onEditClick,
                            onConfirmContract = { roomId ->
                                chatRoomViewModel?.completeContract(roomId) { ok ->
                                    // 필요하면 스낵바/토스트로 안내
                                    // ok == true → 성공
                                }
                            },
                            onExitChatRoom = { roomId ->
                                chatRoomViewModel?.exitChatRoom(roomId) { ok ->
                                    if (ok) {
                                        navController.popBackStack()
                                    }
                                }
                            },
                            chatRoomContractStatus = chatRoomViewModel?.uiState?.value?.let { state ->
                                if (state is com.crayon.wisl.viewmodel.ChatRoomUiState.Success) {
                                    state.contractStatus
                                } else null
                            }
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




