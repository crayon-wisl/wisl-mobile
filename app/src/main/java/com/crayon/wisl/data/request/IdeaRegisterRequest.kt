package com.crayon.wisl.data.request

import com.google.gson.annotations.SerializedName

data class IdeaRegisterRequest(
    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("category")
    val category: String
    // ✅ imageUrls 필드 제거 (이미지는 별도 파트로 전송)
)