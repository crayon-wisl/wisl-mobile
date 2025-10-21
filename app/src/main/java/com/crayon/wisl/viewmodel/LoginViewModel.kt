package com.crayon.wisl.viewmodel

import com.crayon.wisl.repository.AuthRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    data object Idle : LoginState()
    data object Loading : LoginState()
    data class Success(
        val accessToken: String,
        val userName: String?
    ) : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    /**
     * Google 로그인 전체 플로우 실행
     */
    fun signInWithGoogle() {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            // 1. Google ID Token 가져오기
            val tokenResult = authRepository.getGoogleIdToken(BuildConfig.GOOGLE_CLIENT_ID)

            tokenResult.fold(
                onSuccess = { idToken ->
                    // 2. 백엔드 서버로 ID Token 전송
                    loginWithGoogleToken(idToken)
                },
                onFailure = { exception ->
                    _loginState.value = LoginState.Error(
                        exception.message ?: "Google 로그인에 실패했습니다."
                    )
                }
            )
        }
    }

    /**
     * Google ID Token으로 백엔드 로그인
     */
    private suspend fun loginWithGoogleToken(idToken: String) {
        val result = authRepository.loginWithGoogle(idToken)

        result.fold(
            onSuccess = { loginResponse ->
                // 액세스 토큰 저장은 UseCase나 Repository에서 처리
                _loginState.value = LoginState.Success(
                    accessToken = loginResponse.accessToken,
                    userName = loginResponse.name
                )
            },
            onFailure = { exception ->
                _loginState.value = LoginState.Error(
                    exception.message ?: "서버 로그인에 실패했습니다."
                )
            }
        )
    }

    /**
     * 일반 이메일/비밀번호 로그인
     */
    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            val result = authRepository.loginWithEmail(email, password)

            result.fold(
                onSuccess = { loginResponse ->
                    _loginState.value = LoginState.Success(
                        accessToken = loginResponse.accessToken,
                        userName = loginResponse.name
                    )
                },
                onFailure = { exception ->
                    _loginState.value = LoginState.Error(
                        exception.message ?: "로그인에 실패했습니다."
                    )
                }
            )
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}