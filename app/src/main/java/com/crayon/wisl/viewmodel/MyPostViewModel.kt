package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPostViewModel @Inject constructor(
    private val planRepository: PlanRepository
) : ViewModel() {

    private val _planListState = MutableStateFlow<PlanListState>(PlanListState.Loading)
    val planListState: StateFlow<PlanListState> = _planListState.asStateFlow()

    /** 기획안 목록 로드 */
    fun loadPlanList() {
        viewModelScope.launch {
            _planListState.value = PlanListState.Loading
            planRepository.getPlanHistory()
                .onSuccess { plans ->
                    _planListState.value = PlanListState.Success(plans)
                }
                .onFailure { error ->
                    _planListState.value = PlanListState.Error(
                        error.message ?: "기획안 목록을 불러오는데 실패했습니다."
                    )
                }
        }
    }
}

/** 기획안 목록 상태 */
sealed class PlanListState {
    object Loading : PlanListState()
    data class Success(val plans: List<PlanListResponse>) : PlanListState()
    data class Error(val message: String) : PlanListState()
}