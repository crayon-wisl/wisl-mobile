package com.crayon.wisl.api

import com.crayon.wisl.data.response.ChatMessageResponse
import com.crayon.wisl.data.response.ChatRoom
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {

    @GET("/chat-rooms")
    suspend fun getChatRooms(): List<ChatRoom>

    @DELETE("/chat-rooms/{roomId}")
    suspend fun exitChatRoom(@Path("roomId") roomId: Int)

    @GET("/chat-rooms/{roomId}")
    suspend fun getRoomMessages(
        @Path("roomId") roomId: Int,
        @Query("size") size: Int = 20
    ): ChatMessageResponse
}