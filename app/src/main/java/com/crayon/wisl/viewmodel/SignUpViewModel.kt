package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class EmailCheckState {
    Idle,         // 아직 입력 전
    Invalid,      // 형식 오류
    Loading,      // 서버 확인 중
    Available,    // 사용 가능
    Unavailable,  // 이미 사용 중
    Error         // 네트워크/서버 오류
}

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _emailCheckState = MutableStateFlow(EmailCheckState.Idle)
    val emailCheckState: StateFlow<EmailCheckState> = _emailCheckState

    private val emailRegex = Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+")

    private var emailCheckJob: Job? = null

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
}
