package com.crayon.wisl.viewmodel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.ChatMessageContent
import com.crayon.wisl.repository.ChatGrpcRepository
import com.crayon.wisl.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.ssafy.chattingservice.grpc.ChatMessage
import java.time.ZonedDateTime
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
    private val chatRepository: ChatRepository,
    private val chatGrpcRepository: ChatGrpcRepository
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

    /** 현재 gRPC가 연결된 방 (중복 연결 방지용) */
    private var connectedRoomId: Int? = null

    /** 실시간 수신 collect 잡 (중복 수집 방지용) */
    private var incomingJob: Job? = null

    /** 채팅방 진입 시 gRPC 연결 + Join + 스트림 시작 */
    fun connectGrpc(roomId: Int, userId: Long?, userName: String?) {
        if (connectedRoomId == roomId) return
        connectedRoomId = roomId

        viewModelScope.launch {
            // ✅ suspend connect 기다림
            chatGrpcRepository.connect()

            // ✅ connect 끝난 뒤 join 호출
            chatGrpcRepository.join(roomId.toLong(), userId, userName) { ok ->
                Log.d(TAG, "JoinRoom: $ok")
                if (!ok) {
                    connectedRoomId = null
                    chatGrpcRepository.disconnect()
                    if (_uiState.value !is ChatRoomUiState.Error) {
                        _uiState.value = ChatRoomUiState.Error("채팅방 입장에 실패했습니다.")
                    }
                    return@join
                }

                chatGrpcRepository.startStream(viewModelScope)
                startCollectIncoming()
            }
        }
    }




    /** 실시간 수신 collect 시작 (재시작 시 기존 잡 취소) */
    private fun startCollectIncoming() {
        incomingJob?.cancel()
        incomingJob = viewModelScope.launch {
            chatGrpcRepository.incoming.collect { proto ->
                val m = proto.toUiModel()
                addMessage(m)
            }
        }
    }

    /** gRPC 해제 (화면 나갈 때) */
    fun disconnectGrpc() {
        connectedRoomId = null
        incomingJob?.cancel()
        incomingJob = null
        chatGrpcRepository.disconnect()
    }

    /** gRPC로 메시지 전송 (+옵션: 로컬 즉시 반영) */
    @RequiresApi(Build.VERSION_CODES.O)
    fun sendGrpcMessage(
        roomId: Int,
        senderId: Long,
        senderName: String,
        receiverId: Long = 0L,
        text: String,
        echoLocally: Boolean = true
    ) {
        if (text.isBlank()) return

        val nowIso = ZonedDateTime.now().toString()
        val proto = ChatMessage.newBuilder()
            .setRoomId(roomId.toLong())
            .setSenderId(senderId)
            .setSenderName(senderName)
            .setReceiverId(receiverId)
            .setMessage(text)
            .setTimestamp(nowIso)
            .build()

        chatGrpcRepository.send(proto)

        if (echoLocally) {
            addMessage(proto.toUiModel())
        }
    }

    /**
     * 채팅방 메시지 초기 로드 (REST)
     */
    private var nextCursor: String? = null  // 가장 오래된 메시지의 timestamp
    private var pageIndex: Int = 0          // 서버가 page 기반이면 사용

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
                .onSuccess { res ->
                    currentMessages.addAll(res.content)
                    // 커서 방식
                    nextCursor = res.content.lastOrNull()?.timestamp
                    // 페이지 방식
                    pageIndex = 1
                    _uiState.value = ChatRoomUiState.Success(
                        messages = currentMessages.toList(),
                        hasNext = res.hasNext,
                        proposalId = res.proposalId,
                        planningId = res.planningId,
                        contractStatus = res.contractStatus
                    )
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
     * 다음 페이지 메시지 로드 (무한 스크롤, REST)
     */
    fun loadMoreMessages() {
        val cur = _uiState.value as? ChatRoomUiState.Success ?: return
        if (!cur.hasNext || _isLoadingMore.value) return
        val roomId = currentRoomId ?: return

        viewModelScope.launch {
            _isLoadingMore.value = true
            chatRepository.getRoomMessages(
                roomId = roomId,
                size = PAGE_SIZE,
                // 페이지 방식이면 pageIndex
            ).onSuccess { res ->
                currentMessages.addAll(res.content) // 더 예전 것 뒤에 추가
                nextCursor = res.content.lastOrNull()?.timestamp
                // 페이지 방식 사용 시: pageIndex++
                _uiState.value = cur.copy(
                    messages = currentMessages.toList(),
                    hasNext = res.hasNext,
                    proposalId = res.proposalId,
                    planningId = res.planningId,
                    contractStatus = res.contractStatus
                )
            }.also {
                _isLoadingMore.value = false
            }
        }
    }

    /**
     * 새 메시지 추가 (UI에 반영)
     * reverseLayout=true를 쓰므로 최신을 앞에 넣음
     */
    fun addMessage(message: ChatMessageContent) {
        val currentState = _uiState.value
        if (currentState is ChatRoomUiState.Success) {
            currentMessages.add(0, message)
            _uiState.value = currentState.copy(messages = currentMessages.toList())
            Log.d(TAG, "메시지 추가: ${message.message}")
        } else if (currentState is ChatRoomUiState.Loading) {
            // 초기 상태에서 수신될 수도 있으므로 리스트 초기화해서 반영
            currentMessages.add(0, message)
            _uiState.value = ChatRoomUiState.Success(
                messages = currentMessages.toList(),
                hasNext = false,
                proposalId = 0,
                planningId = 0,
                contractStatus = ""
            )
        }
    }

    fun completeContract(roomId: Int, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.completeContract(roomId)
                .onSuccess {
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

    fun refresh() {
        currentRoomId?.let { roomId ->
            currentMessages.clear()
            loadMessages(roomId)
        }
    }

    fun exitChatRoom(roomId: Int, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.exitChatRoom(roomId)
                .onSuccess {
                    onDone(true)
                }
                .onFailure { e ->
                    Log.w(TAG, "채팅방 나가기 실패: ${e.message}")
                    onDone(false)
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        disconnectGrpc()
    }
}

/** proto → 화면 모델 매핑 */
private fun ChatMessage.toUiModel() = ChatMessageContent(
    id = System.currentTimeMillis().toString(),
    roomId = roomId.toInt(),
    senderId = senderId.toInt(),
    senderName = senderName,
    message = message,
    timestamp = timestamp,
    read = true
)
