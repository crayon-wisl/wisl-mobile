package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyLikesViewModel @Inject constructor(
    private val likeRepo: PlanRepository
) : ViewModel() {

    private val _state = MutableStateFlow<LikedPlanListState>(LikedPlanListState.Loading)
    val state: StateFlow<LikedPlanListState> = _state.asStateFlow()

    /** 좋아요한 기획안 목록 로드 */
    fun loadLikedPlans() {
        viewModelScope.launch {
            Log.d("LikedPlanVM", "🔄 좋아요한 기획안 불러오기 시작")
            _state.value = LikedPlanListState.Loading

            likeRepo.getLikedPlanHistory()
                .onSuccess { list ->
                    Log.d("LikedPlanVM", "✅ 불러오기 성공, 개수: ${list.size}")
                    _state.value = LikedPlanListState.Success(list)
                }
                .onFailure { e ->
                    Log.e("LikedPlanVM", "❌ 불러오기 실패: ${e.message}", e)
                    _state.value = LikedPlanListState.Error(
                        e.message ?: "좋아요한 기획안 목록 불러오기 실패"
                    )
                }
        }
    }
}

/** UI State */
sealed class LikedPlanListState {
    object Loading : LikedPlanListState()
    data class Success(val plans: List<PlanLikeResponse>) : LikedPlanListState()
    data class Error(val message: String) : LikedPlanListState()
}
