package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.Idea
import com.crayon.wisl.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    private val _hasLoadFailed = MutableStateFlow(false)
    val hasLoadFailed = _hasLoadFailed.asStateFlow()

    private val _ideas = MutableStateFlow<List<Idea>>(emptyList())
    val ideas: StateFlow<List<Idea>> = _ideas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _hasNext = MutableStateFlow(true)
    val hasNext: StateFlow<Boolean> = _hasNext.asStateFlow()

    private val _searchQuery = MutableStateFlow<String?>(null)
    val searchQuery: StateFlow<String?> = _searchQuery.asStateFlow()

    private val _isInitialLoadComplete = MutableStateFlow(false)
    val isInitialLoadComplete: StateFlow<Boolean> = _isInitialLoadComplete.asStateFlow()

    // ✅ 실제 로딩 진행 중인지 추적 (StateFlow 업데이트 전에 체크)
    private var isLoadingInProgress = false

    private var retryCount = 0
    private val maxRetryCount = 3  // ⭐ 최대 재시도 횟수

    /**
     * 초기 데이터 로드 (lastIdeaId 없이)
     */
    fun loadIdeas() {
        if (_isInitialLoadComplete.value) {
            Log.d("HomeViewModel", "⏸️ 초기 로드 이미 완료됨 - 스킵")
            return
        }

        if (isLoadingInProgress) {
            Log.d("HomeViewModel", "⏸️ 이미 로딩 진행 중 - 스킵")
            return
        }

        // ⭐ 재시도 횟수 체크
        if (retryCount >= maxRetryCount) {
            Log.e("HomeViewModel", "❌ 최대 재시도 횟수 초과 - 중단")
            _error.value = "서버 연결에 실패했습니다. 잠시 후 다시 시도해주세요."
            _isInitialLoadComplete.value = true
            _hasLoadFailed.value = true
            return
        }

        viewModelScope.launch {
            isLoadingInProgress = true
            _isLoading.value = true
            _error.value = null

            try {
                Log.d("HomeViewModel", "📡 초기 아이디어 로드 시작 (시도 ${retryCount + 1}/$maxRetryCount)")
                val result = ideaRepository.getIdeas(lastIdeaId = null, size = 10)

                result.onSuccess { response ->
                    Log.d("HomeViewModel", "✅ 초기 로드 성공: ${response.ideas.size}개")
                    _ideas.value = response.ideas
                    _hasNext.value = response.hasNext
                    _isInitialLoadComplete.value = true
                    retryCount = 0  // ⭐ 성공 시 카운트 리셋
                }.onFailure { throwable ->
                    retryCount++  // ⭐ 실패 시 카운트 증가
                    _hasLoadFailed.value = true
                    Log.e("HomeViewModel", "❌ 초기 로드 실패 (${retryCount}/$maxRetryCount): ${throwable.message}")
                    handleFailure(throwable)
                    _isInitialLoadComplete.value = true
                }
            } catch (e: Exception) {
                retryCount++
                Log.e("HomeViewModel", "❌ 초기 로드 예외 (${retryCount}/$maxRetryCount): ${e.message}")
                _error.value = "아이디어를 불러오는데 실패했습니다."
                _isInitialLoadComplete.value = true
            } finally {
                _isLoading.value = false
                isLoadingInProgress = false
            }
        }
    }

    /**
     * 추가 데이터 로드 (무한 스크롤용)
     */
    fun loadMoreIdeas() {
        // ✅ 초기 로드 미완료 시 차단
        if (!_isInitialLoadComplete.value) {
            Log.d("HomeViewModel", "⏸️ 초기 로드 미완료 - 추가 로드 차단")
            return
        }

        // ✅ 이미 로딩 진행 중이면 차단
        if (isLoadingInProgress) {
            Log.d("HomeViewModel", "⏸️ 이미 로딩 진행 중 - 추가 로드 차단")
            return
        }

        // ✅ 더 이상 데이터가 없으면 차단
        if (!_hasNext.value) {
            Log.d("HomeViewModel", "⏸️ 더 이상 데이터 없음 - 추가 로드 차단")
            return
        }

        viewModelScope.launch {
            isLoadingInProgress = true
            _isLoading.value = true

            try {
                val currentList = _ideas.value
                val lastIdeaId = currentList.lastOrNull()?.ideaId

                Log.d("HomeViewModel", "📡 추가 로드 시작 (lastIdeaId=$lastIdeaId, 현재 ${currentList.size}개)")

                val result = ideaRepository.getIdeas(lastIdeaId = lastIdeaId, size = 10)

                result.onSuccess { response ->
                    if (response.ideas.isEmpty()) {
                        Log.d("HomeViewModel", "📭 빈 응답 - 더 이상 데이터 없음")
                        _hasNext.value = false
                    } else {
                        // ✅ 중복 제거하면서 병합
                        val newIdeas = response.ideas.filter { newIdea ->
                            currentList.none { it.ideaId == newIdea.ideaId }
                        }
                        val merged = currentList + newIdeas

                        Log.d("HomeViewModel", "✅ 추가 로드 성공: 새로운 ${newIdeas.size}개 (총 ${merged.size}개), hasNext=${response.hasNext}")

                        _ideas.value = merged
                        _hasNext.value = response.hasNext
                    }
                }.onFailure { throwable ->
                    Log.e("HomeViewModel", "❌ 추가 로드 실패: ${throwable.message}")
                    handleFailure(throwable)
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "❌ 추가 로드 예외: ${e.message}")
                _error.value = "추가 데이터를 불러오는데 실패했습니다."
            } finally {
                _isLoading.value = false
                isLoadingInProgress = false
            }
        }
    }

    private fun handleFailure(throwable: Throwable) {
        when {
            throwable is HttpException && throwable.code() == 404 -> {
                Log.d("HomeViewModel", "📭 404 에러 - 더 이상 데이터 없음")
                _hasNext.value = false
                // 404는 에러로 표시하지 않음
            }
            else -> {
                _error.value = throwable.message ?: "데이터를 불러오는데 실패했습니다."
            }
        }
    }

    fun refresh() {
        Log.d("HomeViewModel", "🔄 새로고침 시작")

        // ⭐ 새로고침 시 재시도 카운트 리셋
        retryCount = 0

        _ideas.value = emptyList()
        _hasNext.value = true
        _error.value = null
        _isInitialLoadComplete.value = false
        isLoadingInProgress = false
        _hasLoadFailed.value = false

        loadIdeas()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearchQuery() {
        _searchQuery.value = null
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("HomeViewModel", "🔴 ViewModel 정리됨")
    }
}