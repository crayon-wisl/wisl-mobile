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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun UpdatePasswordScreen(
    onPasswordUpdated: () -> Unit = { },
    onBackPressedCallback: () -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newPasswordConfirm by remember { mutableStateOf("") }

    // 상태 관리
    var showNewPasswordField by remember { mutableStateOf(false) }
    var showNewPasswordConfirmField by remember { mutableStateOf(false) }
    var showCurrentPasswordError by remember { mutableStateOf(false) }
    var showNewPasswordError by remember { mutableStateOf(false) }
    var showNewPasswordConfirmError by remember { mutableStateOf(false) }
    var showCompleteButton by remember { mutableStateOf(false) }

    // 비밀번호 유효성 검증 (8자 이상)
    val isNewPasswordValid = remember(newPassword) {
        newPassword.length >= 8
    }

    // 비밀번호 확인 일치 검증
    val isNewPasswordConfirmValid = remember(newPassword, newPasswordConfirm) {
        newPasswordConfirm.isNotEmpty() && newPassword == newPasswordConfirm
    }

    // 흔들림 애니메이션
    val shakeOffset = remember { Animatable(0f) }

    // 키보드 컨트롤러
    val keyboardController = LocalSoftwareKeyboardController.current

    // 포커스 요청자
    val newPasswordFocusRequester = remember { FocusRequester() }
    val newPasswordConfirmFocusRequester = remember { FocusRequester() }

    // 텍스트 선택 색상 커스터마이징
    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    // 현재 비밀번호 검증 (예시: "1234"가 현재 비밀번호라고 가정)
    fun verifyCurrentPassword(password: String): Boolean {
        // TODO: 실제 API 호출로 현재 비밀번호 확인
        return password == "12345678" // 임시 검증 로직
    }

    // 현재 비밀번호 변경 감지
    LaunchedEffect(currentPassword) {
        if (!showNewPasswordField && currentPassword.length >= 8) {
            delay(500)
            if (verifyCurrentPassword(currentPassword)) {
                showCurrentPasswordError = false
                showNewPasswordField = true
            } else {
                showCurrentPasswordError = true
                shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
                shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
                shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
                shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
                shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
            }
        } else {
            showCurrentPasswordError = false
        }
    }

    // 새 비밀번호 변경 감지
    LaunchedEffect(newPassword) {
        if (!showNewPasswordField) return@LaunchedEffect

        delay(500)
        if (newPassword.isNotEmpty() && !isNewPasswordValid) {
            showNewPasswordError = true
            showNewPasswordConfirmField = false
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else if (newPassword.isNotEmpty() && isNewPasswordValid) {
            showNewPasswordError = false
            showNewPasswordConfirmField = true
        } else {
            showNewPasswordError = false
            showNewPasswordConfirmField = false
        }
    }

    // 새 비밀번호 확인 변경 감지
    LaunchedEffect(newPasswordConfirm, newPassword) {
        if (!showNewPasswordConfirmField || newPasswordConfirm.isEmpty()) return@LaunchedEffect

        delay(500)
        if (!isNewPasswordConfirmValid) {
            showNewPasswordConfirmError = true
            showCompleteButton = false
            shakeOffset.animateTo(targetValue = 15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -15f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = -10f, animationSpec = tween(50))
            shakeOffset.animateTo(targetValue = 0f, animationSpec = tween(50))
        } else {
            showNewPasswordConfirmError = false
            showCompleteButton = true
            // 키보드 내리기
            keyboardController?.hide()
        }
    }

    // 새 비밀번호 필드가 표시되면 포커스 요청
    LaunchedEffect(showNewPasswordField) {
        if (showNewPasswordField) {
            delay(100) // 애니메이션이 시작된 후 포커스 요청
            newPasswordFocusRequester.requestFocus()
        }
    }

    // 새 비밀번호 확인 필드가 표시되면 포커스 요청
    LaunchedEffect(showNewPasswordConfirmField) {
        if (showNewPasswordConfirmField) {
            delay(100) // 애니메이션이 시작된 후 포커스 요청
            newPasswordConfirmFocusRequester.requestFocus()
        }
    }

    CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 스크롤 가능한 콘텐츠 영역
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
                    // 현재 비밀번호 입력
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
                                    color = if (showCurrentPasswordError) Red else Main_Navy,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        showCurrentPasswordError -> "현재 비밀번호가 일치하지 않습니다."
                                        showNewPasswordField -> "현재 비밀번호"
                                        else -> "현재 비밀번호를 입력해주세요."
                                    },
                                    color = if (showCurrentPasswordError) Red else Gray_01,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                                BasicTextField(
                                    value = currentPassword,
                                    onValueChange = { currentPassword = it },
                                    textStyle = TextStyle(
                                        color = Main_Navy,
                                        fontSize = 18.sp
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    visualTransformation = PasswordVisualTransformation(),
                                    enabled = !showNewPasswordField,
                                    cursorBrush = SolidColor(Main_Navy)
                                )
                            }
                        }
                    }

                    // 새 비밀번호 입력
                    AnimatedVisibility(
                        visible = showNewPasswordField,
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
                                            color = if (showNewPasswordError) Red else Main_Navy,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = when {
                                                showNewPasswordError -> "비밀번호는 8자 이상이어야 합니다."
                                                showNewPasswordConfirmField -> "새 비밀번호"
                                                else -> "새 비밀번호를 입력해주세요."
                                            },
                                            color = if (showNewPasswordError) Red else Gray_01,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                        BasicTextField(
                                            value = newPassword,
                                            onValueChange = { newPassword = it },
                                            textStyle = TextStyle(
                                                color = Main_Navy,
                                                fontSize = 18.sp
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(newPasswordFocusRequester),
                                            visualTransformation = PasswordVisualTransformation(),
                                            cursorBrush = SolidColor(Main_Navy)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 새 비밀번호 확인
                    AnimatedVisibility(
                        visible = showNewPasswordConfirmField,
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
                                            color = if (showNewPasswordConfirmError) Red else Main_Navy,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = if (showNewPasswordConfirmError) "비밀번호가 일치하지 않습니다." else "새 비밀번호를 한 번 더 입력해주세요.",
                                            color = if (showNewPasswordConfirmError) Red else Gray_01,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                        BasicTextField(
                                            value = newPasswordConfirm,
                                            onValueChange = { newPasswordConfirm = it },
                                            textStyle = TextStyle(
                                                color = Main_Navy,
                                                fontSize = 18.sp
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(newPasswordConfirmFocusRequester),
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
                    Button(
                        onClick = {
                            // TODO: 비밀번호 변경 API 호출
                            onPasswordUpdated()
                            onBackPressedCallback()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                    ) {
                        Text(
                            text = "비밀번호 변경",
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