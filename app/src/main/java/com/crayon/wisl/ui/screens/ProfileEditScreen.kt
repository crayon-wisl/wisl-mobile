package com.crayon.wisl.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Light_Gray_03
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.ProfileViewModel
import com.crayon.wisl.viewmodel.UserInfoState

@Composable
fun ProfileEditScreen(
    onNavigateToBackScreen: () -> Unit,
    viewModel: ProfileViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    // ✅ ViewModel에서 사용자 정보 가져오기
    val userInfoState by viewModel.userInfoState.collectAsStateWithLifecycle()

    // ✅ 화면 진입 시 사용자 정보 로드
    LaunchedEffect(Unit) {
        viewModel.loadUserInfo()
    }

    // ✅ API 데이터로 초기화 (로딩 완료 후)
    val userInfo = (userInfoState as? UserInfoState.Success)?.userInfo

    var name by remember(userInfo) { mutableStateOf(userInfo?.nickname ?: "") }
    var email by remember(userInfo) { mutableStateOf(userInfo?.email ?: "") }
    var introduction by remember { mutableStateOf("바쁜 현대인들을 위한 숏 콘텐츠 마이슈 플랫폼 개발한 기업 IOI 주식회사 입니다") }  // TODO: API에 소개글 필드 추가 필요
    var selectedGender by remember(userInfo) { mutableStateOf(userInfo?.gender ?: "남") }
    var selectedAge by remember(userInfo) { mutableStateOf(userInfo?.age ?: "20대") }

    // ✅ 갤러리에서 선택한 이미지 URI 저장
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }

    // ✅ 갤러리 런처
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
    }

    // ✅ 로딩 중일 때 표시
    if (userInfoState is UserInfoState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Main_Navy)
        }
        return
    }

    // ✅ 에러 발생 시 표시
    if (userInfoState is UserInfoState.Error) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = (userInfoState as UserInfoState.Error).message,
                    color = com.crayon.wisl.ui.theme.Red,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.loadUserInfo() },
                    colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                ) {
                    Text("다시 시도", color = White)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // 프로필 이미지
        Box(
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        clip = false
                    )
                    .clip(CircleShape)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                if (profileImageUri != null) {
                    // ✅ 갤러리에서 선택한 이미지 표시
                    Image(
                        painter = rememberAsyncImagePainter(profileImageUri),
                        contentDescription = "프로필 이미지",
                        modifier = Modifier.size(100.dp)
                    )
                } else if (userInfo?.profileImage != null) {
                    // ✅ API에서 가져온 프로필 이미지 표시
                    Image(
                        painter = rememberAsyncImagePainter(userInfo.profileImage),
                        contentDescription = "프로필 이미지",
                        modifier = Modifier.size(100.dp)
                    )
                } else {
                    // ✅ 기본 아이콘 표시
                    Icon(
                        painter = painterResource(com.crayon.wisl.R.drawable.ic_profile_img_1),
                        contentDescription = "프로필 이미지",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(80.dp)
                    )
                }
            }

            // 수정 아이콘
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Main_Navy)
                    .clickable {
                        galleryLauncher.launch("image/*") // ✅ 갤러리 실행
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(com.crayon.wisl.R.drawable.ic_edit),
                    contentDescription = "편집",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 이름 입력 필드
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold
                ),
                decorationBox = { innerTextField ->
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(
                            color = Dark_Navy_01,
                            thickness = 1.dp
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 이메일 입력 필드
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                value = email,
                onValueChange = { }, // 빈 람다로 변경 불가능하게
                enabled = false, // 비활성화
                readOnly = true, // 읽기 전용
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    color = Light_Gray_03, // 약간 흐리게
                    fontWeight = FontWeight.SemiBold
                ),
                decorationBox = { innerTextField ->
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(
                            color = Dark_Navy_01,
                            thickness = 1.dp
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 소개글 입력 필드
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                value = introduction,
                onValueChange = { introduction = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold
                ),
                decorationBox = { innerTextField ->
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            if (introduction.isEmpty()) {
                                Text(
                                    text = "소개글을 입력하세요",
                                    fontSize = 20.sp,
                                    color = Light_Gray_03,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(
                            color = Dark_Navy_01,
                            thickness = 1.dp
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 성별 선택
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GenderButton(
                text = "남",
                isSelected = selectedGender == "남",
                onClick = { selectedGender = "남" },
                modifier = Modifier.weight(1f)
            )
            GenderButton(
                text = "여",
                isSelected = selectedGender == "여",
                onClick = { selectedGender = "여" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 연령대 선택
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AgeButton(
                text = "20대",
                isSelected = selectedAge == "20대",
                onClick = { selectedAge = "20대" },
                modifier = Modifier.weight(1f)
            )
            AgeButton(
                text = "30대",
                isSelected = selectedAge == "30대",
                onClick = { selectedAge = "30대" },
                modifier = Modifier.weight(1f)
            )
            AgeButton(
                text = "40대",
                isSelected = selectedAge == "40대",
                onClick = { selectedAge = "40대" },
                modifier = Modifier.weight(1f)
            )
            AgeButton(
                text = "50대",
                isSelected = selectedAge == "50대",
                onClick = { selectedAge = "50대" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // 프로필 수정 버튼
        Button(
            onClick = {
            /* 프로필 수정 로직 */
                onNavigateToBackScreen()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Main_Navy
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "프로필 수정",
                color = White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GenderButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Main_Navy else White,
            contentColor = if (isSelected) White else Main_Navy
        ),
        shape = RoundedCornerShape(8.dp),
        border = if (!isSelected) BorderStroke(1.5.dp, Main_Navy) else null,
        contentPadding = PaddingValues(0.dp) // ✅ 버튼 기본 패딩 제거
    ) {
        Text(
            text = text,
            // 필요 시 여기 숫자만 바꿔도 됨
            fontSize = 18.sp,
            lineHeight = 18.sp,                  // ✅ 줄 높이를 글자 크기와 동일하게
            maxLines = 1,                        // ✅ 무조건 한 줄
            softWrap = false,                    // ✅ 줄바꿈 금지
            overflow = TextOverflow.Ellipsis,    // ✅ 너무 크면 … 처리(튐 방지)
            color = if (isSelected) White else Main_Navy,
            fontWeight = FontWeight.Medium,
            style = TextStyle(
                platformStyle = PlatformTextStyle( // ✅ 안드로이드 폰트 기본 패딩 제거
                    includeFontPadding = false
                )
            )
        )
    }
}

@Composable
fun AgeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Main_Navy else White,
            contentColor = if (isSelected) White else Main_Navy
        ),
        shape = RoundedCornerShape(8.dp),
        border = if (!isSelected) BorderStroke(1.5.dp, Main_Navy) else null,
        contentPadding = PaddingValues(0.dp) // ✅ 버튼 기본 패딩 제거
    ) {
        Text(
            text = text,                         // "20대", "30대" 등
            fontSize = 16.sp,
            lineHeight = 16.sp,                  // ✅ 줄 높이를 글자 크기와 동일하게
            maxLines = 1,                        // ✅ 무조건 한 줄
            softWrap = false,                    // ✅ 줄바꿈 금지
            overflow = TextOverflow.Ellipsis,    // ✅ 너무 크면 … 처리
            color = if (isSelected) White else Main_Navy,
            fontWeight = FontWeight.Medium,
            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false   // ✅ 폰트 상하 여백 제거
                )
            )
        )
    }
}
