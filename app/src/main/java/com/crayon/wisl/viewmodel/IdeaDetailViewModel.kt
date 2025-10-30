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
                        images = response.imageUrls,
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
}