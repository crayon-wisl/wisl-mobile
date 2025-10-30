package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.Author
import com.crayon.wisl.data.response.Comment
import com.crayon.wisl.data.response.IdeaDetail
import com.crayon.wisl.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdeaDetailViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    private val _ideaDetail = MutableStateFlow<IdeaDetail?>(null)
    val ideaDetail: StateFlow<IdeaDetail?> = _ideaDetail.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // ✅ 삭제 성공 여부
    private val _isDeleted = MutableStateFlow(false)
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    // ✅ 토스트 메시지
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun loadIdeaDetail(ideaId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("IdeaDetailVM", "🟢 아이디어 상세 조회 시작 (ideaId=$ideaId)")

            // 1. 아이디어 상세 조회
            ideaRepository.getIdeaDetail(ideaId)
                .onSuccess { response ->
                    Log.d("IdeaDetailVM", "✅ 상세 조회 성공")
                    _ideaDetail.value = IdeaDetail(
                        ideaId = response.ideaId,
                        author = Author(
                            id = response.authorInfo.userId,
                            name = response.authorInfo.nickname,
                            profileImage = response.authorInfo.profileImage
                        ),
                        title = response.title,
                        content = response.content,
                        category = response.category,
                        imageUrls = response.imageUrls,
                        createdAt = response.createdAt,
                        likeCount = response.likedCount,
                        isLiked = response.isLiked,
                        isMine = response.isMine,
                    )
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 상세 조회 실패: ${e.message}")
                    _error.value = e.message
                }

            // 2. 댓글 조회
            ideaRepository.getIdeaComments(ideaId)
                .onSuccess { response ->
                    Log.d("IdeaDetailVM", "✅ 댓글 조회 성공 (${response.comments.size}개)")
                    _comments.value = response.comments.map { commentDto ->
                        Comment(
                            id = commentDto.commentId,
                            author = Author(
                                id = commentDto.authorInfo.userId,
                                name = commentDto.authorInfo.nickname,
                                profileImage = commentDto.authorInfo.profileImage
                            ),
                            content = commentDto.content,
                            createdAt = commentDto.createdAt,
                            isMine = commentDto.isMine,
                            likeCount = 0,  // ✅ 추가 (현재 API에서 제공 안 함)
                            isLiked = false  // ✅ 추가 (현재 API에서 제공 안 함)
                        )
                    }
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 조회 실패: ${e.message}")
                }

            _isLoading.value = false
        }
    }

    // ✅ 아이디어 삭제
    fun deleteIdea(ideaId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("IdeaDetailVM", "🗑️ 아이디어 삭제 요청 (ideaId=$ideaId)")

            ideaRepository.deleteIdea(ideaId)
                .onSuccess {
                    Log.d("IdeaDetailVM", "✅ 삭제 성공")
                    _isDeleted.value = true
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 삭제 실패: ${e.message}")

                    val errorMessage = when {
                        e is retrofit2.HttpException && e.code() == 400 ->
                            "댓글이 달린 글은 삭제할 수 없습니다"
                        e is retrofit2.HttpException && e.code() == 403 ->
                            "삭제 권한이 없습니다"
                        e is retrofit2.HttpException && e.code() == 404 ->
                            "아이디어를 찾을 수 없습니다"
                        else ->
                            "아이디어 삭제에 실패했습니다"
                    }

                    _toastMessage.value = errorMessage
                }

            _isLoading.value = false
        }
    }
}