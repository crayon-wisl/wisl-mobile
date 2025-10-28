package com.crayon.wisl.ui.screens

import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.viewmodel.CompanySignUpState
import com.crayon.wisl.viewmodel.CompanySignUpViewModel
import com.crayon.wisl.viewmodel.EmailCheckState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CompanySignUpScreen(
    onBackPressedCallback: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: CompanySignUpViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }

    var currentStep by remember { mutableStateOf(1) }

    var businessNumber by remember { mutableStateOf(TextFieldValue("")) }
    var showRequestButton by remember { mutableStateOf(false) }
    var showVerificationField by remember { mutableStateOf(false) }
    var showEmailError by remember { mutableStateOf(false) }
    var showVerificationError by remember { mutableStateOf(false) }
    var showCompanyNameField by remember { mutableStateOf(false) }
    var showBusinessNumberField by remember { mutableStateOf(false) }
    var showPasswordField by remember { mutableStateOf(false) }
    var showPasswordError by remember { mutableStateOf(false) }
    var showPasswordConfirmField by remember { mutableStateOf(false) }
    var showPasswordConfirmError by remember { mutableStateOf(false) }
    var showSignupButton by remember { mutableStateOf(false) }
    var showCompanyNameError by remember { mutableStateOf(false) }
    var showBusinessNumberError by remember { mutableStateOf(false) }

    val emailCheckState by viewModel.emailCheckState.collectAsState()
    val signUpState by viewModel.signUpState.collectAsState()

    // 이메일 형식
    fun isEmailFormatValid(target: String) =
        target.matches(Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"))

    val isPasswordValid = remember(password) { password.length >= 8 }
    val isPasswordConfirmValid = remember(password, passwordConfirm) {
        passwordConfirm.isNotEmpty() && password == passwordConfirm
    }

    val shakeOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val verificationFocusRequester = remember { FocusRequester() }
    val companyNameFocusRequester = remember { FocusRequester() }
    val businessNumberFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val passwordConfirmFocusRequester = remember { FocusRequester() }

    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    // === Fake 설정 ===
    val useFakeChecks = true
    val DUMMY_PASS_EMAIL = "a@test.com"

    // ---------- 이메일 디바운스 + 더미 패스 ----------
    LaunchedEffect(Unit) {
        snapshotFlow { email.trim() }
            .debounce(500)
            .distinctUntilChanged()
            .collectLatest { typed ->
                if (currentStep != 1) return@collectLatest

                if (typed.isBlank()) {
                    showEmailError = false
                    showRequestButton = false
                    showVerificationField = false
                    viewModel.resetEmailCheck()
                    return@collectLatest
                }

                if (!isEmailFormatValid(typed)) {
                    showEmailError = true
                    showRequestButton = false
                    showVerificationField = false
                    viewModel.resetEmailCheck()
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                    return@collectLatest
                }

                if (useFakeChecks && typed.equals(DUMMY_PASS_EMAIL, ignoreCase = true)) {
                    showEmailError = false
                    showRequestButton = true
                    return@collectLatest
                }

                showEmailError = false
                viewModel.checkEmail(typed)
            }
    }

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
                showEmailError = false
                showRequestButton = true
                showVerificationField = true
                keyboardController?.hide()
                focusManager.clearFocus()
            }

            else -> {}
        }
    }

    // 기업명 유효성 (2글자 이상)
    fun isCompanyNameValid(name: String) = name.trim().length >= 2

    // 사업자등록번호 유효성 (000-00-00000 형식)
    fun isBusinessNumberValid(number: String) =
        number.matches(Regex("\\d{3}-\\d{2}-\\d{5}"))

    // 사업자등록번호 자동 하이픈 추가
    fun formatBusinessNumber(input: String): String {
        val digitsOnly = input.filter { it.isDigit() }
        return when {
            digitsOnly.length <= 3 -> digitsOnly
            digitsOnly.length <= 5 -> "${digitsOnly.substring(0, 3)}-${digitsOnly.substring(3)}"
            digitsOnly.length <= 10 -> "${digitsOnly.substring(0, 3)}-${
                digitsOnly.substring(
                    3,
                    5
                )
            }-${digitsOnly.substring(5)}"

            else -> "${digitsOnly.substring(0, 3)}-${
                digitsOnly.substring(
                    3,
                    5
                )
            }-${digitsOnly.substring(5, 10)}"
        }
    }

    // 기업명 유효성 검사
    LaunchedEffect(companyName) {
        if (!showCompanyNameField || companyName.isEmpty()) return@LaunchedEffect
        delay(500)
        if (!isCompanyNameValid(companyName)) {
            showCompanyNameError = true
            showBusinessNumberField = false
            coroutineScope.launch {
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
        } else {
            showCompanyNameError = false
            if (!showBusinessNumberField) {
                showBusinessNumberField = true
            }
        }
    }

// 사업자등록번호 유효성 검사
    LaunchedEffect(businessNumber.text) {  // businessNumber.text로 변경
        if (!showBusinessNumberField || businessNumber.text.isEmpty()) return@LaunchedEffect
        delay(500)
        if (!isBusinessNumberValid(businessNumber.text)) {
            showBusinessNumberError = true
            showPasswordField = false
            coroutineScope.launch {
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
        } else {
            showBusinessNumberError = false
            if (!showPasswordField) {
                showPasswordField = true
            }
        }
    }

    // 비밀번호 검증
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
            showSignupButton = true
        }
    }

    LaunchedEffect(showVerificationField) {
        if (showVerificationField) {
            delay(100)
            verificationFocusRequester.requestFocus()
        }
    }

    LaunchedEffect(showCompanyNameField) {
        if (showCompanyNameField) {
            delay(100)
            companyNameFocusRequester.requestFocus()
        }
    }

    LaunchedEffect(showBusinessNumberField) {
        if (showBusinessNumberField) {
            delay(100)
            businessNumberFocusRequester.requestFocus()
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

    // 회원가입 상태 처리
    LaunchedEffect(signUpState) {
        when (signUpState) {
            is CompanySignUpState.Success -> {
                onNavigateToMain()
            }

            is CompanySignUpState.Error -> {
                // TODO: 에러 토스트 표시
            }

            else -> {}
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
                                            emailCheckState == EmailCheckState.Error
                                        ) Red else Main_Navy,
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
                                            emailCheckState == EmailCheckState.Error
                                        ) Red else Gray_01,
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
                                        fontWeight = FontWeight.Medium,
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
                                                    text = if (showVerificationError) "인증번호가 일치하지 않습니다." else "인증번호를 입력해주세요",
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
                                                    cursorBrush = SolidColor(Main_Navy)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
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
                                                                showCompanyNameField = true
                                                            } else {
                                                                showVerificationError = true
                                                                coroutineScope.launch {
                                                                    shakeOffset.animateTo(
                                                                        15f,
                                                                        tween(50)
                                                                    )
                                                                    shakeOffset.animateTo(
                                                                        -15f,
                                                                        tween(50)
                                                                    )
                                                                    shakeOffset.animateTo(
                                                                        10f,
                                                                        tween(50)
                                                                    )
                                                                    shakeOffset.animateTo(
                                                                        -10f,
                                                                        tween(50)
                                                                    )
                                                                    shakeOffset.animateTo(
                                                                        0f,
                                                                        tween(50)
                                                                    )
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
                        }
                    }

                    // === 2단계: 기업명, 사업자등록번호, 비밀번호 ===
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
                                        if (showCompanyNameError) Red else Main_Navy,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (showCompanyNameError) "2글자 이상 입력해주세요." else "기업명을 입력해주세요.",
                                        color = if (showCompanyNameError) Red else Gray_01,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    BasicTextField(
                                        value = companyName,
                                        onValueChange = {
                                            companyName = it
                                            showCompanyNameError = false
                                        },
                                        textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(companyNameFocusRequester),
                                        enabled = !showBusinessNumberField,  // 추가
                                        cursorBrush = SolidColor(Main_Navy)
                                    )
                                }
                            }
                        }

                        // 사업자등록번호
                        AnimatedVisibility(
                            visible = showBusinessNumberField,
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
                                                if (showBusinessNumberError) Red else Main_Navy,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = if (showBusinessNumberError)
                                                    "000-00-00000 형식으로 입력해주세요."
                                                else
                                                    "사업자등록번호 (000-00-00000)",
                                                color = if (showBusinessNumberError) Red else Gray_01,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            )
                                            BasicTextField(
                                                value = businessNumber,
                                                onValueChange = { newValue ->
                                                    // 숫자만 입력받고 자동으로 하이픈 추가
                                                    val formatted = formatBusinessNumber(newValue.text)
                                                    if (formatted.length <= 12) { // 000-00-00000 = 12자
                                                        businessNumber = TextFieldValue(
                                                            text = formatted,
                                                            selection = TextRange(formatted.length) // 커서를 맨 뒤로
                                                        )
                                                        showBusinessNumberError = false
                                                    }
                                                },
                                                textStyle = TextStyle(color = Main_Navy, fontSize = 18.sp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(businessNumberFocusRequester),
                                                enabled = !showPasswordField,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),  // 추가
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 비밀번호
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
                                                text = if (showPasswordError) "8자 이상 입력해주세요." else "비밀번호",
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
                }

                // 회원가입 버튼
                if (showSignupButton &&
                    isCompanyNameValid(companyName) &&
                    isBusinessNumberValid(businessNumber.text) &&
                    isPasswordConfirmValid
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                            .background(Main_Navy, RoundedCornerShape(14.dp))
                            .clickable(
                                onClick = {
                                    viewModel.signUp(
                                        email = email.trim(),
                                        password = password,
                                        companyName = companyName.trim(),
                                        businessNumber = businessNumber.text.trim()  // .text 추가
                                    )
                                },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            )
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (signUpState is CompanySignUpState.Loading) "가입 중..." else "회원가입",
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