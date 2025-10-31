package com.crayon.wisl.viewmodel

import android.app.Activity
import android.util.Log
import com.crayon.wisl.repository.AuthRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.BuildConfig
import com.crayon.wisl.util.FcmTokenRegistrar
import com.crayon.wisl.util.TokenManager
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    data object Idle : LoginState()
    data object Loading : LoginState()
    data class Success(val message: String? = null) : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    val tokenManager: TokenManager,
    private val fcmTokenRegistrar: FcmTokenRegistrar
) : ViewModel() {

    companion object {
        private const val TAG = "LoginViewModel"
    }

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()


    // FCM 토큰 등록을 별도 함수로 분리 (public으로 변경하여 외부에서 호출 가능)
    fun updateFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d(TAG, "FCM 토큰 가져오기 성공: ${token.take(20)}...")

                viewModelScope.launch {
                    authRepository.updateFcmToken(token).onSuccess {
                        Log.d(TAG, "FCM 토큰 등록 성공 ✅")
                    }.onFailure { e ->
                        Log.e(TAG, "FCM 토큰 등록 실패: ${e.message}")
                    }
                }
            } else {
                Log.e(TAG, "FCM 토큰 가져오기 실패", task.exception)
            }
        }
    }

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
                            fcmTokenRegistrar.registerOnce(viewModelScope)
                            _loginState.value = LoginState.Success("로그인에 성공했습니다.")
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

    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            Log.d(TAG, "이메일 로그인 요청: email=$email")

            val result = authRepository.loginWithEmail(email, password)
            result.onSuccess {
                Log.d(TAG, "이메일 로그인 성공. 토큰 저장 완료")
                fcmTokenRegistrar.registerOnce(viewModelScope)
                _loginState.value = LoginState.Success("로그인에 성공했습니다.")
            }.onFailure { e ->
                Log.e(TAG, "이메일 로그인 실패: ${e.message}", e)
                _loginState.value = LoginState.Error(e.message ?: "로그인 중 오류가 발생했습니다.")
            }
        }
    }

    private fun registerFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                viewModelScope.launch {
                    authRepository.updateFcmToken(token).onSuccess {
                        Log.d(TAG, "FCM 토큰 등록 성공 ✅")
                    }.onFailure { e ->
                        Log.e(TAG, "FCM 토큰 등록 실패: ${e.message}")
                    }
                }
            }
        }
    }

    fun resetState() { _loginState.value = LoginState.Idle }
}