package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.SignUpResponse
import com.crayon.wisl.repository.AuthRepository
import com.crayon.wisl.util.FcmTokenRegistrar
import com.crayon.wisl.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class VerificationState {
    Idle,       // 초기 상태
    Sending,    // 인증번호 발송 중
    Sent,       // 인증번호 발송 완료
    SendError,  // 인증번호 발송 실패
    Verifying,  // 인증번호 검증 중
    Verified,   // 인증번호 검증 성공
    VerifyError // 인증번호 검증 실패
}

enum class EmailCheckState {
    Idle,         // 아직 입력 전
    Invalid,      // 형식 오류
    Loading,      // 서버 확인 중
    Available,    // 사용 가능
    Unavailable,  // 이미 사용 중
    Error         // 네트워크/서버 오류
}

enum class NicknameCheckState {
    Idle,        // 아직 입력 전
    Invalid,     // 형식 오류
    Loading,     // 서버 확인 중
    Available,   // 사용 가능
    Unavailable, // 이미 사용 중
    Error        // 네트워크/서버 오류
}

sealed class SignUpState {
    object Idle : SignUpState()
    object Loading : SignUpState()
    data class Success(val response: SignUpResponse) : SignUpState()
    data class Error(val message: String) : SignUpState()
}

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
    private val fcmTokenRegistrar: FcmTokenRegistrar
) : ViewModel() {

    // 기업명은 닉네임 규칙과 다르니 2~20자(공백 허용)로 별도 정규식
    private val companyNameRegex = Regex("[가-힣a-zA-Z0-9\\s]{2,20}")

    private val _companyNameCheckState = MutableStateFlow(NicknameCheckState.Idle)
    val companyNameCheckState: StateFlow<NicknameCheckState> = _companyNameCheckState

    private var companyNameCheckJob: Job? = null

    private val _verificationState = MutableStateFlow(VerificationState.Idle)
    val verificationState: StateFlow<VerificationState> = _verificationState

    private val _emailCheckState = MutableStateFlow(EmailCheckState.Idle)
    val emailCheckState: StateFlow<EmailCheckState> = _emailCheckState

    private val emailRegex = Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+")

    private var emailCheckJob: Job? = null

    private val _nicknameCheckState = MutableStateFlow(NicknameCheckState.Idle)
    val nicknameCheckState: StateFlow<NicknameCheckState> = _nicknameCheckState

    private val nicknameRegex = Regex("[가-힣a-zA-Z0-9]{2,10}")

    private var nicknameCheckJob: Job? = null

    private val _signUpState = MutableStateFlow<SignUpState>(SignUpState.Idle)
    val signUpState: StateFlow<SignUpState> = _signUpState

    fun sendVerificationCode(email: String) {
        viewModelScope.launch {
            _verificationState.value = VerificationState.Sending

            val result = authRepository.sendVerificationCode(email)

            _verificationState.value = result.fold(
                onSuccess = { VerificationState.Sent },
                onFailure = { VerificationState.SendError }
            )
        }
    }

    fun verifyCode(email: String, code: String) {
        viewModelScope.launch {
            _verificationState.value = VerificationState.Verifying

            val result = authRepository.verifyCode(email, code)

            _verificationState.value = result.fold(
                onSuccess = { isValid ->
                    if (isValid) VerificationState.Verified else VerificationState.VerifyError
                },
                onFailure = { VerificationState.VerifyError }
            )
        }
    }

    fun checkNickname(nickname: String) {
        // 수정된 검사
        if (nickname.isBlank() || !nicknameRegex.matches(nickname)) {
            nicknameCheckJob?.cancel()
            _nicknameCheckState.value = NicknameCheckState.Invalid
            return
        }

        nicknameCheckJob?.cancel()
        nicknameCheckJob = viewModelScope.launch {
            _nicknameCheckState.value = NicknameCheckState.Loading
            val result = authRepository.checkNicknameAvailable(nickname)
            _nicknameCheckState.value = result.fold(
                onSuccess = { available ->
                    if (available) NicknameCheckState.Available else NicknameCheckState.Unavailable
                },
                onFailure = { NicknameCheckState.Error }
            )
        }
    }

    fun resetVerificationState() {
        _verificationState.value = VerificationState.Idle
    }

    fun resetCompanyNameCheck() {
        companyNameCheckJob?.cancel()
        _companyNameCheckState.value = NicknameCheckState.Idle
    }

    fun checkCompanyName(companyName: String) {
        if (companyName.isBlank() || !companyNameRegex.matches(companyName)) {
            companyNameCheckJob?.cancel()
            _companyNameCheckState.value = NicknameCheckState.Invalid
            return
        }

        companyNameCheckJob?.cancel()
        companyNameCheckJob = viewModelScope.launch {
            _companyNameCheckState.value = NicknameCheckState.Loading

            // 백엔드 분리되면: authRepository.checkCompanyNameAvailable(companyName) 로 교체
            val result = authRepository.checkNicknameAvailable(companyName)

            _companyNameCheckState.value = result.fold(
                onSuccess = { available ->
                    if (available) NicknameCheckState.Available else NicknameCheckState.Unavailable
                },
                onFailure = { NicknameCheckState.Error }
            )
        }
    }


    fun resetEmailCheck() {
        emailCheckJob?.cancel()
        _emailCheckState.value = EmailCheckState.Idle
    }

    fun checkEmail(email: String) {
        if (email.isBlank() || !emailRegex.matches(email)) {
            emailCheckJob?.cancel()
            _emailCheckState.value = EmailCheckState.Invalid
            return
        }

        emailCheckJob?.cancel()
        emailCheckJob = viewModelScope.launch {
            _emailCheckState.value = EmailCheckState.Loading
            val result = authRepository.checkEmailAvailable(email)
            _emailCheckState.value = result.fold(
                onSuccess = { available ->
                    if (available) EmailCheckState.Available else EmailCheckState.Unavailable
                },
                onFailure = { EmailCheckState.Error }
            )
        }
    }

    fun resetNicknameCheck() {
        nicknameCheckJob?.cancel()
        _nicknameCheckState.value = NicknameCheckState.Idle
    }

    fun signUp(
        email: String,
        password: String,
        nickname: String,
        gender: String,
        age: String
    ) {
        viewModelScope.launch {
            _signUpState.value = SignUpState.Loading

            // 회원가입
            authRepository.signUpUser(
                email = email,
                password = password,
                nickname = nickname,
                gender = gender,
                age = age
            ).fold(
                onSuccess = { signUpResponse ->
                    // 자동 로그인 (이메일/비번)
                    authRepository.loginWithEmail(email, password).fold(
                        onSuccess = { loginResponse ->
                            tokenManager.saveTokens(
                                loginResponse.accessToken,
                                loginResponse.refreshToken
                            )
                            Log.d("SignUpVM", "✅ 토큰 저장 완료")

                            // 👉 여기서 FCM 토큰 등록
                            fcmTokenRegistrar.registerOnce(viewModelScope)

                            _signUpState.value = SignUpState.Success(signUpResponse)
                        },
                        onFailure = { e ->
                            Log.e("SignUpVM", "❌ 자동 로그인 실패: ${e.message}", e)
                            _signUpState.value = SignUpState.Success(signUpResponse)
                        }
                    )
                },
                onFailure = { e ->
                    // 400/409 등 메시지 매핑은 repository에서 가공해주면 더 깔끔
                    _signUpState.value = SignUpState.Error(e.message ?: "회원가입 실패")
                }
            )
        }
    }




    fun resetSignUpState() {
        _signUpState.value = SignUpState.Idle
    }
}
