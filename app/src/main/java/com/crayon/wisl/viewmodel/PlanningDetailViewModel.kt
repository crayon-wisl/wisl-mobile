// com/crayon/wisl/viewmodel/ProposalDetailViewModel.kt
package com.crayon.wisl.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.CommentRegisterResponse
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.ProposalRegisterResponse
import com.crayon.wisl.repository.PlanningRepository
import com.crayon.wisl.repository.ProposalRepository
import com.crayon.wisl.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import java.time.OffsetDateTime
import javax.inject.Inject

// 단일 State로 통일
data class ProposalDetailState(
    val item: PlanningDetailResponse? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val comments: List<CommentRegisterResponse> = emptyList(),
    val proposals: List<ProposalRegisterResponse> = emptyList(),
    val likeCount: Int = 0,
    val liked: Boolean = false
)

@HiltViewModel
class PlanningDetailViewModel @Inject constructor(
    private val repo: PlanningRepository,
    private val proposalRepo: ProposalRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProposalDetailState())
    val state: StateFlow<ProposalDetailState> = _state

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId

    init {
        // DataStore 등 I/O면 IO 디스패처 추천
        viewModelScope.launch(Dispatchers.IO) {
            _currentUserId.value = tokenManager.getUserId()
        }
    }

    // UI 토스트 이벤트 (수집해서 Toast/Snackbar로 보여주기)
    private val _toast = MutableSharedFlow<String>()
    val toastFlow = _toast.asSharedFlow()

    fun loadDetail(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.fetchDetail(id) }
                .onSuccess { detail ->
                    _state.update {
                        it.copy(
                            item = detail,
                            loading = false,
                            likeCount = detail.likeNum,
                            liked = detail.userLiked
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message, loading = false) }
                }
        }
    }

    fun toggleLike(planningId: Long) = viewModelScope.launch {
        runCatching { repo.toggleLike(planningId) }
            .onSuccess { res ->
                _state.update { it.copy(likeCount = res.likeCount, liked = res.liked) }
            }
            .onFailure { e -> toast("좋아요 처리 실패: ${e.message}") }
    }

    fun refreshComments(planningId: Long) = viewModelScope.launch {
        runCatching { repo.getComments(planningId) }
            .onSuccess { list -> _state.update { it.copy(comments = list) } }
            .onFailure { e -> toast("댓글 목록 실패: ${e.message}") }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun postComment(
        planningId: Long,
        text: String,
        password4: String?,
        parentId: Long? = null
    ) = viewModelScope.launch {
        android.util.Log.d("PlanningDetailVM", "====================================")
        android.util.Log.d("PlanningDetailVM", "📝 댓글 작성 시작")
        android.util.Log.d("PlanningDetailVM", "   - planningId: $planningId")
        android.util.Log.d("PlanningDetailVM", "   - text: $text")
        android.util.Log.d("PlanningDetailVM", "   - password4: ${if (password4 != null) "\"${password4}\" (String, length=${password4.length})" else "null"}")
        android.util.Log.d("PlanningDetailVM", "   - parentId: $parentId")

        val timestamp = OffsetDateTime.now(java.time.ZoneOffset.UTC).toString()
        android.util.Log.d("PlanningDetailVM", "   - createdAt: $timestamp (UTC)")

        val body = CommentRegisterRequest(
            comment = text,
            createdAt = timestamp,
            password = password4,
            parentId = parentId
        )

        android.util.Log.d("PlanningDetailVM", "📤 Request Body:")
        android.util.Log.d("PlanningDetailVM", "   comment: \"${body.comment}\"")
        android.util.Log.d("PlanningDetailVM", "   createdAt: \"${body.createdAt}\"")
        android.util.Log.d("PlanningDetailVM", "   password: ${if (body.password != null) "\"${body.password}\" (String)" else "null"}")
        android.util.Log.d("PlanningDetailVM", "   parentId: ${body.parentId}")
        android.util.Log.d("PlanningDetailVM", "====================================")

        runCatching { repo.postComment(planningId, body) }
            .onSuccess { response ->
                android.util.Log.d("PlanningDetailVM", "✅ 댓글 등록 성공")
                android.util.Log.d("PlanningDetailVM", "   - commentId: ${response.commentId}")
                android.util.Log.d("PlanningDetailVM", "   - userName: ${response.userName}")
                android.util.Log.d("PlanningDetailVM", "   - hasPassword: ${response.hasPassword}")
                android.util.Log.d("PlanningDetailVM", "   - parentId: ${response.parentId}")
                android.util.Log.d("PlanningDetailVM", "====================================")
                refreshComments(planningId)
            }
            .onFailure { e ->
                android.util.Log.e("PlanningDetailVM", "❌ 댓글 등록 실패")
                android.util.Log.e("PlanningDetailVM", "   - 에러: ${e.message}")
                android.util.Log.e("PlanningDetailVM", "   - 타입: ${e::class.simpleName}")
                android.util.Log.e("PlanningDetailVM", "====================================", e)
                toast("댓글 등록 실패: ${e.message}")
            }
    }

    /** 제안 수락 */
    fun acceptProposal(proposalId: Long, planningId: Long) = viewModelScope.launch {
        runCatching { proposalRepo.acceptProposal(proposalId) }
            .onSuccess {
                toast("제안이 수락되었습니다.")
                refreshProposals(planningId)  // 최신 목록 반영
            }
            .onFailure { e -> toast("수락 실패") }
    }

    /** 제안 거절 */
    fun rejectProposal(proposalId: Long, planningId: Long) = viewModelScope.launch {
        runCatching { proposalRepo.rejectProposal(proposalId) }
            .onSuccess {
                toast("제안이 거절되었습니다.")
                refreshProposals(planningId)
            }
            .onFailure { e -> toast("거절 실패") }
    }

    fun updateComment(commentId: Long, newText: String) = viewModelScope.launch {
        runCatching { repo.updateComment(commentId, newText) }
            .onSuccess { _state.value.item?.id?.let { refreshComments(it) } }
            .onFailure { e -> toast("댓글 수정 실패") }
    }

    fun deleteComment(commentId: Long) = viewModelScope.launch {
        android.util.Log.d("PlanningDetailVM", "====================================")
        android.util.Log.d("PlanningDetailVM", "🗑️ 댓글 삭제 시작")
        android.util.Log.d("PlanningDetailVM", "   - commentId: $commentId")
        android.util.Log.d("PlanningDetailVM", "====================================")

        runCatching { repo.deleteComment(commentId) }
            .onSuccess {
                android.util.Log.d("PlanningDetailVM", "✅ 댓글 삭제 성공")
                android.util.Log.d("PlanningDetailVM", "====================================")
                _state.value.item?.id?.let { refreshComments(it) }
                toast("댓글이 삭제되었습니다")
            }
            .onFailure { e ->
                android.util.Log.e("PlanningDetailVM", "❌ 댓글 삭제 실패")
                android.util.Log.e("PlanningDetailVM", "====================================", e)
                toast("댓글 삭제 실패: ${e.message}")
            }
    }

    fun checkCommentPassword(
        commentId: Long,
        password4: String,
        onSuccess: () -> Unit
    ) = viewModelScope.launch {
        runCatching { repo.checkCommentPassword(commentId, password4) }
            .onSuccess { ok -> if (ok) onSuccess() else toast("비밀번호 불일치") }
            .onFailure { e -> toast("비밀번호 불일치") }
    }

    fun refreshProposals(planningId: Long) = viewModelScope.launch {
        runCatching { repo.getProposals(planningId) }
            .onSuccess { list -> _state.update { it.copy(proposals = list) } }
            .onFailure { e -> toast("제안서 목록 실패") }
    }

    fun registerProposal(
        planningId: Long,
        title: String,
        pdfPart: MultipartBody.Part
    ) = viewModelScope.launch {
        runCatching { repo.registerProposal(planningId, title, pdfPart) }
            .onSuccess { refreshProposals(planningId) }
            .onFailure { e -> toast("제안서 등록 실패") }
    }

    fun updatePlanning(
        planningId: Long,
        title: String,
        content: String,
        category: Category,
        pdfPart: MultipartBody.Part?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        runCatching {
            repo.updatePlanning(planningId, title, content, category, pdfPart)
        }.onSuccess {
            // 최신 상세 재조회
            _state.update { it.copy(item = repo.fetchDetail(planningId)) }
            onSuccess()
        }.onFailure { e ->
            onError(e.message ?: "기획안 수정 실패")
        }
    }

    fun deletePlanning(
        planningId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        runCatching { repo.deletePlanning(planningId) }
            .onSuccess { onSuccess() }
            .onFailure { e -> onError(e.message ?: "기획안 삭제 실패") }
    }

    // ---- 토스트 유틸 ----
    private fun toast(msg: String) {
        viewModelScope.launch { _toast.emit(msg) }
    }

    fun refreshUserId() {
        viewModelScope.launch(Dispatchers.IO) {
            _currentUserId.value = tokenManager.getUserId()
        }
    }
}
