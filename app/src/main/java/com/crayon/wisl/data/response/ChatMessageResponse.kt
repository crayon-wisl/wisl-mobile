package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class ChatMessageResponse(
    @SerializedName("content")
    val content: List<ChatMessageContent>,

    @SerializedName("hasNext")
    val hasNext: Boolean,

    @SerializedName("numberOfElements")
    val numberOfElements: Int,

    @SerializedName("proposalId")
    val proposalId: Int,

    @SerializedName("planningId")
    val planningId: Int,

    @SerializedName("contractStatus")
    val contractStatus: String // "BEFORE_CONTRACT" 등
)

data class ChatMessageContent(
    @SerializedName("id")
    val id: String,

    @SerializedName("roomId")
    val roomId: Int,

    @SerializedName("senderId")
    val senderId: Int,

    @SerializedName("senderName")
    val senderName: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("timestamp")
    val timestamp: String, // "2025-10-26T12:48:39.437Z"

    @SerializedName("read")
    val read: Boolean
)