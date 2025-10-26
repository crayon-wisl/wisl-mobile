package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class ChatRoom(
    @SerializedName("roomId")
    val roomId: Int,

    @SerializedName("otherUserId")
    val otherUserId: Int,

    @SerializedName("lastMessageDate")
    val lastMessageDate: String, // ISO 8601 format: "2025-10-26T12:17:50.168Z"

    @SerializedName("lastMessage")
    val lastMessage: String,

    @SerializedName("unreadMessagesCount")
    val unreadMessagesCount: Int
)

data class ChatRoomsResponse(
    val chatRooms: List<ChatRoom>
)