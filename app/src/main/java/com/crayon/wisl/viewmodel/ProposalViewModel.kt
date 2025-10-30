package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.repository.PlanRepository
import com.crayon.wisl.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProposalViewModel @Inject constructor(
    val planRepository: PlanRepository,
    val userRepository: UserRepository
) : ViewModel() {

    private val _copyrightState =
        MutableStateFlow<CopyrightState>(CopyrightState.Loading)
    val copyrightState: StateFlow<CopyrightState> = _copyrightState.asStateFlow()

    fun getAllPlannings() {
        viewModelScope.launch {
            _copyrightState.value = CopyrightState.Loading
            try {
                val result = planRepository.getAllPlannings()

                result.onSuccess { response ->
                    // 성공 처리
                    Log.d("ProposalViewModel", "기획안 조회 성공: ${response.content.plannings.size}개")
                    _copyrightState.value = CopyrightState.Agreed

                    // 필요시 데이터 저장
                    // _planningsData.value = response.content.plannings

                }.onFailure { exception ->
                    // 실패 = 저작권 미동의로 간주하여 다이얼로그 표시
                    Log.e("ProposalViewModel", "기획안 조회 실패 - 저작권 미동의: ${exception.message}")
                    _copyrightState.value = CopyrightState.NotAgreed
                }

            } catch (e: Exception) {
                Log.e("ProposalViewModel", "예외 발생 - 저작권 미동의: ${e.message}")
                _copyrightState.value = CopyrightState.NotAgreed
            }
        }
    }

    fun registerSignature(signatureImage: String) {
        viewModelScope.launch {
            val result = userRepository.registerSignature(signatureImage)

            result.onSuccess {
                Log.d("ProposalViewModel", "서명 등록 성공")
                _copyrightState.value = CopyrightState.Agreed
            }.onFailure { exception ->
                Log.e("ProposalViewModel", "서명 등록 실패: ${exception.message}")
                _copyrightState.value = CopyrightState.Error(exception.message ?: "서명 등록 실패")
            }
        }
    }

    fun setAgreed() {
        _copyrightState.value = CopyrightState.Agreed
    }

    sealed class CopyrightState {
        data object Loading : CopyrightState()
        data object Agreed : CopyrightState()
        data object NotAgreed : CopyrightState()
        data class Error(val message: String) : CopyrightState()
    }
}
