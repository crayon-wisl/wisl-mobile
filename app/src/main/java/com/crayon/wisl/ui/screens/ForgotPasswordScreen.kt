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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import com.crayon.wisl.ui.components.CustomTopAppBar
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ForgotPasswordScreen(
    onBackPressedCallback: () -> Unit = { }
) {
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }

    // 상태 관리
    var showRequestButton by remember { mutableStateOf(false) }
    var showVerificationField by remember { mutableStateOf(false) }
    var showPasswordFields by remember { mutableStateOf(false) }
    var showEmailError by remember { mutableStateOf(false) }
    var showVerificationError by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }
    var showPasswordConfirmField by remember { mutableStateOf(false) }
    var showPasswordConfirmError by remember { mutableStateOf(false) }
    var showCompleteButton by remember { mutableStateOf(false) }

    // 이메일 형식 검증
    val isEmailValid = remember(email) {
        email.matches(Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"))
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

    // 키보드 컨트롤러
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // FocusRequester들
    val verificationFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val passwordConfirmFocusRequester = remember { FocusRequester() }

    // 텍스트 선택 색상 커스터마이징
    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    // 이메일이 변경될 때 에러 체크 및 애니메이션 (0.5초 디바운스)
    LaunchedEffect(email) {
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
            showPasswordFields = false
        }
    }

    // 비밀번호가 변경될 때 에러 체크
    LaunchedEffect(password) {
        if (!showPasswordFields) return@LaunchedEffect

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
            showCompleteButton = false
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else {
            showPasswordConfirmError = false
            showCompleteButton = true
        }
    }

    // 인증번호 요청 버튼이 보일 때 키보드 내리기
    LaunchedEffect(showRequestButton) {
        if (showRequestButton) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }

    // 인증번호 필드가 보일 때 포커스 주기
    LaunchedEffect(showVerificationField) {
        if (showVerificationField) {
            delay(100) // 애니메이션 대기
            verificationFocusRequester.requestFocus()
        }
    }

    // 비밀번호 필드가 보일 때 포커스 주기
    LaunchedEffect(showPasswordFields) {
        if (showPasswordFields) {
            delay(100) // 애니메이션 대기
            passwordFocusRequester.requestFocus()
        }
    }

    // 비밀번호 확인 필드가 보일 때 포커스 주기
    LaunchedEffect(showPasswordConfirmField) {
        if (showPasswordConfirmField) {
            delay(100) // 애니메이션 대기
            passwordConfirmFocusRequester.requestFocus()
        }
    }

    // 완료 버튼이 보일 때 키보드 내리기
    LaunchedEffect(showCompleteButton) {
        if (showCompleteButton) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }

    CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {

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
                    // 이메일 입력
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
                                        showVerificationField || showPasswordFields -> "이메일"
                                        else -> "이메일을 입력해주세요."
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
                                    enabled = !showVerificationField && !showPasswordFields,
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = Main_Navy,
                                        shape = RoundedCornerShape(14.dp)
                                    )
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
                                                    showPasswordFields -> "인증번호"
                                                    else -> "인증번호를 입력해주세요."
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
                                                enabled = !showPasswordFields,
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        if (!showPasswordFields) {
                                            Box(
                                                modifier = Modifier
                                                    .width(60.dp)
                                                    .height(40.dp)
                                                    .background(
                                                        color = Main_Navy,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable(
                                                        onClick = {
                                                            if (verificationCode == "12345") {
                                                                showVerificationError = false
                                                                showPasswordFields = true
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

                            Spacer(modifier = Modifier.height(8.dp))

                            if (!showPasswordFields) {
                                Box(
                                    modifier = Modifier
                                        .width(112.dp)
                                        .height(36.dp)
                                        .align(Alignment.End)
                                        .background(
                                            color = Main_Navy,
                                            shape = RoundedCornerShape(8.dp)
                                        )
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

                    // 비밀번호 입력
                    AnimatedVisibility(
                        visible = showPasswordFields,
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

                    // 비밀번호 확인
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
                }

                // 하단 완료 버튼
                if (showCompleteButton) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                            .background(
                                color = Main_Navy,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(
                                onClick = {
                                    // TODO: 비밀번호 재설정 API 호출
                                    onBackPressedCallback()
                                },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            )
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "완료",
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