package com.crayon.wisl.repository

import com.crayon.wisl.data.response.ChatMessageResponse
import com.crayon.wisl.data.response.ChatRoom

interface ChatRepository {
    suspend fun getChatRooms(): Result<List<ChatRoom>>

    suspend fun exitChatRoom(roomId: Int): Result<Unit>

    suspend fun getRoomMessages(roomId: Int, size: Int = 20): Result<ChatMessageResponse>

    suspend fun markRoomAsRead(roomId: Int): Result<Unit>

    suspend fun completeContract(roomId: Int): Result<Unit>
}