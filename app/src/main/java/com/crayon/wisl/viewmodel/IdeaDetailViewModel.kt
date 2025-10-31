package com.crayon.wisl.viewmodel

import CommentDto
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

    private val _likeInFlight = MutableStateFlow(false)
    val likeInFlight: StateFlow<Boolean> = _likeInFlight.asStateFlow()

    private val _commentInFlight = MutableStateFlow(false)
    val commentInFlight: StateFlow<Boolean> = _commentInFlight.asStateFlow()

    // 댓글 목록만 재사용할 매핑 함수
    private fun List<CommentDto>.toUi(): List<Comment> = this.map { dto ->
        Comment(
            id = dto.commentId,
            author = Author(
                id = dto.authorInfo.userId,
                name = dto.authorInfo.nickname,
                profileImage = dto.authorInfo.profileImage
            ),
            content = dto.content,
            createdAt = dto.createdAt,
            isMine = dto.isMine,
            likeCount = 0,
            isLiked = false
        )
    }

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
                    Log.d("IdeaDetailVM", "✅ 댓글 조회 성공 (${response.size}개)")
                    _comments.value = response.toUi()
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 조회 실패: ${e.message}")
                }

            _isLoading.value = false
        }
    }

    fun postComment(ideaId: Int, content: String) {
        if (content.isBlank() || _commentInFlight.value) return
        viewModelScope.launch {
            _commentInFlight.value = true
            ideaRepository.createComment(ideaId, content)
                .onSuccess {
                    _toastMessage.value = "댓글이 등록되었어요."
                    // 최신 목록 다시 가져오기
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response -> _comments.value = response.toUi() }
                        .onFailure { e ->
                            Log.e("IdeaDetailVM", "❌ 댓글 재조회 실패: ${e.message}")
                        }
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 등록 실패: ${e.message}")
                    _toastMessage.value = "댓글 등록에 실패했어요."
                }
            _commentInFlight.value = false
        }
    }

    fun updateComment(ideaId: Int, commentId: Int, content: String) {
        if (content.isBlank() || _commentInFlight.value) return
        viewModelScope.launch {
            _commentInFlight.value = true
            ideaRepository.updateComment(ideaId, commentId, content)
                .onSuccess {
                    _toastMessage.value = "댓글이 수정되었어요."
                    // 최신 목록 다시 가져오기
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response -> _comments.value = response.toUi() }
                        .onFailure { e ->
                            Log.e("IdeaDetailVM", "❌ 댓글 재조회 실패: ${e.message}")
                        }
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 수정 실패: ${e.message}")
                    _toastMessage.value = "댓글 수정에 실패했어요."
                }
            _commentInFlight.value = false
        }
    }

    fun deleteComment(ideaId: Int, commentId: Int) {
        if (_commentInFlight.value) return
        viewModelScope.launch {
            _commentInFlight.value = true
            Log.d("IdeaDetailVM", "🗑️ 댓글 삭제 시작 (commentId=$commentId)")

            // ✅ 낙관적 업데이트: 즉시 UI에서 삭제된 상태로 표시
            _comments.value = _comments.value.map { comment ->
                if (comment.id == commentId) {
                    comment.copy(
                        content = "삭제된 댓글입니다",
                        isDeleted = true  // Comment 모델에 isDeleted 필드 추가 필요
                    )
                } else {
                    comment
                }
            }

            ideaRepository.deleteComment(ideaId, commentId)
                .onSuccess {
                    Log.d("IdeaDetailVM", "✅ 댓글 삭제 성공, 댓글 목록 재조회 중...")
                    _toastMessage.value = "댓글이 삭제되었어요."
                    // 최신 목록 다시 가져오기
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response ->
                            Log.d("IdeaDetailVM", "✅ 댓글 재조회 성공 (${response.size}개)")
                            _comments.value = response.toUi()
                            Log.d("IdeaDetailVM", "✅ _comments 업데이트 완료")
                        }
                        .onFailure { e ->
                            Log.e("IdeaDetailVM", "❌ 댓글 재조회 실패: ${e.message}")
                        }
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 삭제 실패: ${e.message}")
                    _toastMessage.value = "댓글 삭제에 실패했어요."
                    // ✅ 실패 시 롤백: 다시 가져오기
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response -> _comments.value = response.toUi() }
                        .onFailure { /* ignore */ }
                }
            _commentInFlight.value = false
        }
    }

    var currentIdeaId: Int = -1
        private set
    fun toggleCommentLike(ideaId: Int, commentId: Int) {
        viewModelScope.launch {
            Log.d("IdeaDetailVM", "❤️ 댓글 좋아요 토글 (commentId=$commentId)")

            // ✅ 낙관적 업데이트
            _comments.value = _comments.value.map { comment ->
                if (comment.id == commentId) {
                    val newIsLiked = !comment.isLiked
                    val newCount = if (newIsLiked) comment.likeCount + 1 else (comment.likeCount - 1).coerceAtLeast(0)
                    comment.copy(isLiked = newIsLiked, likeCount = newCount)
                } else {
                    comment
                }
            }

            ideaRepository.toggleCommentLike(ideaId, commentId)
                .onSuccess {
                    Log.d("IdeaDetailVM", "✅ 댓글 좋아요 토글 성공")
                    // 최신 목록 재조회로 서버 상태 동기화
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response -> _comments.value = response.toUi() }
                        .onFailure { e ->
                            Log.e("IdeaDetailVM", "❌ 댓글 재조회 실패: ${e.message}")
                        }
                }
                .onFailure { e ->
                    Log.e("IdeaDetailVM", "❌ 댓글 좋아요 토글 실패: ${e.message}")
                    // 실패 시 롤백
                    ideaRepository.getIdeaComments(ideaId)
                        .onSuccess { response -> _comments.value = response.toUi() }
                        .onFailure { /* ignore */ }
                }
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

    fun toggleLike() {
        val current = _ideaDetail.value ?: return
        if (_likeInFlight.value) return // 중복 탭 방지

        // 낙관적 업데이트
        val optimisticIsLiked = !current.isLiked
        val optimisticCount = (current.likeCount + if (optimisticIsLiked) 1 else -1).coerceAtLeast(0)

        _ideaDetail.value = current.copy(
            isLiked = optimisticIsLiked,
            likeCount = optimisticCount
        )

        viewModelScope.launch {
            _likeInFlight.value = true
            ideaRepository.toggleLike(current.ideaId)
                .onSuccess { res ->
                    // 서버 값 신뢰: 서버가 count를 내려주면 우선 사용
                    val finalCount = res.likedCount ?: optimisticCount
                    _ideaDetail.value = _ideaDetail.value?.copy(
                        isLiked = res.isLiked,
                        likeCount = finalCount
                    )
                }
                .onFailure { e ->
                    // 실패 시 롤백 + 토스트
                    _ideaDetail.value = current
                    _toastMessage.value = "좋아요 반영에 실패했어요. 잠시 후 다시 시도해주세요."
                    Log.e("IdeaDetailVM", "❌ 좋아요 토글 실패: ${e.message}")
                }
            _likeInFlight.value = false
        }
    }
}