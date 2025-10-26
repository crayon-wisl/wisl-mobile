package com.crayon.wisl.api

import com.crayon.wisl.data.response.ChatRoom
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface ChatApi {

    @GET("/chat-rooms")
    suspend fun getChatRooms(): List<ChatRoom>

    @DELETE("/chat-rooms/{roomId}")
    suspend fun exitChatRoom(@Path("roomId") roomId: Int)
}