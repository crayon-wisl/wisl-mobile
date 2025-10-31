package com.crayon.wisl.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.response.CommentRegisterResponse
import com.crayon.wisl.data.response.FundingDetailResponse
import com.crayon.wisl.data.response.FundingNoticeResponse
import com.crayon.wisl.repository.FundingRepository
import com.crayon.wisl.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import javax.inject.Inject

data class FundingDetailState(
    val item: FundingDetailResponse? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val comments: List<CommentRegisterResponse> = emptyList(),
    val notices: List<FundingNoticeResponse> = emptyList(),
    val likeCount: Int = 0,
    val liked: Boolean = false
)

@HiltViewModel
class FundingDetailViewModel @Inject constructor(
    private val repo: FundingRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(FundingDetailState())
    val state: StateFlow<FundingDetailState> = _state

    private val _toast = MutableSharedFlow<String>()
    val toastFlow = _toast.asSharedFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId

    init {
        // DataStore 등 I/O면 IO 디스패처 추천
        viewModelScope.launch(Dispatchers.IO) {
            _currentUserId.value = tokenManager.getUserId()
        }
    }

    fun loadDetail(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.fetchDetail(id) }
                .onSuccess { detail ->
                    _state.update {
                        it.copy(
                            item = detail,
                            loading = false,
                            likeCount = detail.likeCount,
                            liked = detail.userLiked
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message, loading = false) }
                }
        }
    }

    fun toggleLike(fundingId: Long) = viewModelScope.launch {
        runCatching { repo.toggleLike(fundingId) }
            .onSuccess { res -> _state.update { it.copy(likeCount = res.likeCount, liked = res.liked) } }
            .onFailure { e -> toast("좋아요 처리 실패: ${e.message}") }
    }

    fun refreshComments(fundingId: Long) = viewModelScope.launch {
        runCatching { repo.getComments(fundingId) }
            .onSuccess { list -> _state.update { it.copy(comments = list) } }
            .onFailure { e -> toast("댓글 목록 실패: ${e.message}") }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun postComment(
        fundingId: Long,
        text: String,
        password4: String?,
        parentId: Long? = null
    ) = viewModelScope.launch {
        val body = CommentRegisterRequest(
            comment = text,
            createdAt = OffsetDateTime.now().toString(),
            password = password4,
            parentId = parentId
        )
        runCatching { repo.postComment(fundingId, body) }
            .onSuccess { refreshComments(fundingId) }
            .onFailure { e -> toast("댓글 등록 실패: ${e.message}") }
    }

    fun updateComment(commentId: Long, newText: String) = viewModelScope.launch {
        runCatching { repo.updateComment(commentId, newText) }
            .onSuccess { _state.value.item?.id?.let { refreshComments(it) } }
            .onFailure { e -> toast("댓글 수정 실패: ${e.message}") }
    }

    fun deleteComment(commentId: Long) = viewModelScope.launch {
        runCatching { repo.deleteComment(commentId) }
            .onSuccess { _state.value.item?.id?.let { refreshComments(it) } }
            .onFailure { e -> toast("댓글 삭제 실패: ${e.message}") }
    }

    fun checkCommentPassword(
        commentId: Long,
        password4: String,
        onSuccess: () -> Unit
    ) = viewModelScope.launch {
        runCatching { repo.checkCommentPassword(commentId, password4) }
            .onSuccess { ok -> if (ok) onSuccess() else toast("비밀번호 불일치") }
            .onFailure { e -> toast("비밀번호 확인 실패: ${e.message}") }
    }

    fun refreshNotices(fundingId: Long) = viewModelScope.launch {
        runCatching { repo.getNotices(fundingId) }
            .onSuccess { list -> _state.update { it.copy(notices = list) } }
            .onFailure { e -> toast("공지 목록 실패: ${e.message}") }
    }

    private fun toast(msg: String) {
        viewModelScope.launch { _toast.emit(msg) }
    }
}

