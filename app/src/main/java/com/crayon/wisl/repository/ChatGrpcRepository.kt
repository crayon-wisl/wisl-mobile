package com.crayon.wisl.repository

import com.crayon.wisl.grpc.GrpcChatClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharedFlow
import org.ssafy.chattingservice.grpc.ChatMessage
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatGrpcRepository @Inject constructor(
    private val client: GrpcChatClient
) {
    val incoming: SharedFlow<ChatMessage> get() = client.incoming

    fun connect() = client.connect()
    fun disconnect() = client.disconnect()
    fun join(roomId: Long, userId: Long, userName: String, onResult: (Boolean) -> Unit) =
        client.joinRoom(roomId, userId, userName, onResult)

    fun startStream(scope: CoroutineScope) = client.startChatStream(scope)
    fun send(msg: ChatMessage) = client.send(msg)
}
