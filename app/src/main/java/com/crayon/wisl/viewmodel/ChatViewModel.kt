package com.crayon.wisl.viewmodel

import kotlin.collections.filter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.ChatRoom
import com.crayon.wisl.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatUiState {
    object Loading : ChatUiState()
    data class Success(val chatRooms: List<ChatRoom>) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
    object Empty : ChatUiState()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /**
     * 채팅방 목록 로드
     */
    fun loadChatRooms() {
        viewModelScope.launch {
            _uiState.value = ChatUiState.Loading

            chatRepository.getChatRooms()
                .onSuccess { chatRooms ->
                    _uiState.value = if (chatRooms.isEmpty()) {
                        ChatUiState.Empty
                    } else {
                        ChatUiState.Success(chatRooms)
                    }
                }
                .onFailure { exception ->
                    _uiState.value = ChatUiState.Error(
                        exception.message ?: "채팅방 목록을 불러오는데 실패했습니다."
                    )
                }
        }
    }

    /**
     * 채팅방 나가기
     */
    fun exitChatRoom(roomId: Int) {
        viewModelScope.launch {
            chatRepository.exitChatRoom(roomId)
                .onSuccess {
                    // 로컬에서도 제거
                    val currentState = _uiState.value
                    if (currentState is ChatUiState.Success) {
                        val updatedList = currentState.chatRooms.filter { it.roomId != roomId }
                        _uiState.value = if (updatedList.isEmpty()) {
                            ChatUiState.Empty
                        } else {
                            ChatUiState.Success(updatedList)
                        }
                    }
                }
                .onFailure { exception ->
                    // 실패 시 에러 처리 (Toast 등으로 사용자에게 알림)
                    // TODO: 에러 이벤트 처리
                }
        }
    }
}