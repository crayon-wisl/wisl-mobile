// com/crayon/wisl/ui/screens/planning/PlanningListViewModel.kt
package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.repository.PlanningRepository
import com.crayon.wisl.ui.screens.ProposalItem
import com.crayon.wisl.ui.screens.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlanningListState(
    val items: List<ProposalItem?> = emptyList(),
    val query: String = "",
    val categories: Set<Category> = emptySet(),
    val statuses: Set<PlanningStatus> = emptySet(),
    val sort: SortType = SortType.LATEST,
    val loading: Boolean = false,
    val error: String? = null,
    val nextCursor: String? = null,
    val hasNext: Boolean = true
)

@HiltViewModel
class PlanningViewModel @Inject constructor(
    private val repo: PlanningRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PlanningListState())
    val state: StateFlow<PlanningListState> = _state

    init { refresh() }

    fun setQuery(q: String) { _state.update { it.copy(query = q) } }

    fun setSort(s: SortType) { _state.update { it.copy(sort = s) }; refresh() }

    fun toggleCategory(c: Category) = _state.update { st ->
        val next = st.categories.toMutableSet().apply { if (!add(c)) remove(c) }.toSet()
        st.copy(categories = next)
    }.also { refresh() }

    fun toggleStatus(s: PlanningStatus) = _state.update { st ->
        val next = st.statuses.toMutableSet().apply { if (!add(s)) remove(s) }.toSet()
        st.copy(statuses = next)
    }.also { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, nextCursor = null, hasNext = true, items = emptyList()) }
            runCatching {
                repo.fetchPage(
                    categories = _state.value.categories,
                    statuses = _state.value.statuses,
                    cursor = null,
                    title = _state.value.query.ifBlank { null },
                    size = 10,
                    sort = _state.value.sort
                )
            }.onSuccess { page ->
                _state.update {
                    page.items.map { p -> p.toUi() }?.let { it1 ->
                        it.copy(
                            items = it1,
                            nextCursor = page.nextCursor,
                            hasNext = page.hasNext,
                            loading = false
                        )
                    }!!
                }
            }.onFailure { e ->
                _state.update { it.copy(loading = false, error = e.message ?: "error") }
            }
        }
    }

    fun loadNext() {
        val st = _state.value
        if (!st.hasNext || st.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repo.fetchPage(
                    categories = st.categories,
                    statuses = st.statuses,
                    cursor = st.nextCursor,
                    title = st.query.ifBlank { null },
                    size = 10,
                    sort = st.sort
                )
            }.onSuccess { page ->
                _state.update {
                    it.copy(
                        items = it.items + page.items.map { p -> p.toUi() },
                        nextCursor = page.nextCursor,
                        hasNext = page.hasNext,
                        loading = false
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(loading = false, error = e.message ?: "error") }
            }
        }
    }


}
