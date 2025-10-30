package com.crayon.wisl.data.request

import com.crayon.wisl.data.response.UserFundingItemResponse
import kotlinx.serialization.Serializable

@Serializable
data class FundingRewardSupportItem(
    val rewardId: Long,
    val quantity: Int
)

@Serializable
data class FundingSupportRequest(
    val rewards: List<FundingRewardSupportItem>,
    val receiver: String,
    val address: String,
    val phone: String
)

