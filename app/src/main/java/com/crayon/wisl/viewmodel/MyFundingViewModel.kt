package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.MyFundingResponse
import com.crayon.wisl.repository.FundingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyFundingViewModel @Inject constructor(
    private val fundingRepository: FundingRepository
) : ViewModel() {

    private val _state = MutableStateFlow<MyFundingState>(MyFundingState.Loading)
    val state: StateFlow<MyFundingState> = _state.asStateFlow()

    init {
        loadSupportsHistory()
    }

    fun loadSupportsHistory() {
        viewModelScope.launch {
            Log.d("MyFundingVM", "🔄 펀딩 후원 내역 불러오기 시작")
            _state.value = MyFundingState.Loading

            fundingRepository.getSupportsHistory()
                .onSuccess { list ->
                    Log.d("MyFundingVM", "✅ 불러오기 성공, 개수: ${list.size}")
                    _state.value = MyFundingState.Success(list)
                }
                .onFailure { e ->
                    Log.e("MyFundingVM", "❌ 불러오기 실패: ${e.message}", e)
                    _state.value = MyFundingState.Error(
                        e.message ?: "펀딩 후원 내역 불러오기 실패"
                    )
                }
        }
    }
}

sealed class MyFundingState {
    object Loading : MyFundingState()
    data class Success(val fundings: List<MyFundingResponse>) : MyFundingState()
    data class Error(val message: String) : MyFundingState()
}
