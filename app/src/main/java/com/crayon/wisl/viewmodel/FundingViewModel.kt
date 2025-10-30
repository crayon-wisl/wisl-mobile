package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.FundingsResponse
import com.crayon.wisl.repository.FundingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FundingListState(
    val items: List<FundingsResponse> = emptyList(),
    val query: String = "",
    val categories: Set<Category> = emptySet(),
    val sort: SortType = SortType.LATEST,
    val loading: Boolean = false,
    val error: String? = null,
    val nextCursor: String? = null,
    val hasNext: Boolean = true
)

@HiltViewModel
class FundingViewModel @Inject constructor(
    private val repo: FundingRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FundingListState())
    val state: StateFlow<FundingListState> = _state

    init { refresh() }

    fun setQuery(q: String) { _state.update { it.copy(query = q) } }

    fun setSort(s: SortType) { _state.update { it.copy(sort = s) }; refresh() }

    fun toggleCategory(c: Category) = _state.update { st ->
        val next = st.categories.toMutableSet().apply { if (!add(c)) remove(c) }.toSet()
        st.copy(categories = next)
    }.also { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, nextCursor = null, hasNext = true, items = emptyList()) }
            runCatching {
                repo.fetchPage(
                    categories = _state.value.categories,
                    cursor = null,
                    title = _state.value.query.ifBlank { null },
                    size = 10,
                    sort = _state.value.sort
                )
            }.onSuccess { page ->
                _state.update {
                    it.copy(
                        items = page.items.distinctBy { it.id },   // ← 중복 방지 (혹시 서버가 중복 내려줘도 안전)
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

    fun loadNext() {
        val st = _state.value
        if (!st.hasNext || st.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repo.fetchPage(
                    categories = st.categories,
                    cursor = st.nextCursor,
                    title = st.query.ifBlank { null },
                    size = 10,
                    sort = st.sort
                )
            }.onSuccess { page ->
                _state.update {
                    it.copy(
                        items = (it.items + page.items).distinctBy { it.id },  // ← 병합 중복 방지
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

    fun toggleLike(id: Long) {
        viewModelScope.launch {
            runCatching { repo.toggleLike(id) }
        }
    }
}
