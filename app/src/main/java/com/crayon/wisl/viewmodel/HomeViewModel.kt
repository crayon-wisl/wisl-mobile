package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.Idea
import com.crayon.wisl.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    // 아이디어 목록 상태
    private val _ideas = MutableStateFlow<List<Idea>>(emptyList())
    val ideas: StateFlow<List<Idea>> = _ideas.asStateFlow()

    // 로딩 상태
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // 에러 상태
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // 더 불러올 데이터가 있는지
    private val _hasNext = MutableStateFlow(true)
    val hasNext: StateFlow<Boolean> = _hasNext.asStateFlow()

    // 검색어 상태 관리
    private val _searchQuery = MutableStateFlow<String?>(null)
    val searchQuery: StateFlow<String?> = _searchQuery.asStateFlow()

    // 선택된 카테고리 상태 관리
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    init {
        loadIdeas()
    }

    /**
     * 아이디어 목록 불러오기 (초기 로딩 또는 새로고침)
     */
    fun loadIdeas() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            ideaRepository.getIdeas(lastIdeaId = null, size = 10)
                .onSuccess { response ->
                    _ideas.value = response.ideas
                    _hasNext.value = response.hasNext
                }
                .onFailure { throwable ->
                    _error.value = throwable.message ?: "아이디어 목록을 불러오는데 실패했습니다."
                }

            _isLoading.value = false
        }
    }

    /**
     * 더 많은 아이디어 불러오기 (페이징)
     */
    fun loadMoreIdeas() {
        if (_isLoading.value || !_hasNext.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val lastIdeaId = _ideas.value.lastOrNull()?.ideasId

            ideaRepository.getIdeas(lastIdeaId = lastIdeaId, size = 10)
                .onSuccess { response ->
                    _ideas.value = _ideas.value + response.ideas
                    _hasNext.value = response.hasNext
                }
                .onFailure { throwable ->
                    _error.value = throwable.message ?: "아이디어 목록을 불러오는데 실패했습니다."
                }

            _isLoading.value = false
        }
    }

    /**
     * 검색어 설정
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * 검색어 초기화
     */
    fun clearSearchQuery() {
        _searchQuery.value = null
    }

    /**
     * 카테고리 선택/해제
     */
    fun toggleCategory(category: String) {
        _selectedCategory.value = if (_selectedCategory.value == category) {
            null
        } else {
            category
        }
    }

    /**
     * 카테고리 초기화
     */
    fun clearCategory() {
        _selectedCategory.value = null
    }

    /**
     * 모든 필터 초기화
     */
    fun clearAllFilters() {
        _searchQuery.value = null
        _selectedCategory.value = null
    }

    /**
     * 에러 메시지 초기화
     */
    fun clearError() {
        _error.value = null
    }
}