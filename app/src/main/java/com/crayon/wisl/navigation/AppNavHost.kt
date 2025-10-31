package com.crayon.wisl.navigation

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.crayon.wisl.MainActivity
import com.crayon.wisl.activity.PaymentsActivity
import com.crayon.wisl.data.response.IdeaEditDto
import com.crayon.wisl.ui.screens.AlarmScreen
import com.crayon.wisl.ui.screens.ChatRoomScreen
import com.crayon.wisl.ui.screens.ChatScreen
import com.crayon.wisl.ui.screens.CompanySignUpScreen
import com.crayon.wisl.ui.screens.ForgotPasswordScreen
import com.crayon.wisl.ui.screens.FundingCheckoutScreen
import com.crayon.wisl.ui.screens.FundingDetailScreen
import com.crayon.wisl.ui.screens.FundingRegisterScreen
import com.crayon.wisl.ui.screens.FundingScreen
import com.crayon.wisl.ui.screens.HomeScreen
import com.crayon.wisl.ui.screens.IdeaDetailScreen
import com.crayon.wisl.ui.screens.IdeaEditScreen
import com.crayon.wisl.ui.screens.IdeaRegisterScreen
import com.crayon.wisl.ui.screens.IdeaSearchScreen
import com.crayon.wisl.ui.screens.LoginScreen
import com.crayon.wisl.ui.screens.MyCommentsScreen
import com.crayon.wisl.ui.screens.MyContractsScreen
import com.crayon.wisl.ui.screens.MyFundingScreen
import com.crayon.wisl.ui.screens.MyLikesScreen
import com.crayon.wisl.ui.screens.MyPostScreen
import com.crayon.wisl.ui.screens.PointScreen
import com.crayon.wisl.ui.screens.ProfileEditScreen
import com.crayon.wisl.ui.screens.ProfileScreen
import com.crayon.wisl.ui.screens.ProposalDetailScreen
import com.crayon.wisl.ui.screens.ProposalOfferScreen
import com.crayon.wisl.ui.screens.ProposalRegisterScreen
import com.crayon.wisl.ui.screens.ProposalScreen
import com.crayon.wisl.ui.screens.SignUpScreen
import com.crayon.wisl.ui.screens.UpdatePasswordScreen
import com.crayon.wisl.ui.screens.UserTypeSelectionScreen
import com.crayon.wisl.ui.screens.sampleFundingDetail
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.viewmodel.AlarmViewModel
import com.crayon.wisl.viewmodel.ChatViewModel
import com.crayon.wisl.viewmodel.HomeViewModel
import com.crayon.wisl.viewmodel.IdeaDetailViewModel
import com.crayon.wisl.viewmodel.IdeaEditViewModel
import com.crayon.wisl.viewmodel.IdeaRegisterViewModel
import com.crayon.wisl.viewmodel.PlanningDetailViewModel
import com.crayon.wisl.viewmodel.LoginViewModel

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onRegisterStateChanged: (Boolean) -> Unit = {},
    onRegisterClickChanged: (() -> Unit) -> Unit = {},
    onEditStateChanged: (Boolean) -> Unit = {},
    onEditClickChanged: (() -> Unit) -> Unit = {}
) {
    // ViewModel 초기화
    val homeViewModel: HomeViewModel = hiltViewModel()
    val alarmViewModel: AlarmViewModel = hiltViewModel()
    val loginViewModel: LoginViewModel = hiltViewModel()
    val chatViewModel: ChatViewModel = hiltViewModel()

    // 🔥 자동 로그인 체크 추가
    var isCheckingAuth by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf<Any>(Login) }

    LaunchedEffect(Unit) {
        // 자동 로그인 체크
        val canAutoLogin = loginViewModel.tokenManager.canAutoLogin()

        if (canAutoLogin) {
            // 토큰 정보 로그 출력
            val accessToken = loginViewModel.tokenManager.getAccessToken()
            val refreshToken = loginViewModel.tokenManager.getRefreshToken()
            val isAccessValid = loginViewModel.tokenManager.isAccessTokenValid()
            val isRefreshValid = loginViewModel.tokenManager.isRefreshTokenValid()

            Log.d("AppNavHost", "========== 자동 로그인 정보 ==========")
            Log.d("AppNavHost", "AccessToken: $accessToken")
            Log.d("AppNavHost", "RefreshToken: $refreshToken")
            Log.d("AppNavHost", "AccessToken 유효: $isAccessValid")
            Log.d("AppNavHost", "RefreshToken 유효: $isRefreshValid")
            Log.d("AppNavHost", "자동 로그인 성공 ✅ - Home으로 이동")
            Log.d("AppNavHost", "=====================================")

            // FCM 토큰 업데이트
            loginViewModel.updateFcmToken()

            startDestination = Home
        } else {
            Log.d("AppNavHost", "자동 로그인 실패 ❌ - Login으로 이동")
            startDestination = Login
        }

        isCheckingAuth = false
    }

    // 🔥 자동 로그인 체크 중에는 빈 화면 표시
    if (isCheckingAuth) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // AppNavHost에서 딥링크 처리 부분
    LaunchedEffect(Unit) {
        MainActivity.deepLinkIntents.collect { intent ->
            val deeplinkType = intent.getStringExtra("deeplink_type") ?: return@collect

            android.util.Log.d("DeepLink", "포그라운드 딥링크 처리: type=$deeplinkType")

            when (deeplinkType) {
                "chat" -> {
                    navController.navigate(Chat) {
                        launchSingleTop = true
                    }
                }
                "contract" -> {
                    navController.navigate(MyContracts) {
                        launchSingleTop = true
                    }
                }
                "idea_detail" -> {
                    // TODO: 아이디어 목록 화면으로 이동
                    navController.navigate(Home) {
                        launchSingleTop = true
                    }
                }
                "plan_detail" -> {
                    navController.navigate(Proposal) {
                        launchSingleTop = true
                    }
                }
                "funding_detail" -> {
                    navController.navigate(Funding) {
                        launchSingleTop = true
                    }
                }
                "comment_detail" -> {
                    navController.navigate(MyComments) {
                        launchSingleTop = true
                    }
                }
                "proposal_detail" -> {
                    navController.navigate(Proposal) {
                        launchSingleTop = true
                    }
                }
                "main" -> {
                    navController.navigate(Home) {
                        popUpTo(Home) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }

            // 처리 완료 후 intent extras 정리
            intent.removeExtra("deeplink_type")
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Home) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Onboarding)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(ForgotPassword)
                }
            )
        }
        composable<Home> {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToIdeaRegister = {
                    navController.navigate(IdeaRegister)
                },
                onNavigateToIdeaDetail = { ideaId, title ->
                    navController.navigate(IdeaDetail(ideaId = ideaId, title = title))
                }
            )
        }

        composable<Proposal> {
            ProposalScreen(
                onClickAdd = { navController.navigate(ProposalRegister) },
                onClickItem = { item ->
                    navController.navigate(ProposalDetail(id = item.id, title = item.title))
                },
                onNavigateToHome = {
                    navController.navigate(Home) {
                        popUpTo(Home) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ProposalDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<ProposalDetail>()
            val id = args.id

            val vm: PlanningDetailViewModel = hiltViewModel()
            val state by vm.state.collectAsState()

            LaunchedEffect(id) {
                vm.loadDetail(id)
            }

            ProposalDetailScreen(
                item = state.item,
                onBack = { navController.popBackStack() },
                onOpenOffer = { offer ->
                    navController.navigate(ProposalOffer(id = offer.id, author = offer.author))
                }
            )
        }

        // AppNavHost()
        composable<ProposalRegister> {
            ProposalRegisterScreen(
                onBack = { navController.popBackStack() },
                onRegisterStateChanged = { enabled -> onRegisterStateChanged(enabled) },
                onRegisterClickChanged = { callback -> onRegisterClickChanged(callback) }
            )
        }

        composable<ProposalOffer> { backStackEntry ->
            val args = backStackEntry.toRoute<ProposalOffer>()

            // TODO: 실제로는 args.id 로 서버에서 제안서 PDF 목록을 받아오세요.

            ProposalOfferScreen(
                author = args.author,
                pdfs =          listOf(
                ),
                onDecline = { /* API: 거절 */ navController.popBackStack() },
                onAccept  = { /* API: 수락 */  navController.popBackStack() }
            )
        }


        composable<Funding> {
            FundingScreen(
                onClickAdd = { navController.navigate(FundingRegister) },
                onClickItem = { item ->
                    // navigation 라우트로 타입-세이프 이동
                    navController.navigate(
                        FundingDetail(
                            id = item.id,
                            title = item.title,
                        )
                    )
                }
            )
        }

        composable<FundingRegister> {
            FundingRegisterScreen(
                onBack = { navController.popBackStack() },
                onRegisterStateChanged = { enabled -> onRegisterStateChanged(enabled) },
                onRegisterClickChanged = { callback -> onRegisterClickChanged(callback) }
            )
        }


        composable<FundingDetail> {  backStackEntry ->
            // 라우트 인자 파싱
            val args = backStackEntry.toRoute<FundingDetail>()

            // 실제 상세 데이터 로드 (여기선 샘플로 대체)
            //    주의: ui.screens 쪽의 모델과 navigation 라우트명이 같으니 풀 패키지로 구분
            val detail = remember(args.id) {
                sampleFundingDetail().copy(
                    id = args.id,
                    title = args.title
                )
            }

            FundingDetailScreen(
                detail = detail,
                onBack = { navController.popBackStack() },
                onSupportClick = { /* TODO: 후원 플로우 */ },
                navController = navController
            )
        }

        composable<FundingCheckout> { FundingCheckoutScreen(navController) }

        composable<Chat> {
            ChatScreen(
                onOpenChat = { room ->
                    // ✅ roomId와 roomTitle을 담아 ChatRoomScreen으로 이동
                    navController.navigate(
                        ChatRoom(
                            roomId = room.roomId,
                            roomTitle = "사용자 ${room.otherUserId}"
                        )
                    )
                },
                onEmptyCtaClick = {
                    // 제안서 화면 등으로 이동
                    navController.navigate(ProposalRegister)
                }
            )
        }

        composable<Profile> {
            ProfileScreen(
                onNavigateToProfileEdit = {
                    navController.navigate(ProfileEdit)
                },
                onNavigateToPoint = {
                    navController.navigate(Point)
                },
                onNavigateToMyPost = {
                    navController.navigate(MyPost)
                },
                onNavigateToMyLikes = {
                    navController.navigate(MyLikes)
                },
                onNavigateToMyComments = {
                    navController.navigate(MyComments)
                },
                onNavigateToMyFunding = {
                    navController.navigate(MyFunding)
                },
                onNavigateToMyContracts = {
                    navController.navigate(MyContracts)
                },
                onNavigateToUpdatePassword = {
                    navController.navigate(UpdatePassword)
                },
                onNavigateToLogin = {
                    navController.navigate(Login) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<SignUp> {
            SignUpScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onNavigateToMain = {
                    navController.navigate(Home) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Onboarding> {
            UserTypeSelectionScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onGeneralUserSignUpClick = {
                    navController.navigate(SignUp)
                },
                onCompanyUserSignUpClick = {
                    navController.navigate(CompanySignUp)
                }
            )
        }

        composable<CompanySignUp> {
            CompanySignUpScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onNavigateToMain = {
                    navController.navigate(Home) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ForgotPassword> {
            ForgotPasswordScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
            )
        }

        composable<IdeaSearch> {
            IdeaSearchScreen(
                onSearch = { query ->
                    homeViewModel.setSearchQuery(query)
                    navController.popBackStack()
                },
            )
        }

        composable<IdeaRegister> {
            val viewModel: IdeaRegisterViewModel = hiltViewModel()
            IdeaRegisterScreen(
                viewModel = viewModel,
                onSuccess = { ideaId ->
                    // ✅ 등록 성공 후 홈으로 이동하면서 갱신 플래그 설정
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("shouldRefresh", true)

                    navController.popBackStack()  // ✅ popBackStack 사용
                },
                showMessage = { message ->
                    android.util.Log.d("IdeaRegister", message)
                },
                isRegisterEnabled = { enabled ->
                    // 사용되지 않는 파라미터 (deprecated)
                },
                onRegisterEnabledChanged = { enabled ->
                    onRegisterStateChanged(enabled)
                },
                provideRegisterAction = { action ->
                    onRegisterClickChanged(action ?: {})
                }
            )
        }

        composable<IdeaDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<IdeaDetail>()
            val ideaId = args.ideaId

            val viewModel: IdeaDetailViewModel = hiltViewModel()

            val ideaDetail by viewModel.ideaDetail.collectAsStateWithLifecycle()
            val comments by viewModel.comments.collectAsStateWithLifecycle()
            val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
            val isDeleted by viewModel.isDeleted.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
            val likeInFlight by viewModel.likeInFlight.collectAsStateWithLifecycle()
            val sendInFlight by viewModel.commentInFlight.collectAsStateWithLifecycle()

            LaunchedEffect(ideaId) {
                Log.d("AppNavHost", "📍 아이디어 상세 화면 진입 (ideaId=$ideaId)")
                viewModel.loadIdeaDetail(ideaId)
            }

            // ✅ 삭제 성공 시 이전 화면으로 돌아가면서 홈 갱신
            LaunchedEffect(isDeleted) {
                if (isDeleted) {
                    Log.d("AppNavHost", "✅ 아이디어 삭제 성공 - 홈으로 이동")
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("shouldRefresh", true)
                    navController.popBackStack()
                }
            }

//            // ✅ 토스트 메시지 표시
//            toastMessage?.let { message ->
//                LaunchedEffect(message) {
//                    android.widget.Toast.makeText(
//                        navController.context,
//                        message,
//                        android.widget.Toast.LENGTH_SHORT
//                    ).show()
//                    // 필요하면 VM에 message 클리어 함수 두고 호출
//                    // viewModel.clearToast()
//                }
//            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Main_Navy)
                }
            } else {
                ideaDetail?.let { detail ->
                    IdeaDetailScreen(
                        ideaDetail = detail,
                        comments = comments,
                        onNavigateToIdeaEdit = { navController.navigate(IdeaEdit) },
                        onDeleteIdea = { id ->
                            Log.d("AppNavHost", "🗑️ 아이디어 삭제 요청 (ideaId=$id)")
                            viewModel.deleteIdea(id)
                        },
                        onToggleLike = { viewModel.toggleLike() },
                        likeInFlight = likeInFlight,
                        onSendComment = { content -> viewModel.postComment(detail.ideaId, content) },
                        sendInFlight = sendInFlight,
                        onUpdateComment = { commentId, content ->
                            Log.d("AppNavHost", "✏️ 댓글 수정 요청 (commentId=$commentId)")
                            viewModel.updateComment(detail.ideaId, commentId, content)
                        },
                        onDeleteComment = { commentId ->
                            Log.d("AppNavHost", "🗑️ 댓글 삭제 요청 (commentId=$commentId)")
                            viewModel.deleteComment(detail.ideaId, commentId)
                        },
                        onToggleCommentLike = { commentId ->
                            Log.d("AppNavHost", "❤️ 댓글 좋아요 토글 요청 (commentId=$commentId)")
                            viewModel.toggleCommentLike(detail.ideaId, commentId)
                        }
                    )
                }
            }
        }


        composable<IdeaEdit> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(IdeaDetail::class)
            }

            val ideaDetailViewModel: IdeaDetailViewModel = hiltViewModel(parentEntry)
            val ideaDetail by ideaDetailViewModel.ideaDetail.collectAsStateWithLifecycle()

            val viewModel: IdeaEditViewModel = hiltViewModel()

            ideaDetail?.let { detail ->
                val editDto = IdeaEditDto(
                    id = detail.ideaId.toLong(),
                    title = detail.title,
                    content = detail.content,
                    category = detail.category,
                    imageUrls = detail.imageUrls  // ✅ 리스트 그대로 전달
                )

                IdeaEditScreen(
                    ideaEditDto = editDto,
                    viewModel = viewModel,
                    onSuccess = {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("shouldRefresh", true)

                        navController.popBackStack()
                    },
                    showMessage = { message ->
                        android.util.Log.d("IdeaEdit", message)
                        // TODO: 실제 Toast 메시지 표시
                    },
                    isEditEnabled = { enabled ->
                        // deprecated
                    },
                    onEditEnabledChanged = { enabled ->
                        onEditStateChanged(enabled)
                    },
                    provideEditAction = { action ->
                        onEditClickChanged(action ?: {})
                    }
                )
            } ?: run {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Main_Navy)
                }
            }
        }

        composable<Alarm> {
            AlarmScreen(
                viewModel = alarmViewModel
            )
        }

        composable<ProfileEdit> {
            ProfileEditScreen(
                onNavigateToBackScreen = {
                    navController.navigateUp()
                }
            )
        }

        composable<Point> {
            val context = androidx.compose.ui.platform.LocalContext.current
            PointScreen(
                onNavigateToPointCharge = {
                    // PaymentsActivity로 이동
                    val intent = Intent(context, PaymentsActivity::class.java).apply {
                        putExtra("articleTitle", "포인트 충전")
                        putExtra("orderNum", "POINT_${System.currentTimeMillis()}")
                        putExtra("amount", 1000) // 기본 충전 금액 (원하는 금액으로 변경)
                    }
                    context.startActivity(intent)
                },
            )
        }

        composable<MyPost> {
            MyPostScreen(
                onNavigateToIdeaDetail = { ideaId, title ->
                    navController.navigate(IdeaDetail(ideaId = ideaId, title = title))
                }
            )
        }

        composable<MyLikes> {
            MyLikesScreen()
        }

        composable<MyComments> {
            MyCommentsScreen()
        }

        composable<MyFunding> {
            MyFundingScreen()
        }

        composable<MyContracts> {
            MyContractsScreen()
        }

        composable<UpdatePassword> {
            UpdatePasswordScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                }
            )
        }

        composable<ChatRoom> { backStackEntry ->
            val args = backStackEntry.toRoute<ChatRoom>()

            ChatRoomScreen(
                roomId = args.roomId
            )
        }

    }
}