package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class MyFundingResponse(
    @SerializedName("supportId")
    val supportId: Long,

    @SerializedName("fundingId")
    val fundingId: Long,

    @SerializedName("category")
    val category: String,  // "DIGITAL_IT", "FASHION" 등

    @SerializedName("image")
    val image: String?,

    @SerializedName("title")
    val title: String,

    @SerializedName("items")
    val items: List<FundingItemDetail>,

    @SerializedName("totalAmount")
    val totalAmount: Int,

    @SerializedName("supportedAt")
    val supportedAt: String,  // "2025-10-29T11:38:36.700Z"

    @SerializedName("fundingStatus")
    val fundingStatus: String,  // "BEFORE_STARTING", "ONGOING", "SUCCESS", "FAILED"

    @SerializedName("deliveryDate")
    val deliveryDate: String?  // "2025-10-29"
)

data class FundingItemDetail(
    @SerializedName("itemId")
    val itemId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("amount")
    val amount: Int
)

enum class FundingStatus {
    @SerializedName("BEFORE_STARTING")
    BEFORE_STARTING,

    @SerializedName("ONGOING")
    ONGOING,

    @SerializedName("SUCCESS")
    SUCCESS,

    @SerializedName("FAILED")
    FAILED
}