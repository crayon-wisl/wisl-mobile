package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    // 검색어 상태 관리
    private val _searchQuery = MutableStateFlow<String?>(null)
    val searchQuery: StateFlow<String?> = _searchQuery.asStateFlow()

    // 선택된 카테고리 상태 관리 (필요한 경우)
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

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
}