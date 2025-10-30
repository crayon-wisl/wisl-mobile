package com.crayon.wisl.data.request

import com.google.gson.annotations.SerializedName

data class SignatureRequest(
    @SerializedName("signatureImage")
    val signatureImage: String
)