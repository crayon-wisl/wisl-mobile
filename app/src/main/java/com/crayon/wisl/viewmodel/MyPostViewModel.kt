package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.FundingHistoryResponse
import com.crayon.wisl.data.response.Idea
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.data.response.ProposalHistoryResponse
import com.crayon.wisl.repository.FundingRepository
import com.crayon.wisl.repository.IdeaRepository
import com.crayon.wisl.repository.PlanRepository
import com.crayon.wisl.repository.ProposalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPostViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val proposalRepository: ProposalRepository,
    private val fundingRepository: FundingRepository,
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    // ------------------------
    // 아이디어 상태
    // ------------------------
    private val _ideasState = MutableStateFlow<IdeasState>(IdeasState.Loading)
    val ideasState: StateFlow<IdeasState> = _ideasState.asStateFlow()

    /** 내 아이디어 목록 로드 (/ideas/my) */
    fun loadMyIdeas() {
        viewModelScope.launch {
            _ideasState.value = IdeasState.Loading
            ideaRepository.getMyIdeas(lastIdeaId = null, size = 10)
                .onSuccess { response ->
                    _ideasState.value = IdeasState.Success(response.ideas, response.hasNext)
                }
                .onFailure { e ->
                    _ideasState.value = IdeasState.Error(
                        e.message ?: "아이디어 목록을 불러오지 못했습니다."
                    )
                }
        }
    }

    // ------------------------
    // 기획안 상태
    // ------------------------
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

    // ------------------------
    // 제안서 상태
    // ------------------------
    private val _proposalsState = MutableStateFlow<ProposalsState>(ProposalsState.Loading)
    val proposalsState: StateFlow<ProposalsState> = _proposalsState.asStateFlow()

    /** 제안서 목록 로드 (/proposals/history) */
    fun loadProposals() {
        viewModelScope.launch {
            _proposalsState.value = ProposalsState.Loading
            proposalRepository.getProposalsHistory()
                .onSuccess { items ->
                    _proposalsState.value = ProposalsState.Success(items)
                }
                .onFailure { e ->
                    _proposalsState.value = ProposalsState.Error(
                        e.message ?: "제안서 목록을 불러오지 못했습니다."
                    )
                }
        }
    }

    // ------------------------
    // 펀딩 상태
    // ------------------------
    private val _fundingsState = MutableStateFlow<FundingsState>(FundingsState.Loading)
    val fundingsState: StateFlow<FundingsState> = _fundingsState.asStateFlow()

    /** 펀딩 목록 로드 (/fundings/history) */
    fun loadFundingHistory() {
        viewModelScope.launch {
            _fundingsState.value = FundingsState.Loading
            fundingRepository.getFundingHistory()
                .onSuccess { items ->
                    _fundingsState.value = FundingsState.Success(items)
                }
                .onFailure { e ->
                    _fundingsState.value = FundingsState.Error(
                        e.message ?: "펀딩 목록을 불러오지 못했습니다."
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

/** 제안서 목록 상태 */
sealed class ProposalsState {
    object Loading : ProposalsState()
    data class Success(val items: List<ProposalHistoryResponse>) : ProposalsState()
    data class Error(val message: String) : ProposalsState()
}

/** 펀딩 목록 상태 */
sealed class FundingsState {
    object Loading : FundingsState()
    data class Success(val items: List<FundingHistoryResponse>) : FundingsState()
    data class Error(val message: String) : FundingsState()
}

/** 아이디어 목록 상태 */
sealed class IdeasState {
    object Loading : IdeasState()
    data class Success(val items: List<Idea>, val hasNext: Boolean) : IdeasState()
    data class Error(val message: String) : IdeasState()
}
