package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.FundingCommentHistoryResponse
import com.crayon.wisl.data.response.LikedIdeaItem
import com.crayon.wisl.data.response.PlanningCommentHistoryResponse
import com.crayon.wisl.repository.FundingRepository
import com.crayon.wisl.repository.IdeaRepository
import com.crayon.wisl.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyCommentsViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val fundingRepository: FundingRepository,
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    private val _ideaCommentsState = MutableStateFlow<IdeaCommentsState>(IdeaCommentsState.Loading)
    val ideaCommentsState: StateFlow<IdeaCommentsState> = _ideaCommentsState.asStateFlow()

    private val _planningCommentsState = MutableStateFlow<PlanningCommentsState>(PlanningCommentsState.Loading)
    val planningCommentsState: StateFlow<PlanningCommentsState> = _planningCommentsState.asStateFlow()

    private val _fundingCommentsState = MutableStateFlow<FundingCommentsState>(FundingCommentsState.Loading)
    val fundingCommentsState: StateFlow<FundingCommentsState> = _fundingCommentsState.asStateFlow()

    fun loadIdeaComments() {
        viewModelScope.launch {
            Log.d("MyCommentsVM", "🔄 댓글단 아이디어 불러오기 시작")
            _ideaCommentsState.value = IdeaCommentsState.Loading

            ideaRepository.getMyCommentedIdeas()
                .onSuccess { response ->
                    Log.d("MyCommentsVM", "✅ 아이디어 불러오기 성공, 개수: ${response.ideas.size}")
                    _ideaCommentsState.value = IdeaCommentsState.Success(response.ideas)
                }
                .onFailure { e ->
                    Log.e("MyCommentsVM", "❌ 아이디어 불러오기 실패: ${e.message}", e)
                    _ideaCommentsState.value = IdeaCommentsState.Error(
                        e.message ?: "댓글단 아이디어 목록 불러오기 실패"
                    )
                }
        }
    }

    fun loadPlanningComments() {
        viewModelScope.launch {
            Log.d("MyCommentsVM", "🔄 댓글단 기획안 불러오기 시작")
            _planningCommentsState.value = PlanningCommentsState.Loading

            planRepository.getPlanningCommentHistory()
                .onSuccess { list ->
                    Log.d("MyCommentsVM", "✅ 기획안 불러오기 성공, 개수: ${list.size}")
                    _planningCommentsState.value = PlanningCommentsState.Success(list)
                }
                .onFailure { e ->
                    Log.e("MyCommentsVM", "❌ 기획안 불러오기 실패: ${e.message}", e)
                    _planningCommentsState.value = PlanningCommentsState.Error(
                        e.message ?: "댓글단 기획안 목록 불러오기 실패"
                    )
                }
        }
    }

    fun loadFundingComments() {
        viewModelScope.launch {
            Log.d("MyCommentsVM", "🔄 댓글단 펀딩 불러오기 시작")
            _fundingCommentsState.value = FundingCommentsState.Loading

            fundingRepository.getFundingCommentHistory()
                .onSuccess { list ->
                    Log.d("MyCommentsVM", "✅ 펀딩 불러오기 성공, 개수: ${list.size}")
                    _fundingCommentsState.value = FundingCommentsState.Success(list)
                }
                .onFailure { e ->
                    Log.e("MyCommentsVM", "❌ 펀딩 불러오기 실패: ${e.message}", e)
                    _fundingCommentsState.value = FundingCommentsState.Error(
                        e.message ?: "댓글단 펀딩 목록 불러오기 실패"
                    )
                }
        }
    }
}

sealed class IdeaCommentsState {
    object Loading : IdeaCommentsState()
    data class Success(val ideas: List<LikedIdeaItem>) : IdeaCommentsState()
    data class Error(val message: String) : IdeaCommentsState()
}

sealed class PlanningCommentsState {
    object Loading : PlanningCommentsState()
    data class Success(val plannings: List<PlanningCommentHistoryResponse>) : PlanningCommentsState()
    data class Error(val message: String) : PlanningCommentsState()
}

sealed class FundingCommentsState {
    object Loading : FundingCommentsState()
    data class Success(val fundings: List<FundingCommentHistoryResponse>) : FundingCommentsState()
    data class Error(val message: String) : FundingCommentsState()
}
