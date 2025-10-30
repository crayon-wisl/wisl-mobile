package com.crayon.wisl.ui.screens

import android.app.Activity
import android.util.Patterns
import android.widget.Toast
import androidx.compose.runtime.Composable
import com.crayon.wisl.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.LoginState
import com.crayon.wisl.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showEmailError by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val loginState by viewModel.loginState.collectAsState()

    val context = LocalContext.current
    val activity = context as? Activity

    // 로그인 중일 때는 버튼 비활성화
    val isLoading = loginState is LoginState.Loading

    // 로그인 상태 처리
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is LoginState.Success -> {
                onLoginSuccess()
                viewModel.resetState()
            }

            is LoginState.Error -> {
                Toast.makeText(
                    context,
                    state.message,  // "이메일 또는 비밀번호가 일치하지 않습니다." 표시
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetState()
            }

            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        // Logo
        Image(
            painter = painterResource(id = R.drawable.ic_wisl_logo),
            contentDescription = "Wisl Logo",
            modifier = Modifier.size(width = 200.dp, height = 160.dp)
        )

        Spacer(modifier = Modifier.height(36.dp))

        // 이메일 입력 필드
        CustomTextField(
            value = email,
            onValueChange = {
                email = it
                showEmailError = false
            },
            placeholder = "이메일",
            isError = showEmailError,
            errorMessage = "이메일 형식에 맞지 않습니다."
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 비밀번호 입력 필드
        CustomTextField(
            value = password,
            onValueChange = {
                password = it
                showPasswordError = false
            },
            placeholder = "비밀번호",
            isPassword = true,
            isError = showPasswordError,
            errorMessage = "비밀번호는 8자리 이상 입력해주세요."
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 로그인 버튼
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    color = Main_Navy,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    // 이메일과 비밀번호 형식 검증
                    val emailValid = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
                    val passwordValid = password.length >= 8

                    showEmailError = !emailValid
                    showPasswordError = !passwordValid

                    // 둘 다 유효할 때만 로그인 진행
                    if (emailValid && passwordValid) {
                        viewModel.loginWithEmail(email.trim(), password)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "로그인",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 비밀번호 찾기 / 회원가입
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 비밀번호 찾기 - clickable로 변경
            Text(
                text = "비밀번호 찾기",
                color = White,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
//                        onNavigateToForgotPassword()
                    }
                    .padding(8.dp)
            )

            // 회원가입 - clickable로 변경
            Text(
                text = "회원가입",
                color = Gray_01,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onNavigateToSignUp()
                    }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // SNS 계정으로 로그인 구분선
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
            Text(
                text = "SNS 계정으로 로그인",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Gray_01,
                fontSize = 12.sp
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SNS 로그인 버튼들
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.Center,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
            // Google 로그인
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            // Google 로그인
            Image(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = "Google Login",
                modifier = Modifier
                    .size(48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isLoading
                    ) {
                        if (!isLoading) {
                            activity?.let { viewModel.signInWithGoogle(it) }
                        }
                    }
            )
        }

//            Spacer(modifier = Modifier.width(32.dp))

            // Kakao 로그인
//            Image(
//                painter = painterResource(id = R.drawable.ic_kakao_logo),
//                contentDescription = "Kakao Login",
//                modifier = Modifier
//                    .size(48.dp)
//                    .clickable(
//                        interactionSource = remember { MutableInteractionSource() },
//                        indication = null
//                    ) {
//                        /* Kakao 로그인 */
//                    }
//            )

//            Spacer(modifier = Modifier.width(32.dp))

            // Naver 로그인
//            Image(
//                painter = painterResource(id = R.drawable.ic_naver_logo),
//                contentDescription = "Naver Login",
//                modifier = Modifier
//                    .size(48.dp)
//                    .clickable(
//                        interactionSource = remember { MutableInteractionSource() },
//                        indication = null
//                    ) {
//                        /* Naver 로그인 */
//                    }
//            )
//        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String = "",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isError) 64.dp else 56.dp)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = 1.5.dp,
                color = if (isError) Red else Main_Navy,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = if (isError) 8.dp else 0.dp
            ),
        contentAlignment = if (isError) Alignment.TopStart else Alignment.CenterStart
    ) {
        if (isError) {
            // 에러 상태: 위에 라벨, 아래 입력 필드
            Column {
                Text(
                    text = errorMessage,
                    color = Red,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(
                        color = Main_Navy,
                        fontSize = 18.sp
                    ),
                    cursorBrush = SolidColor(Main_Navy),
                    visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // 일반 상태: 라벨 없이 플레이스홀더와 입력 필드만
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = Main_Navy,
                    fontSize = 18.sp
                ),
                cursorBrush = SolidColor(Main_Navy),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = Gray_01,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}