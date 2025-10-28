package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class IdeaRegisterResponse(
    @SerializedName("ideaId") val ideaId: Int
)