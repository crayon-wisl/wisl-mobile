package com.crayon.wisl.data.request

import com.google.gson.annotations.SerializedName

data class CommentRegisterRequest(
    @SerializedName("comment") val comment: String,
    @SerializedName("createdAt") val createdAt: String,     // ISO8601
    @SerializedName("password") val password: String?,
    @SerializedName("parentId") val parentId: Long?
)