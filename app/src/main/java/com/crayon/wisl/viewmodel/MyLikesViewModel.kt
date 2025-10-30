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
    private val likeRepo: PlanRepository,
    private val ideaRepo: com.crayon.wisl.repository.IdeaRepository,
    private val fundingRepo: com.crayon.wisl.repository.FundingRepository
) : ViewModel() {

    private val _state = MutableStateFlow<LikedPlanListState>(LikedPlanListState.Loading)
    val state: StateFlow<LikedPlanListState> = _state.asStateFlow()

    private val _ideasState = MutableStateFlow<LikedIdeasState>(LikedIdeasState.Loading)
    val ideasState: StateFlow<LikedIdeasState> = _ideasState.asStateFlow()

    private val _fundingsState = MutableStateFlow<LikedFundingsState>(LikedFundingsState.Loading)
    val fundingsState: StateFlow<LikedFundingsState> = _fundingsState.asStateFlow()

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

    /** 좋아요한 아이디어 목록 로드 */
    fun loadLikedIdeas() {
        viewModelScope.launch {
            Log.d("LikedIdeasVM", "🔄 좋아요한 아이디어 불러오기 시작")
            _ideasState.value = LikedIdeasState.Loading

            ideaRepo.getMyLikedIdeas(null, 10)
                .onSuccess { response ->
                    Log.d("LikedIdeasVM", "✅ 불러오기 성공, 개수: ${response.ideas.size}")
                    _ideasState.value = LikedIdeasState.Success(response.ideas)
                }
                .onFailure { e ->
                    Log.e("LikedIdeasVM", "❌ 불러오기 실패: ${e.message}", e)
                    _ideasState.value = LikedIdeasState.Error(
                        e.message ?: "좋아요한 아이디어 목록 불러오기 실패"
                    )
                }
        }
    }

    /** 좋아요한 펀딩 목록 로드 */
    fun loadLikedFundings() {
        viewModelScope.launch {
            Log.d("LikedFundingsVM", "🔄 좋아요한 펀딩 불러오기 시작")
            _fundingsState.value = LikedFundingsState.Loading

            fundingRepo.getLikedFundingHistory()
                .onSuccess { list ->
                    Log.d("LikedFundingsVM", "✅ 불러오기 성공, 개수: ${list.size}")
                    _fundingsState.value = LikedFundingsState.Success(list)
                }
                .onFailure { e ->
                    Log.e("LikedFundingsVM", "❌ 불러오기 실패: ${e.message}", e)
                    _fundingsState.value = LikedFundingsState.Error(
                        e.message ?: "좋아요한 펀딩 목록 불러오기 실패"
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

sealed class LikedIdeasState {
    object Loading : LikedIdeasState()
    data class Success(val ideas: List<com.crayon.wisl.data.response.LikedIdeaItem>) : LikedIdeasState()
    data class Error(val message: String) : LikedIdeasState()
}

sealed class LikedFundingsState {
    object Loading : LikedFundingsState()
    data class Success(val fundings: List<com.crayon.wisl.data.response.LikedFundingResponse>) : LikedFundingsState()
    data class Error(val message: String) : LikedFundingsState()
}
