package com.crayon.wisl.viewmodel

import android.app.Activity
import android.util.Log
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
    data class Success(val message: String? = null) : LoginState()   // ← 메시지 포함 가능하게 변경
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    companion object {
        private const val TAG = "LoginViewModel" // ← TAG 추가
    }

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    /** Google 로그인 전체 플로우 실행 */
    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            val tokenResult = authRepository.getGoogleIdToken(BuildConfig.GOOGLE_CLIENT_ID, activity)
            tokenResult.fold(
                onSuccess = { idToken ->
                    val result = authRepository.loginWithGoogle(idToken)
                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "구글 로그인 성공. 토큰 저장 완료")
                            _loginState.value = LoginState.Success("로그인에 성공했습니다.") // ← 메시지 전달
                        },
                        onFailure = { e ->
                            Log.e(TAG, "구글 로그인 서버 연동 실패: ${e.message}", e)
                            _loginState.value = LoginState.Error(e.message ?: "서버 로그인 실패")
                        }
                    )
                },
                onFailure = { e ->
                    Log.e(TAG, "구글 ID 토큰 발급 실패: ${e.message}", e)
                    _loginState.value = LoginState.Error(e.message ?: "Google 로그인 실패")
                }
            )
        }
    }

    /** 일반 이메일/비밀번호 로그인 */
    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            Log.d(TAG, "이메일 로그인 요청: email=$email")

            val result = authRepository.loginWithEmail(email, password)
            result.onSuccess {
                Log.d(TAG, "이메일 로그인 성공. 토큰 저장 완료")
                _loginState.value = LoginState.Success("로그인에 성공했습니다.") // ← 메시지 전달
            }.onFailure { e ->
                Log.e(TAG, "이메일 로그인 실패: ${e.message}", e)
                _loginState.value = LoginState.Error(e.message ?: "로그인 중 오류가 발생했습니다.")
            }
        }
    }

    fun resetState() { _loginState.value = LoginState.Idle }
}
