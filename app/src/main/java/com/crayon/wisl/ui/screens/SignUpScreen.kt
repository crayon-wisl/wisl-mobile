package com.crayon.wisl.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.EmailCheckState
import com.crayon.wisl.viewmodel.NicknameCheckState
import com.crayon.wisl.viewmodel.SignUpState
import com.crayon.wisl.viewmodel.SignUpViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SignUpScreen(
    onBackPressedCallback: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }

    var currentStep by remember { mutableStateOf(1) }

    var showRequestButton by remember { mutableStateOf(false) }
    var showVerificationField by remember { mutableStateOf(false) }
    var showNextButton by remember { mutableStateOf(false) }
    var showEmailError by remember { mutableStateOf(false) }
    var showVerificationError by remember { mutableStateOf(false) }
    var showNicknameError by remember { mutableStateOf(false) }
    var showPasswordField by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }
    var showPasswordConfirmField by remember { mutableStateOf(false) }
    var showPasswordConfirmError by remember { mutableStateOf(false) }
    var nicknameCheckInProgress by remember { mutableStateOf(false) }

    val emailCheckState by viewModel.emailCheckState.collectAsState()

    var selectedGender by remember { mutableStateOf<String?>(null) }
    var showAgeButtons by remember { mutableStateOf(false) }
    var selectedAge by remember { mutableStateOf<String?>(null) }
    var showSignupButton by remember { mutableStateOf(false) }

    val ageGroups = listOf("20대", "30대", "40대", "50대", "60대")

    // 이메일 형식
    fun isEmailFormatValid(target: String) =
        target.matches(Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"))

    // 닉네임 형식
    fun isNicknameFormatValid(target: String) =
        target.length in 2..10 && target.matches(Regex("[가-힣a-zA-Z0-9]+"))

    val isPasswordValid = remember(password) { password.length >= 8 }
    val isPasswordConfirmValid = remember(password, passwordConfirm) {
        passwordConfirm.isNotEmpty() && password == passwordConfirm
    }

    val shakeOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val verificationFocusRequester = remember { FocusRequester() }
    val nicknameFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val passwordConfirmFocusRequester = remember { FocusRequester() }

    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    val nicknameCheckState by viewModel.nicknameCheckState.collectAsState()

    val signUpState by viewModel.signUpState.collectAsState()

    // === Fake 설정 ===
    val useFakeChecks = true // 더미 스위치
    val DUMMY_PASS_EMAIL = "a@test.com" // 더미 이메일
    val DUMMY_PASS_NICKNAME = "test" // 더미 닉네임 추가

    LaunchedEffect(signUpState) {
        when (signUpState) {
            is SignUpState.Success -> {
                Log.d("SignUpScreen", "회원가입 성공!")
                onNavigateToMain()
            }
            is SignUpState.Error -> {
                val error = (signUpState as SignUpState.Error).message
                Log.e("SignUpScreen", "회원가입 실패: $error")
                // TODO: 에러 토스트 메시지 표시
            }
            else -> {}
        }
    }

    // ---------- 이메일 디바운스 + 더미 패스 ----------
    LaunchedEffect(Unit) {
        snapshotFlow { email.trim() }
            .debounce(500)
            .distinctUntilChanged()
            .collectLatest { typed ->
                if (currentStep != 1) return@collectLatest

                // 공백 → 초기화
                if (typed.isBlank()) {
                    showEmailError = false
                    showRequestButton = false
                    showVerificationField = false
                    viewModel.resetEmailCheck()
                    return@collectLatest
                }

                // 형식 선검사 (로컬)
                if (!isEmailFormatValid(typed)) {
                    showEmailError = true
                    showRequestButton = false
                    showVerificationField = false
                    viewModel.resetEmailCheck()
                    // 흔들림
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                    return@collectLatest
                }

                // 더미 이메일이면 즉시 "성공 통과" 상태로 전이
                if (useFakeChecks && typed.equals(DUMMY_PASS_EMAIL, ignoreCase = true)) {
                    showEmailError = false
                    showRequestButton = true
                    showVerificationField = true
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    viewModel.resetEmailCheck() // 뷰모델 상태는 Idle로 정리
                    return@collectLatest
                }

                // 더미가 아니면 원래대로 API 연동
                viewModel.checkEmail(typed)
            }
    }

    // 닉네임 상태 반응
    LaunchedEffect(nicknameCheckState) {
        nicknameCheckInProgress = nicknameCheckState == NicknameCheckState.Loading
        when (nicknameCheckState) {
            NicknameCheckState.Invalid -> {
                showNicknameError = true
                showPasswordField = false
            }
            NicknameCheckState.Unavailable, NicknameCheckState.Error -> {
                showNicknameError = true
                showPasswordField = false
                coroutineScope.launch {
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                }
            }
            NicknameCheckState.Available -> {
                showNicknameError = false
                showPasswordField = true
            }
            else -> {}
        }
    }

    // 이메일 상태 반응 (서버로 갔을 때)
    LaunchedEffect(emailCheckState) {
        when (emailCheckState) {
            EmailCheckState.Invalid -> {
                showEmailError = true
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
            EmailCheckState.Unavailable, EmailCheckState.Error -> {
                showEmailError = true
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
            EmailCheckState.Available -> {
                // 서버가 Available 주면 정상 플로우
                showEmailError = false
                showRequestButton = true
                showVerificationField = true
                keyboardController?.hide()
                focusManager.clearFocus()
            }
            else -> {}
        }
    }

    // 비밀번호 단계들 (기존 로직 그대로)
    LaunchedEffect(password) {
        if (!showPasswordField) return@LaunchedEffect
        delay(500)
        if (password.isNotEmpty() && !isPasswordValid) {
            showPasswordError = true
            showPasswordConfirmField = false
            shakeOffset.animateTo(15f, tween(50))
            shakeOffset.animateTo(-15f, tween(50))
            shakeOffset.animateTo(10f, tween(50))
            shakeOffset.animateTo(-10f, tween(50))
            shakeOffset.animateTo(0f, tween(50))
        } else if (password.isNotEmpty() && isPasswordValid) {
            showPasswordError = false
            showPasswordConfirmField = true
        } else {
            showPasswordError = false
            showPasswordConfirmField = false
        }
    }
    LaunchedEffect(passwordConfirm, password) {
        if (!showPasswordConfirmField || passwordConfirm.isEmpty()) return@LaunchedEffect
        delay(500)
        if (!isPasswordConfirmValid) {
            showPasswordConfirmError = true
            shakeOffset.animateTo(15f, tween(50))
            shakeOffset.animateTo(-15f, tween(50))
            shakeOffset.animateTo(10f, tween(50))
            shakeOffset.animateTo(-10f, tween(50))
            shakeOffset.animateTo(0f, tween(50))
        } else {
            showPasswordConfirmError = false
        }
    }

    LaunchedEffect(showRequestButton) {
        if (showRequestButton && currentStep == 1) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }
    LaunchedEffect(showVerificationField) {
        if (showVerificationField) {
            delay(100)
            verificationFocusRequester.requestFocus()
        }
    }
    LaunchedEffect(currentStep) {
        if (currentStep == 2) {
            delay(100)
            nicknameFocusRequester.requestFocus()
        }
    }
    LaunchedEffect(showPasswordField) {
        if (showPasswordField) {
            delay(100)
            passwordFocusRequester.requestFocus()
        }
    }
    LaunchedEffect(showPasswordConfirmField) {
        if (showPasswordConfirmField) {
            delay(100)
            passwordConfirmFocusRequester.requestFocus()
        }
    }
    LaunchedEffect(isPasswordConfirmValid, showPasswordConfirmField) {
        if (showPasswordConfirmField && isPasswordConfirmValid) {
            delay(300)
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }

    CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // === 1단계: 이메일 ===
                    if (currentStep == 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .border(
                                        1.5.dp,
                                        if (showEmailError ||
                                            emailCheckState == EmailCheckState.Invalid ||
                                            emailCheckState == EmailCheckState.Unavailable ||
                                            emailCheckState == EmailCheckState.Error) Red else Main_Navy,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            emailCheckState == EmailCheckState.Invalid -> "이메일 형식에 맞지 않습니다."
                                            emailCheckState == EmailCheckState.Unavailable -> "이미 사용 중인 이메일입니다."
                                            emailCheckState == EmailCheckState.Error -> "네트워크 오류가 발생했습니다."
                                            showEmailError -> "이메일 형식에 맞지 않습니다."
                                            showVerificationField -> "이메일"
                                            else -> "이메일을 입력해주세요."
                                        },
                                        color = if (showEmailError ||
                                            emailCheckState == EmailCheckState.Invalid ||
                                            emailCheckState == EmailCheckState.Unavailable ||
                                            emailCheckState == EmailCheckState.Error) Red else Gray_01,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    BasicTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !showVerificationField,
                                        cursorBrush = SolidColor(Main_Navy)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showRequestButton && !showVerificationField,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Main_Navy, RoundedCornerShape(14.dp))
                                        .clickable(
                                            onClick = { showVerificationField = true },
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() }
                                        )
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "인증번호 요청",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = White
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showVerificationField,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(Color.White, RoundedCornerShape(14.dp))
                                            .border(
                                                1.5.dp,
                                                if (showVerificationError) Red else Main_Navy,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    text = when {
                                                        showVerificationError -> "인증번호가 일치하지 않습니다."
                                                        showNextButton -> "인증번호"
                                                        else -> "인증번호를 입력해주세요"
                                                    },
                                                    color = if (showVerificationError) Red else Gray_01,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp
                                                )
                                                BasicTextField(
                                                    value = verificationCode,
                                                    onValueChange = { verificationCode = it },
                                                    textStyle = TextStyle(
                                                        color = Main_Navy,
                                                        fontSize = 18.sp
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .focusRequester(verificationFocusRequester),
                                                    enabled = !showNextButton,
                                                    cursorBrush = SolidColor(Main_Navy)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            if (!showNextButton) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(60.dp)
                                                        .height(40.dp)
                                                        .background(Main_Navy, RoundedCornerShape(6.dp))
                                                        .clickable(
                                                            onClick = {
                                                                if (verificationCode == "12345") {
                                                                    showVerificationError = false
                                                                    currentStep = 2
                                                                } else {
                                                                    showVerificationError = true
                                                                    coroutineScope.launch {
                                                                        shakeOffset.animateTo(15f, tween(50))
                                                                        shakeOffset.animateTo(-15f, tween(50))
                                                                        shakeOffset.animateTo(10f, tween(50))
                                                                        shakeOffset.animateTo(-10f, tween(50))
                                                                        shakeOffset.animateTo(0f, tween(50))
                                                                    }
                                                                }
                                                            },
                                                            indication = null,
                                                            interactionSource = remember { MutableInteractionSource() }
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "확인",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                if (!showNextButton) {
                                    Box(
                                        modifier = Modifier
                                            .width(112.dp)
                                            .height(36.dp)
                                            .align(Alignment.End)
                                            .background(Main_Navy, RoundedCornerShape(8.dp))
                                            .clickable(
                                                onClick = {
                                                    verificationCode = ""
                                                    showVerificationError = false
                                                },
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "인증번호 재요청",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // === 2단계: 닉네임 ===
                    if (currentStep == 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .border(
                                        1.5.dp,
                                        if (showNicknameError ||
                                            nicknameCheckState == NicknameCheckState.Invalid ||
                                            nicknameCheckState == NicknameCheckState.Unavailable ||
                                            nicknameCheckState == NicknameCheckState.Error) Red else Main_Navy,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            nicknameCheckState == NicknameCheckState.Invalid -> "2-10자의 한글, 영문, 숫자만 가능합니다."
                                            nicknameCheckState == NicknameCheckState.Unavailable -> "이미 사용 중인 닉네임입니다."
                                            nicknameCheckState == NicknameCheckState.Error -> "네트워크 오류가 발생했습니다."
                                            showNicknameError -> "2-10자의 한글, 영문, 숫자만 가능합니다."
                                            showPasswordField -> "닉네임"
                                            else -> "닉네임을 입력해주세요."
                                        },
                                        color = if (showNicknameError ||
                                            nicknameCheckState == NicknameCheckState.Invalid ||
                                            nicknameCheckState == NicknameCheckState.Unavailable ||
                                            nicknameCheckState == NicknameCheckState.Error) Red else Gray_01,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    BasicTextField(
                                        value = nickname,
                                        onValueChange = {
                                            nickname = it
                                            if (currentStep == 2) {
                                                showNicknameError = false
                                                showPasswordField = false
                                                viewModel.resetNicknameCheck()
                                            }
                                        },
                                        textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(nicknameFocusRequester),
                                        enabled = !showPasswordField,
                                        cursorBrush = SolidColor(Main_Navy)
                                    )
                                }
                            }
                        }

                        if (!showPasswordField) {
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Main_Navy, RoundedCornerShape(14.dp))
                                    .clickable(
                                        enabled = !nicknameCheckInProgress,
                                        onClick = {
                                            val trimmed = nickname.trim()

                                            // 더미 닉네임이면 즉시 통과
                                            if (useFakeChecks && trimmed.equals(DUMMY_PASS_NICKNAME, ignoreCase = true)) {
                                                showNicknameError = false
                                                showPasswordField = true
                                                keyboardController?.hide()
                                                focusManager.clearFocus()
                                                return@clickable
                                            }

                                            // 형식 체크 먼저 (로컬)
                                            if (!isNicknameFormatValid(trimmed)) {
                                                showNicknameError = true
                                                viewModel.resetNicknameCheck()
                                                coroutineScope.launch {
                                                    shakeOffset.animateTo(15f, tween(50))
                                                    shakeOffset.animateTo(-15f, tween(50))
                                                    shakeOffset.animateTo(10f, tween(50))
                                                    shakeOffset.animateTo(-10f, tween(50))
                                                    shakeOffset.animateTo(0f, tween(50))
                                                }
                                            } else {
                                                // 형식 OK면 API 호출
                                                showNicknameError = false
                                                viewModel.checkNickname(trimmed)
                                            }
                                        },
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    )
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "다음",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = White
                                )
                            }
                        }

                        // 비밀번호 / 확인 / 성별 / 연령 / 회원가입 (기존 그대로)
                        AnimatedVisibility(
                            visible = showPasswordField,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(Color.White, RoundedCornerShape(14.dp))
                                            .border(
                                                1.5.dp,
                                                if (showPasswordError) Red else Main_Navy,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = when {
                                                    showPasswordError -> "비밀번호 형식이 맞지 않습니다."
                                                    showPasswordConfirmField -> "비밀번호"
                                                    else -> "비밀번호를 입력해주세요."
                                                },
                                                color = if (showPasswordError) Red else Gray_01,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            )
                                            BasicTextField(
                                                value = password,
                                                onValueChange = { password = it },
                                                textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(passwordFocusRequester),
                                                visualTransformation = PasswordVisualTransformation(),
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showPasswordConfirmField,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(Color.White, RoundedCornerShape(14.dp))
                                            .border(
                                                1.5.dp,
                                                if (showPasswordConfirmError) Red else Main_Navy,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = if (showPasswordConfirmError) "비밀번호가 일치하지 않습니다." else "비밀번호를 한 번 더 입력해주세요.",
                                                color = if (showPasswordConfirmError) Red else Gray_01,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            )
                                            BasicTextField(
                                                value = passwordConfirm,
                                                onValueChange = { passwordConfirm = it },
                                                textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(passwordConfirmFocusRequester),
                                                visualTransformation = PasswordVisualTransformation(),
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showPasswordConfirmField && isPasswordConfirmValid,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .background(
                                                if (selectedGender == "male") Main_Navy else White,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .border(1.5.dp, Main_Navy, RoundedCornerShape(14.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                selectedGender = "male"
                                                showAgeButtons = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "남",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (selectedGender == "male") White else Main_Navy
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .background(
                                                if (selectedGender == "female") Main_Navy else White,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .border(1.5.dp, Main_Navy, RoundedCornerShape(14.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                selectedGender = "female"
                                                showAgeButtons = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "여",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (selectedGender == "female") White else Main_Navy
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showAgeButtons,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(16.dp))
                                LazyRow(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(ageGroups) { age ->
                                        Box(
                                            modifier = Modifier
                                                .width(80.dp)
                                                .height(48.dp)
                                                .background(
                                                    if (selectedAge == age) Main_Navy else White,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .border(1.5.dp, Main_Navy, RoundedCornerShape(12.dp))
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    selectedAge = age
                                                    showSignupButton = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = age,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (selectedAge == age) White else Main_Navy
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 회원가입 버튼 클릭 부분 수정
                if (showSignupButton && selectedAge != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                            .background(Main_Navy, RoundedCornerShape(14.dp))
                            .clickable(
                                onClick = {
                                    // 회원가입 API 호출
                                    viewModel.signUp(
                                        email = email.trim(),
                                        password = password,
                                        nickname = nickname.trim(),
                                        gender = selectedGender ?: "",
                                        age = selectedAge ?: ""
                                    )
                                },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            )
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (signUpState is SignUpState.Loading) "가입 중..." else "회원가입",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = White
                        )
                    }
                }
            }
        }
    }
}