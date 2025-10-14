package com.crayon.wisl.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.components.CustomTopAppBar
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CompanySignUpScreen(
    onBackPressedCallback: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }

    // 단계 관리 (1: 이메일 인증, 2: 기업명 및 비밀번호 입력)
    var currentStep by remember { mutableStateOf(1) }

    // 상태 관리
    var showRequestButton by remember { mutableStateOf(false) }
    var showVerificationField by remember { mutableStateOf(false) }
    var showNextButton by remember { mutableStateOf(false) }
    var showEmailError by remember { mutableStateOf(false) }
    var showVerificationError by remember { mutableStateOf(false) }
    var showCompanyNameError by remember { mutableStateOf(false) }
    var showPasswordField by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }
    var showPasswordConfirmField by remember { mutableStateOf(false) }
    var showPasswordConfirmError by remember { mutableStateOf(false) }
    var showSignupButton by remember { mutableStateOf(false) }

    // 이메일 형식 검증
    val isEmailValid = remember(email) {
        email.matches(Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"))
    }

    // 기업명 유효성 검증 (2-20자)
    val isCompanyNameValid = remember(companyName) {
        companyName.length in 2..20
    }

    // 비밀번호 유효성 검증 (8자 이상)
    val isPasswordValid = remember(password) {
        password.length >= 8
    }

    // 비밀번호 확인 일치 검증
    val isPasswordConfirmValid = remember(password, passwordConfirm) {
        passwordConfirm.isNotEmpty() && password == passwordConfirm
    }

    // 흔들림 애니메이션
    val shakeOffset = remember { Animatable(0f) }

    // 코루틴 스코프
    val coroutineScope = rememberCoroutineScope()

    // 텍스트 선택 색상 커스터마이징
    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    // 이메일이 변경될 때 에러 체크 및 애니메이션 (0.5초 디바운스)
    LaunchedEffect(email) {
        if (currentStep != 1) return@LaunchedEffect

        delay(500)
        if (email.isNotEmpty() && !isEmailValid) {
            showEmailError = true
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else {
            showEmailError = false
        }

        showRequestButton = isEmailValid
        if (isEmailValid) {
            showVerificationField = false
            showNextButton = false
        }
    }

    // 비밀번호가 변경될 때 에러 체크
    LaunchedEffect(password) {
        if (!showPasswordField) return@LaunchedEffect

        delay(500)
        if (password.isNotEmpty() && !isPasswordValid) {
            showPasswordError = true
            showPasswordConfirmField = false
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else if (password.isNotEmpty() && isPasswordValid) {
            showPasswordError = false
            showPasswordConfirmField = true
        } else {
            showPasswordError = false
            showPasswordConfirmField = false
        }
    }

    // 비밀번호 확인이 변경될 때 에러 체크
    LaunchedEffect(passwordConfirm, password) {
        if (!showPasswordConfirmField || passwordConfirm.isEmpty()) return@LaunchedEffect

        delay(500)
        if (!isPasswordConfirmValid) {
            showPasswordConfirmError = true
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else {
            showPasswordConfirmError = false
            showSignupButton = true
        }
    }

    CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                CustomTopAppBar(
                    title = "기업 회원가입",
                    onBackClick = onBackPressedCallback
                )

                // 스크롤 가능한 콘텐츠 영역 (키보드에 반응)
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
                    // 1단계: 이메일 인증
                    if (currentStep == 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    clip = false
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(
                                        color = Color.White,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (showEmailError) Red else Main_Navy,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            showEmailError -> "이메일 형식에 맞지 않습니다."
                                            showVerificationField -> "이메일"
                                            else -> "기업 이메일을 입력해주세요."
                                        },
                                        color = if (showEmailError) Red else Gray_01,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    BasicTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        textStyle = TextStyle(
                                            color = Main_Navy,
                                            fontSize = 18.sp
                                        ),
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
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { showVerificationField = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                                ) {
                                    Text(
                                        text = "인증번호 요청",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(vertical = 8.dp)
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
                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            clip = false
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(
                                                color = Color.White,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (showVerificationError) Red else Main_Navy,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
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
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = !showNextButton,
                                                    cursorBrush = SolidColor(Main_Navy)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            if (!showNextButton) {
                                                Button(
                                                    onClick = {
                                                        if (verificationCode == "12345") {
                                                            showVerificationError = false
                                                            showNextButton = true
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
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Main_Navy
                                                    ),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier
                                                        .width(60.dp)
                                                        .height(40.dp)
                                                ) {
                                                    Text(
                                                        text = "확인",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                if (!showNextButton) {
                                    Button(
                                        onClick = {
                                            verificationCode = ""
                                            showVerificationError = false
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy),
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier
                                            .width(112.dp)
                                            .height(36.dp)
                                            .align(Alignment.End)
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

                    // 2단계: 기업명 및 비밀번호 입력
                    if (currentStep == 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    clip = false
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(
                                        color = Color.White,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (showCompanyNameError) Red else Main_Navy,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            showCompanyNameError -> "2-20자로 입력해주세요."
                                            showPasswordField -> "기업명"
                                            else -> "기업명을 입력해주세요."
                                        },
                                        color = if (showCompanyNameError) Red else Gray_01,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    BasicTextField(
                                        value = companyName,
                                        onValueChange = {
                                            companyName = it
                                            if (currentStep == 2) {
                                                showCompanyNameError = false
                                            }
                                        },
                                        textStyle = TextStyle(
                                            color = Main_Navy,
                                            fontSize = 18.sp
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !showPasswordField,
                                        cursorBrush = SolidColor(Main_Navy)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showPasswordField,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            clip = false
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(
                                                color = Color.White,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (showPasswordError) Red else Main_Navy,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = when {
                                                    showPasswordError -> "비밀번호는 8자 이상이어야 합니다."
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
                                                textStyle = TextStyle(
                                                    color = Main_Navy,
                                                    fontSize = 18.sp
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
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
                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            clip = false
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(
                                                color = Color.White,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (showPasswordConfirmError) Red else Main_Navy,
                                                shape = RoundedCornerShape(14.dp)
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
                                                textStyle = TextStyle(
                                                    color = Main_Navy,
                                                    fontSize = 18.sp
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
                                                visualTransformation = PasswordVisualTransformation(),
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 하단 고정 버튼 영역
                if ((currentStep == 1 && showNextButton) ||
                    (currentStep == 2 && !showPasswordField)
                ) {
                    Button(
                        onClick = {
                            if (currentStep == 1) {
                                currentStep = 2
                            } else if (currentStep == 2) {
                                coroutineScope.launch {
                                    if (companyName.isEmpty() || !isCompanyNameValid) {
                                        showCompanyNameError = true
                                        shakeOffset.animateTo(15f, tween(50))
                                        shakeOffset.animateTo(-15f, tween(50))
                                        shakeOffset.animateTo(10f, tween(50))
                                        shakeOffset.animateTo(-10f, tween(50))
                                        shakeOffset.animateTo(0f, tween(50))
                                    } else {
                                        showCompanyNameError = false
                                        showPasswordField = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                    ) {
                        Text(
                            text = "다음",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                if (showSignupButton) {
                    Button(
                        onClick = {
                            // TODO: 기업 회원가입 API 호출
                            onNavigateToMain()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                    ) {
                        Text(
                            text = "회원가입",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}