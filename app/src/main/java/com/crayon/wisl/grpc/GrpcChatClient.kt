package com.crayon.wisl.grpc

import com.crayon.wisl.BuildConfig
import io.grpc.ManagedChannel
import io.grpc.okhttp.OkHttpChannelBuilder
import io.grpc.stub.StreamObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.ssafy.chattingservice.grpc.ChatMessage
import org.ssafy.chattingservice.grpc.ChatServiceGrpc
import org.ssafy.chattingservice.grpc.JoinRoomRequest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GrpcChatClient @Inject constructor() {

    private var channel: ManagedChannel? = null
    private var asyncStub: ChatServiceGrpc.ChatServiceStub? = null

    private val _incoming = MutableSharedFlow<ChatMessage>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incoming: SharedFlow<ChatMessage> = _incoming

    private var requestObserver: StreamObserver<ChatMessage>? = null

    fun connect() {
        if (channel != null) return

        val builder = OkHttpChannelBuilder
            .forAddress(BuildConfig.CHAT_GRPC_HOST, BuildConfig.CHAT_GRPC_PORT)
            .idleTimeout(30, TimeUnit.SECONDS)

        if (BuildConfig.CHAT_GRPC_TLS) builder.useTransportSecurity() else builder.usePlaintext()

        channel = builder.build()

        // ❌ 인터셉터 제거, 그냥 newStub만 사용
        asyncStub = ChatServiceGrpc.newStub(channel)
    }

    fun disconnect() {
        try { requestObserver?.onCompleted() } catch (_: Throwable) {}
        requestObserver = null
        channel?.shutdownNow()
        channel = null
        asyncStub = null
    }

    fun joinRoom(roomId: Long, userId: Long, userName: String, onResult: (Boolean) -> Unit) {
        val stub = asyncStub ?: return onResult(false)

        val req = JoinRoomRequest.newBuilder()
            .setRoomId(roomId)
            .setUserId(userId)
            .setUserName(userName)
            .build()

        stub.joinRoom(req, object : StreamObserver<org.ssafy.chattingservice.grpc.JoinRoomResponse> {
            override fun onNext(value: org.ssafy.chattingservice.grpc.JoinRoomResponse) {
                onResult(true)
            }
            override fun onError(t: Throwable) { onResult(false) }
            override fun onCompleted() {}
        })
    }

    fun startChatStream(scope: CoroutineScope) {
        val stub = asyncStub ?: return
        val responseObserver = object : StreamObserver<ChatMessage> {
            override fun onNext(value: ChatMessage) {
                scope.launch(Dispatchers.Default) { _incoming.emit(value) }
            }
            override fun onError(t: Throwable) { /* 필요 시 재연결 로직 */ }
            override fun onCompleted() {}
        }
        requestObserver = stub.chatStream(responseObserver)
    }

    fun send(message: ChatMessage) {
        requestObserver?.onNext(message)
    }
}
