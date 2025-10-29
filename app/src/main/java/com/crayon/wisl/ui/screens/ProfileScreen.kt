package com.crayon.wisl.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Light_Gray
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.LogoutState
import com.crayon.wisl.viewmodel.ProfileViewModel
import com.crayon.wisl.viewmodel.UserInfoState

@Composable
fun ProfileScreen(
    onNavigateToProfileEdit: () -> Unit,
    onNavigateToPoint: () -> Unit,
    onNavigateToMyPost: () -> Unit,
    onNavigateToMyLikes: () -> Unit,
    onNavigateToMyComments: () -> Unit,
    onNavigateToMyFunding: () -> Unit,
    onNavigateToMyContracts: () -> Unit,
    onLogout: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToUpdatePassword: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val logoutState by viewModel.logoutState.collectAsState()
    val userInfoState by viewModel.userInfoState.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showAccountDeletionDialog by remember { mutableStateOf(false) }

    // 처음 진입 시 유저 정보 로드
    LaunchedEffect(Unit) {
        viewModel.loadUserInfo()
    }

    // 로그아웃 상태 처리
    LaunchedEffect(logoutState) {
        when (logoutState) {
            is LogoutState.Success -> {
                onNavigateToLogin()
                viewModel.resetLogoutState()
            }
            is LogoutState.Error -> {
                // TODO: 토스트 등 에러 표시
                viewModel.resetLogoutState()
            }
            else -> Unit
        }
    }

    // ====== UI에 바인딩할 표시값 계산 ======
    val (displayName, rightSmallLabel, displayEmail, displayPoint /*, profileImageUrl*/) =
        when (val s = userInfoState) {
            is UserInfoState.Success -> {
                val u = s.userInfo
                val isCompany = u.role.equals("COMPANY", ignoreCase = true)

                val name = if (isCompany) {
                    u.companyName.orDash()
                } else {
                    u.nickname.orDash()
                }

                val right = if (isCompany) {
                    // COMPANY: gender/age 자리엔 사업자번호
                    u.businessNumber.orDash()
                } else {
                    // USER: "남성 20대" 같은 형식 (없으면 ‘-’)
                    listOfNotNull(
                        u.gender?.takeIf { it.isNotBlank() },
                        u.age?.takeIf { it.isNotBlank() }
                    ).joinToString(" ").ifBlank { "-" }
                }

                val email = u.email
                val pointText = u.point.formatWithComma()

                // val imageUrl = u.profileImage // Coil 쓰면 이 값을 사용

                Quad(name, right, email, pointText /*, imageUrl*/)
            }
            is UserInfoState.Loading -> {
                // 로딩 중엔 자리값
                Quad("불러오는 중...", "-", "-", "0" /*, null*/)
            }
            is UserInfoState.Error, UserInfoState.Idle -> {
                Quad("닉네임", "정보 없음", "이메일", "0" /*, null*/)
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 프로필 카드
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Main_Navy),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // 프로필 정보
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfileEdit() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // ----- 프로필 이미지 -----
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        // 기본 아이콘 그대로 사용
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                            contentDescription = "Profile Image",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(52.dp)
                        )

                        // ※ Coil로 URL 이미지를 쓰고 싶다면:
                        // AsyncImage(
                        //   model = profileImageUrl,
                        //   contentDescription = "Profile Image",
                        //   modifier = Modifier.size(60.dp).clip(CircleShape)
                        // )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // 이름/라벨/이메일
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToProfileEdit() }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = displayName,
                                color = White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = rightSmallLabel,
                                color = White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = displayEmail,
                            color = Light_Gray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = White, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // ----- 포인트 섹션 -----
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToPoint() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Main_Navy)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(com.crayon.wisl.R.drawable.ic_point),
                            contentDescription = "Point Icon",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Point",
                            color = White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Text(
                            text = displayPoint,
                            color = White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ===== 이하 기존 코드 동일 (활동/계정설정/다이얼로그 등) =====
        Text(
            text = "활동",
            fontSize = 16.sp,
            color = Dark_Navy_01,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = Dark_Navy_01, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column {
                MenuItemRow("작성한 글 목록", onClick = onNavigateToMyPost)
                MenuItemRow("좋아요 목록", onClick = onNavigateToMyLikes)
                MenuItemRow("댓글단 글 목록", onClick = onNavigateToMyComments)
                MenuItemRow("펀딩 후원 목록", onClick = onNavigateToMyFunding)
                MenuItemRow("계약서 목록", onClick = onNavigateToMyContracts)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "계정설정",
            fontSize = 16.sp,
            color = Dark_Navy_01,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = Dark_Navy_01, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                MenuItemRow("로그아웃", onClick = { showLogoutDialog = true })
                MenuItemRow("비밀번호 변경", onClick = onNavigateToUpdatePassword)
                MenuItemRow("회원탈퇴", onClick = { showAccountDeletionDialog = true })
            }
        }
    }

    if (showLogoutDialog) {
        LogoutDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            viewModel = viewModel
        )
    }
    if (showAccountDeletionDialog) {
        AccountDeletionDialog(
            onDismiss = { showAccountDeletionDialog = false },
            onConfirm = {
                showAccountDeletionDialog = false
                onDeleteAccount()
            }
        )
    }
}

/** 작은 유틸들 */
private fun String?.orDash(): String = this?.takeIf { it.isNotBlank() } ?: "-"
private fun Int.formatWithComma(): String =
    java.text.NumberFormat.getNumberInstance().format(this)

private data class Quad(
    val a: String, val b: String, val c: String, val d: String
    // , val e: String?   // profileImageUrl 사용 시 확장
)


@Composable
private fun LogoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    viewModel: ProfileViewModel
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(1.dp, Main_Navy)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목과 내용
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "로그아웃",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Main_Navy
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "로그아웃을 원하시나요?",
                        fontSize = 16.sp,
                        color = Light_Gray_03,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Divider(color = Main_Navy, thickness = 1.dp)

                // 버튼 영역
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    // 취소 버튼
                    val cancelInteractionSource = remember { MutableInteractionSource() }
                    val isCancelPressed by cancelInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (isCancelPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = cancelInteractionSource,
                                indication = null
                            ) { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "취소",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCancelPressed) White else Main_Navy
                        )
                    }

                    // 세로 구분선
                    Divider(
                        color = Main_Navy,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                    )

                    // 확인 버튼
                    val confirmInteractionSource = remember { MutableInteractionSource() }
                    val isConfirmPressed by confirmInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (isConfirmPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = confirmInteractionSource,
                                indication = null
                            ) {
                                onConfirm()
                                viewModel.logout()
                              },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "확인",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isConfirmPressed) White else Main_Navy
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountDeletionDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(1.dp, Main_Navy)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목과 내용
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "회원탈퇴",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Main_Navy
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "정말 탈퇴하시겠습니까?",
                        fontSize = 16.sp,
                        color = Light_Gray_03,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Divider(color = Main_Navy, thickness = 1.dp)

                // 버튼 영역
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    // 취소 버튼
                    val cancelInteractionSource = remember { MutableInteractionSource() }
                    val isCancelPressed by cancelInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (isCancelPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = cancelInteractionSource,
                                indication = null
                            ) { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "취소",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCancelPressed) White else Main_Navy
                        )
                    }

                    // 세로 구분선
                    Divider(
                        color = Main_Navy,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                    )

                    // 확인 버튼
                    val confirmInteractionSource = remember { MutableInteractionSource() }
                    val isConfirmPressed by confirmInteractionSource.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (isConfirmPressed) Main_Navy else White)
                            .clickable(
                                interactionSource = confirmInteractionSource,
                                indication = null
                            ) { onConfirm() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "확인",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isConfirmPressed) White else Main_Navy
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun MenuItemRow(text: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            color = Dark_Navy_01,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(com.crayon.wisl.R.drawable.ic_left_arrow),
            contentDescription = null,
            tint = Dark_Navy_01,
            modifier = Modifier.size(26.dp)
        )
    }
}