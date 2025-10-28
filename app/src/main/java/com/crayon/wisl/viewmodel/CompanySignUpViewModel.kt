package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.SignUpResponse
import com.crayon.wisl.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CompanySignUpState {
    object Idle : CompanySignUpState()
    object Loading : CompanySignUpState()
    data class Success(val response: SignUpResponse) : CompanySignUpState()
    data class Error(val message: String) : CompanySignUpState()
}

@HiltViewModel
class CompanySignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _emailCheckState = MutableStateFlow(EmailCheckState.Idle)
    val emailCheckState: StateFlow<EmailCheckState> = _emailCheckState

    private val emailRegex = Regex("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+")

    private var emailCheckJob: Job? = null

    private val _signUpState = MutableStateFlow<CompanySignUpState>(CompanySignUpState.Idle)
    val signUpState: StateFlow<CompanySignUpState> = _signUpState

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

    fun signUp(
        email: String,
        password: String,
        companyName: String,
        businessNumber: String
    ) {
        viewModelScope.launch {
            _signUpState.value = CompanySignUpState.Loading

            val result = authRepository.signUpCompany(
                email = email,
                password = password,
                companyName = companyName,
                businessNumber = businessNumber
            )

            _signUpState.value = result.fold(
                onSuccess = { CompanySignUpState.Success(it) },
                onFailure = { CompanySignUpState.Error(it.message ?: "기업 회원가입 실패") }
            )
        }
    }

    fun resetSignUpState() {
        _signUpState.value = CompanySignUpState.Idle
    }

}