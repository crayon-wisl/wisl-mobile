package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.PointHistoryResponse
import com.crayon.wisl.repository.PointRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PointViewModel @Inject constructor(
    private val pointRepository: PointRepository
) : ViewModel() {

    private val _pointHistoryState = MutableStateFlow<PointHistoryState>(PointHistoryState.Loading)
    val pointHistoryState: StateFlow<PointHistoryState> = _pointHistoryState.asStateFlow()

    /** 포인트 내역 로드 */
    fun loadPointHistory() {
        viewModelScope.launch {
            _pointHistoryState.value = PointHistoryState.Loading
            pointRepository.getPointHistory()
                .onSuccess { response ->
                    _pointHistoryState.value = PointHistoryState.Success(response)
                }
                .onFailure { e ->
                    _pointHistoryState.value = PointHistoryState.Error(
                        e.message ?: "포인트 내역을 불러오지 못했습니다."
                    )
                }
        }
    }
}

/** 포인트 내역 상태 */
sealed class PointHistoryState {
    object Loading : PointHistoryState()
    data class Success(val data: PointHistoryResponse) : PointHistoryState()
    data class Error(val message: String) : PointHistoryState()
}
