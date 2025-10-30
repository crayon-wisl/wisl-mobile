package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class ImageUploadResponse(
    @SerializedName("data")
    val data: ImageUploadData
)

data class ImageUploadData(
    @SerializedName("imageUrls")
    val imageUrls: List<String>
)