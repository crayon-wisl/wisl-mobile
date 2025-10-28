
package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.UserInfoResponse
import com.crayon.wisl.repository.AuthRepository
import com.crayon.wisl.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LogoutState {
    object Idle : LogoutState()
    object Loading : LogoutState()
    object Success : LogoutState()
    data class Error(val message: String) : LogoutState()
}

sealed class UserInfoState {
    object Idle : UserInfoState()
    object Loading : UserInfoState()
    data class Success(val userInfo: UserInfoResponse) : UserInfoState()
    data class Error(val message: String) : UserInfoState()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _logoutState = MutableStateFlow<LogoutState>(LogoutState.Idle)
    val logoutState: StateFlow<LogoutState> = _logoutState

    private val _userInfoState = MutableStateFlow<UserInfoState>(UserInfoState.Idle)
    val userInfoState: StateFlow<UserInfoState> = _userInfoState

    fun loadUserInfo() {
        viewModelScope.launch {
            _userInfoState.value = UserInfoState.Loading

            val result = userRepository.getUserInfo()

            _userInfoState.value = result.fold(
                onSuccess = { UserInfoState.Success(it) },
                onFailure = { UserInfoState.Error(it.message ?: "유저 정보 조회 실패") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutState.value = LogoutState.Loading

            val result = authRepository.logout()

            _logoutState.value = result.fold(
                onSuccess = { LogoutState.Success },
                onFailure = { LogoutState.Error(it.message ?: "로그아웃 실패") }
            )
        }
    }

    fun resetLogoutState() {
        _logoutState.value = LogoutState.Idle
    }
}