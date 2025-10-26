package com.crayon.wisl.repository

import com.crayon.wisl.data.response.ChatRoom

interface ChatRepository {
    suspend fun getChatRooms(): Result<List<ChatRoom>>

    suspend fun exitChatRoom(roomId: Int): Result<Unit>
}