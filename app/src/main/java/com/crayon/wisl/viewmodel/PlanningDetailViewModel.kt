// com/crayon/wisl/viewmodel/ProposalDetailViewModel.kt
package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.repository.PlanningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProposalDetailState(
    val item: PlanningDetailResponse? = null,
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PlanningDetailViewModel @Inject constructor(
    private val repo: PlanningRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProposalDetailState())
    val state: StateFlow<ProposalDetailState> = _state

    fun loadDetail(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.fetchDetail(id) }
                .onSuccess { detail ->
                    _state.update { it.copy(item = detail, loading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message, loading = false) }
                }
        }
    }
}
