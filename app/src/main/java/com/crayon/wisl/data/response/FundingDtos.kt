package com.crayon.wisl.data.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FundingsResponse(
    val id: Long,
    val title: String,
    val category: Category,
    val createdAt: String,
    val supporterCount: Int,
    val fundingOwner: String? = null,
    val thumbnail: String
)

@Serializable
data class FundingsScrollResponse(
    val fundings: List<FundingsResponse>
)

@Serializable
data class SliceResponseFundingsScrollResponse(
    val content: FundingsScrollResponse,
    val hasNext: Boolean,
    val nextCursor: String? = null
)

@Serializable
data class FundingOwnerListResponse(
    val id: Long,
    val name: String,
    val description: String,
    val image: String
)

@Serializable
enum class FundingState {
    @SerialName("BEFORE_STARTING") BEFORE_STARTING,
    @SerialName("IN_PROGRESS") IN_PROGRESS,
    @SerialName("FAILED") FAILED,
    @SerialName("SUCCEEDED") SUCCEEDED
}

@Serializable
data class FundingDetailResponse(
    val id: Long,
    val title: String,
    val content: String,
    val fundingFile: String? = null,
    val category: Category,
    val status: FundingState,
    val createdAt: String,
    val thumbnailImage: String? = null,
    val targetAmount: Long,
    val curAmount: Long,
    val targetPercent: Int,
    val fundingStartDate: String,
    val fundingEndDate: String,
    val paymentDate: String,
    val deliveryDate: String,
    val fundingOwner: FundingOwnerListResponse,
    val likeCount: Int,
    val userLiked: Boolean
)

@Serializable
data class FundingLikeResponse(
    val fundingId: Long,
    val liked: Boolean,
    val likeCount: Int
)

@Serializable
data class FundingRewardRegisterResponse(
    val id: Long,
    val amount: Int,
    val title: String,
    val description: String? = null
)

@Serializable
data class FundingRegisterResponse(
    val id: Long,
    val title: String,
    val content: String,
    val category: Category,
    val thumbnail: String,
    val targetAmount: Long,
    val fundingFile: String,
    val fundingStartDate: String,
    val fundingEndDate: String,
    val paymentDate: String,
    val deliveryDate: String,
    val rewards: List<FundingRewardRegisterResponse>,
    val plannerId: Long,
    val planningId: Long,
    val companyId: Long,
    val curAmount: Long,
    val createdAt: String,
    val likeCount: Int,
    val supporterCount: Int
)

@Serializable
data class FundingNoticeResponse(
    val id: Long,
    val title: String,
    val content: String,
    val pdfUrl: String? = null,
    val createdAt: String
)

@Serializable
data class FundingSupportResponse(
    val supportId: Long,
    val fundingId: Long,
    val orderNum: String,
    val totalAmount: Long,
    val supportedAt: String,
    val items: List<UserFundingItemResponse>,
    val receiver: String,
    val address: String,
    val phone: String
)

@Serializable
data class UserFundingResponse(
    val id: Long,
    val title: String,
    val category: Category,
    val supportCount: Int,
    val curAmount: Long,
    val targetPercent: Int,
    val createdAt: String,
    val thumbnailImage: String
)

@Serializable
data class FundingPlanningResponse(
    val planningId: Long,
    val planningTitle: String,
    val planner: String,
    val status: FundingPlanningStatus,
    val plannerId: Long
)

@Serializable
enum class FundingPlanningStatus {
    @SerialName("AVAILABLE") AVAILABLE,
    @SerialName("REGISTERED") REGISTERED
}

@Serializable
data class UserFundingItemResponse(
    val itemId: Long,
    val title: String,
    val content: String? = null,
    val amount: Int
)

@Serializable
data class UserSupportHistoryResponse(
    val supportId: Long,
    val fundingId: Long,
    val category: Category,
    val image: String? = null,
    val title: String,
    val items: List<UserFundingItemResponse>,
    val totalAmount: Int,
    val supportedAt: String,
    val fundingStatus: FundingState,
    val deliveryDate: String? = null
)

