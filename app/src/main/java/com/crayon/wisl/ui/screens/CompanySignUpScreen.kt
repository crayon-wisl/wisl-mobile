package com.crayon.wisl.ui.screens

import android.util.Log
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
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
import com.crayon.wisl.viewmodel.VerificationState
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
    var businessNumber by remember { mutableStateOf(TextFieldValue("")) }

    var currentStep by remember { mutableStateOf(1) }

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
    val verificationState by viewModel.verificationState.collectAsState()
    val signUpState by viewModel.signUpState.collectAsState()

    val shakeOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val verificationFocusRequester = remember { FocusRequester() }
    val companyNameFocusRequester = remember { FocusRequester() }
    val businessNumberFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val passwordConfirmFocusRequester = remember { FocusRequester() }

    val context = LocalContext.current  // ✅ 추가

    val customTextSelectionColors = TextSelectionColors(
        handleColor = Main_Navy,
        backgroundColor = Main_Navy.copy(alpha = 0.4f)
    )

    // 이메일 형식
    fun isEmailFormatValid(target: String) =
        target.matches(Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"))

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
                digitsOnly.substring(3, 5)
            }-${digitsOnly.substring(5)}"
            else -> "${digitsOnly.substring(0, 3)}-${
                digitsOnly.substring(3, 5)
            }-${digitsOnly.substring(5, 10)}"
        }
    }

    val isPasswordValid = remember(password) { password.length >= 8 }
    val isPasswordConfirmValid = remember(password, passwordConfirm) {
        passwordConfirm.isNotEmpty() && password == passwordConfirm
    }

    // 회원가입 상태 반응
    LaunchedEffect(signUpState) {
        when (signUpState) {
            is CompanySignUpState.Success -> {
                Log.d("CompanySignUpScreen", "기업 회원가입 성공!")
                onNavigateToMain()
            }
            is CompanySignUpState.Error -> {
                val error = (signUpState as CompanySignUpState.Error).message
                Log.e("CompanySignUpScreen", "기업 회원가입 실패: $error")
            }
            else -> {}
        }
    }

    LaunchedEffect(verificationState) {
        when (verificationState) {
            VerificationState.SendError -> {
                Toast.makeText(
                    context,
                    "잠시 후 다시 시도해주세요.",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetVerificationState()
            }
            else -> {}
        }
    }

    // 인증번호 검증 상태 반응
    LaunchedEffect(verificationState) {
        when (verificationState) {
            VerificationState.Verified -> {
                showVerificationError = false
                currentStep = 2
                showCompanyNameField = true
                viewModel.resetVerificationState()
            }
            VerificationState.VerifyError -> {
                showVerificationError = true
                coroutineScope.launch {
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                }
            }
            VerificationState.SendError -> {  // ✅ 추가
                Toast.makeText(
                    context,
                    "잠시 후 다시 시도해주세요.",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetVerificationState()
            }
            else -> {}
        }
    }

    // 이메일 디바운스 체크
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
                    coroutineScope.launch {
                        shakeOffset.animateTo(15f, tween(50))
                        shakeOffset.animateTo(-15f, tween(50))
                        shakeOffset.animateTo(10f, tween(50))
                        shakeOffset.animateTo(-10f, tween(50))
                        shakeOffset.animateTo(0f, tween(50))
                    }
                    return@collectLatest
                }

                viewModel.checkEmail(typed)
            }
    }

    // 이메일 상태 반응
    LaunchedEffect(emailCheckState) {
        when (emailCheckState) {
            EmailCheckState.Invalid -> {
                showEmailError = true
                coroutineScope.launch {
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                }
            }
            EmailCheckState.Unavailable, EmailCheckState.Error -> {
                showEmailError = true
                coroutineScope.launch {
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(10f, tween(50))
                    shakeOffset.animateTo(-10f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                }
            }
            EmailCheckState.Available -> {
                showEmailError = false
                showRequestButton = true
                keyboardController?.hide()
                focusManager.clearFocus()
            }
            else -> {}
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
    LaunchedEffect(businessNumber.text) {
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
            coroutineScope.launch {
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
        } else if (password.isNotEmpty() && isPasswordValid) {
            showPasswordError = false
            showPasswordConfirmField = true
        } else {
            showPasswordError = false
            showPasswordConfirmField = false
        }
    }

    // 비밀번호 확인 검증
    LaunchedEffect(passwordConfirm, password) {
        if (!showPasswordConfirmField || passwordConfirm.isEmpty()) return@LaunchedEffect
        delay(500)
        if (!isPasswordConfirmValid) {
            showPasswordConfirmError = true
            coroutineScope.launch {
                shakeOffset.animateTo(15f, tween(50))
                shakeOffset.animateTo(-15f, tween(50))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-10f, tween(50))
                shakeOffset.animateTo(0f, tween(50))
            }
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
                                            onClick = {
                                                viewModel.sendVerificationCode(email.trim())
                                            },
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() }
                                        )
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (verificationState) {
                                            VerificationState.Sending -> "발송 중..."
                                            VerificationState.Sent -> "인증번호 발송됨"
                                            VerificationState.SendError -> "발송 실패"
                                            else -> "인증번호 요청"
                                        },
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
                                                        verificationState == VerificationState.Verified -> "인증번호"
                                                        else -> "인증번호를 입력해주세요"
                                                    },
                                                    color = if (showVerificationError) Red else Gray_01,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp
                                                )
                                                BasicTextField(
                                                    value = verificationCode,
                                                    onValueChange = {
                                                        verificationCode = it
                                                        showVerificationError = false
                                                    },
                                                    textStyle = TextStyle(
                                                        color = Main_Navy,
                                                        fontSize = 18.sp
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .focusRequester(verificationFocusRequester),
                                                    enabled = verificationState != VerificationState.Verified,
                                                    cursorBrush = SolidColor(Main_Navy)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            if (verificationState != VerificationState.Verified) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(60.dp)
                                                        .height(40.dp)
                                                        .background(
                                                            Main_Navy,
                                                            RoundedCornerShape(6.dp)
                                                        )
                                                        .clickable(
                                                            enabled = verificationState != VerificationState.Verifying,
                                                            onClick = {
                                                                viewModel.verifyCode(
                                                                    email.trim(),
                                                                    verificationCode.trim()
                                                                )
                                                            },
                                                            indication = null,
                                                            interactionSource = remember { MutableInteractionSource() }
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (verificationState == VerificationState.Verifying) "확인중" else "확인",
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
                                if (verificationState != VerificationState.Verified) {
                                    Box(
                                        modifier = Modifier
                                            .width(112.dp)
                                            .height(36.dp)
                                            .align(Alignment.End)
                                            .background(Main_Navy, RoundedCornerShape(8.dp))
                                            .clickable(
                                                enabled = verificationState != VerificationState.Sending,
                                                onClick = {
                                                    verificationCode = ""
                                                    showVerificationError = false
                                                    viewModel.sendVerificationCode(email.trim())
                                                },
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (verificationState == VerificationState.Sending)
                                                "발송 중..." else "인증번호 재요청",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = White
                                        )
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
                                        enabled = !showBusinessNumberField,
                                        cursorBrush = SolidColor(Main_Navy)
                                    )
                                }
                            }
                        }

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
                                                    val formatted =
                                                        formatBusinessNumber(newValue.text)
                                                    if (formatted.length <= 12) {
                                                        businessNumber = TextFieldValue(
                                                            text = formatted,
                                                            selection = TextRange(formatted.length)
                                                        )
                                                        showBusinessNumberError = false
                                                    }
                                                },
                                                textStyle = TextStyle(
                                                    color = Main_Navy,
                                                    fontSize = 18.sp
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(businessNumberFocusRequester),
                                                enabled = !showPasswordField,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                cursorBrush = SolidColor(Main_Navy)
                                            )
                                        }
                                    }
                                }
                            }
                        }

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
                                        businessNumber = businessNumber.text.trim()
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