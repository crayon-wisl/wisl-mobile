package com.crayon.wisl.repository

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.crayon.wisl.grpc.GrpcChatClient
import io.grpc.stub.StreamObserver
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import org.ssafy.chattingservice.grpc.ChatMessage as GrpcChatMessage
import org.ssafy.chattingservice.grpc.ChatServiceGrpc
import org.ssafy.chattingservice.grpc.JoinRoomRequest
import org.ssafy.chattingservice.grpc.ReceiveMessageResponse
import org.ssafy.chattingservice.grpc.SendMessageRequest
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ChatGrpcRepository"

sealed class GrpcConnectionStatus {
    data object DISCONNECTED : GrpcConnectionStatus()
    data object CONNECTING : GrpcConnectionStatus()
    data object CONNECTED : GrpcConnectionStatus()
    data class ERROR(val message: String) : GrpcConnectionStatus()
}

@Singleton
class ChatGrpcRepository @Inject constructor(
    private val grpcChatClient: GrpcChatClient
) {
    /** GrpcChatClient에서 인증 토큰이 포함된 스텁 생성 */
    private fun getChatStub(): ChatServiceGrpc.ChatServiceStub {
        return grpcChatClient.newChatStub()
    }

    private var requestObserver: StreamObserver<GrpcChatMessage>? = null

    // ViewModel이 collect 하는 스트림 (proto 그대로)
    private val _incoming = MutableSharedFlow<GrpcChatMessage>(
        replay = 0, extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incoming: SharedFlow<GrpcChatMessage> = _incoming

    private val _connectionStatus =
        MutableLiveData<GrpcConnectionStatus>(GrpcConnectionStatus.DISCONNECTED)
    val connectionStatus: LiveData<GrpcConnectionStatus> = _connectionStatus

    private var currentRoomId: Long = 0
    private var currentUserId: Long = 0
    private var currentUserName: String = ""

    fun connect() {
        _connectionStatus.postValue(GrpcConnectionStatus.CONNECTED)
    }

    /** ViewModel에서 기대하는 시그니처로 제공 */
    fun join(
        roomId: Long,
        userId: Long?,
        userName: String?,
        onJoined: (Boolean) -> Unit
    ) {
        _connectionStatus.postValue(GrpcConnectionStatus.CONNECTING)

        currentRoomId = roomId
        currentUserId = userId ?: 0L
        currentUserName = userName ?: ""

        // (옵션) 서버가 JoinRoom 요구 시 호출
        getChatStub().joinRoom(
            JoinRoomRequest.newBuilder()
                .setRoomId(roomId)
                .setUserId(currentUserId)
                .setUserName(currentUserName)
                .build(),
            object : StreamObserver<org.ssafy.chattingservice.grpc.JoinRoomResponse> {
                override fun onNext(value: org.ssafy.chattingservice.grpc.JoinRoomResponse) {
                    Log.d(TAG, "JoinRoom OK")
                    startBidiStream()
                    onJoined(true)
                }
                override fun onError(t: Throwable) {
                    Log.e(TAG, "JoinRoom error", t)
                    _connectionStatus.postValue(GrpcConnectionStatus.ERROR(t.message ?: "join error"))
                    onJoined(false)
                }
                override fun onCompleted() {}
            }
        )
    }

    /** ViewModel이 호출하지만 여기서는 스트림 이미 열었으니 NO-OP로 둬도 됨 */
    fun startStream(@Suppress("UNUSED_PARAMETER") scope: kotlinx.coroutines.CoroutineScope) {
        // no-op (startBidiStream에서 이미 연다)
    }

    /** proto 그대로 전송 (스트림 우선, 없으면 단건 API 폴백) */
    fun send(proto: GrpcChatMessage) {
        try {
            requestObserver?.onNext(proto) ?: run {
                // 스트림이 없으면 단건 API로 폴백
                getChatStub().sendMessage(
                    SendMessageRequest.newBuilder().setMessage(proto).build(),
                    object : StreamObserver<ReceiveMessageResponse> {
                        override fun onNext(value: ReceiveMessageResponse) {}
                        override fun onError(t: Throwable) {
                            Log.e(TAG, "sendMessage unary failed", t)
                            _connectionStatus.postValue(GrpcConnectionStatus.ERROR("메시지 전송 실패"))
                        }
                        override fun onCompleted() {}
                    }
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "send failed", e)
            _connectionStatus.postValue(GrpcConnectionStatus.ERROR("메시지 전송 실패"))
        }
    }

    fun disconnect() {
        try { requestObserver?.onCompleted() } catch (_: Exception) {}
        requestObserver = null
        _connectionStatus.postValue(GrpcConnectionStatus.DISCONNECTED)
    }

    /** 실제 양방향 스트리밍 오픈 */
    private fun startBidiStream() {
        val responseObserver = object : StreamObserver<GrpcChatMessage> {
            override fun onNext(value: GrpcChatMessage) {
                if (value.roomId != currentRoomId) return
                // 콜백 스레드 -> 메인 핸들러 통해 Flow emit (emit은 코루틴 필요, tryEmit 사용)
                Handler(Looper.getMainLooper()).post {
                    _incoming.tryEmit(value)
                }
            }

            override fun onError(t: Throwable) {
                Log.e(TAG, "stream error", t)
                _connectionStatus.postValue(GrpcConnectionStatus.ERROR(t.message ?: "stream error"))
                // 간단 재시도는 ViewModel 쪽에서 재호출 or 여기서 구현해도 됨
            }

            override fun onCompleted() {
                Log.d(TAG, "stream completed")
                _connectionStatus.postValue(GrpcConnectionStatus.DISCONNECTED)
            }
        }

        requestObserver = getChatStub().chatStream(responseObserver)
        _connectionStatus.postValue(GrpcConnectionStatus.CONNECTED)
    }
}
