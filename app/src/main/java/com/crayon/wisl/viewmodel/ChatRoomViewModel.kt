package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.ChatMessageContent
import com.crayon.wisl.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for ChatRoom Screen
 */
sealed class ChatRoomUiState {
    object Loading : ChatRoomUiState()
    data class Success(
        val messages: List<ChatMessageContent>,
        val hasNext: Boolean,
        val proposalId: Int,
        val planningId: Int,
        val contractStatus: String
    ) : ChatRoomUiState()
    data class Error(val message: String) : ChatRoomUiState()
}

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    companion object {
        private const val TAG = "ChatRoomViewModel"
        private const val PAGE_SIZE = 20
    }

    private val _uiState = MutableStateFlow<ChatRoomUiState>(ChatRoomUiState.Loading)
    val uiState: StateFlow<ChatRoomUiState> = _uiState.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private var currentRoomId: Int? = null
    private var currentMessages = mutableListOf<ChatMessageContent>()

    private var lastReadMarkedRoomId: Int? = null

    /**
     * 채팅방 메시지 초기 로드
     *
     * @param roomId 채팅방 ID
     */
    fun loadMessages(roomId: Int) {
        if (currentRoomId == roomId && currentMessages.isNotEmpty()) return

        currentRoomId = roomId
        currentMessages.clear()

        viewModelScope.launch {
            _uiState.value = ChatRoomUiState.Loading
            Log.d(TAG, "채팅 메시지 초기 로드: roomId=$roomId")

            // ✅ 진입 시 읽음 처리(한 번만)
            if (lastReadMarkedRoomId != roomId) {
                chatRepository.markRoomAsRead(roomId)
                    .onSuccess { lastReadMarkedRoomId = roomId }
                    .onFailure { e -> Log.w(TAG, "읽음 처리 실패(무시): ${e.message}") }
            }

            chatRepository.getRoomMessages(roomId, PAGE_SIZE)
                .onSuccess { response ->
                    currentMessages.addAll(response.content)
                    _uiState.value = ChatRoomUiState.Success(
                        messages = currentMessages.toList(),
                        hasNext = response.hasNext,
                        proposalId = response.proposalId,
                        planningId = response.planningId,
                        contractStatus = response.contractStatus
                    )
                    Log.d(TAG, "채팅 메시지 초기 로드 성공: ${response.content.size}개")
                }
                .onFailure { exception ->
                    _uiState.value = ChatRoomUiState.Error(
                        exception.message ?: "채팅 메시지를 불러오는데 실패했습니다."
                    )
                    Log.e(TAG, "채팅 메시지 초기 로드 실패: ${exception.message}")
                }
        }
    }

    /**
     * 다음 페이지 메시지 로드 (무한 스크롤)
     */
    fun loadMoreMessages() {
        val currentState = _uiState.value
        if (currentState !is ChatRoomUiState.Success) return
        if (!currentState.hasNext) {
            Log.d(TAG, "더 이상 불러올 메시지 없음")
            return
        }
        if (_isLoadingMore.value) {
            Log.d(TAG, "이미 로딩 중")
            return
        }

        val roomId = currentRoomId ?: return

        viewModelScope.launch {
            _isLoadingMore.value = true
            Log.d(TAG, "추가 메시지 로드 시작: roomId=$roomId, currentSize=${currentMessages.size}")

            chatRepository.getRoomMessages(roomId, PAGE_SIZE)
                .onSuccess { response ->
                    currentMessages.addAll(response.content)
                    _uiState.value = ChatRoomUiState.Success(
                        messages = currentMessages.toList(),
                        hasNext = response.hasNext,
                        proposalId = response.proposalId,
                        planningId = response.planningId,
                        contractStatus = response.contractStatus
                    )
                    Log.d(TAG, "추가 메시지 로드 성공: +${response.content.size}개, 총 ${currentMessages.size}개")
                }
                .onFailure { exception ->
                    Log.e(TAG, "추가 메시지 로드 실패: ${exception.message}")
                }
                .also {
                    _isLoadingMore.value = false
                }
        }
    }

    /**
     * 새 메시지 추가 (로컬)
     * 실제 전송 API는 별도 구현 필요
     */
    fun addMessage(message: ChatMessageContent) {
        val currentState = _uiState.value
        if (currentState is ChatRoomUiState.Success) {
            currentMessages.add(0, message) // 최신 메시지를 맨 앞에 추가
            _uiState.value = currentState.copy(messages = currentMessages.toList())
            Log.d(TAG, "메시지 추가: ${message.message}")
        }
    }

    fun completeContract(roomId: Int, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.completeContract(roomId)
                .onSuccess {
                    // 현재 UI 상태에 계약 상태 반영 (옵션)
                    val cur = _uiState.value
                    if (cur is ChatRoomUiState.Success) {
                        _uiState.value = cur.copy(contractStatus = "CONTRACT_COMPLETED")
                    }
                    onDone(true)
                }
                .onFailure { e ->
                    Log.w(TAG, "계약 완료 실패: ${e.message}")
                    onDone(false)
                }
        }
    }

    /**
     * 새로고침
     */
    fun refresh() {
        currentRoomId?.let { roomId ->
            currentMessages.clear()
            loadMessages(roomId)
        }
    }
}