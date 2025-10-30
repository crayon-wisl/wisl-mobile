package com.crayon.wisl.repository

import com.crayon.wisl.data.response.FundingCommentHistoryResponse
import com.crayon.wisl.data.response.FundingHistoryResponse
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.FundingSupportRequest
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.crayon.wisl.data.response.LikedFundingResponse
import com.crayon.wisl.data.response.MyFundingResponse

interface FundingRepository {
    data class Page(
        val items: List<FundingsResponse>,
        val nextCursor: String?,
        val hasNext: Boolean
    )

    suspend fun fetchPage(
        categories: Set<Category>?,
        cursor: String?,
        title: String?,
        size: Int,
        sort: SortType
    ): FundingRepository.Page

    suspend fun fetchDetail(id: Long): FundingDetailResponse

    suspend fun registerFunding(
        title: RequestBody,
        content: RequestBody,
        category: RequestBody,
        thumbnail: MultipartBody.Part,
        targetAmount: RequestBody,
        fundingFile: MultipartBody.Part,
        fundingStartDate: RequestBody,
        fundingEndDate: RequestBody,
        paymentDate: RequestBody,
        deliveryDate: RequestBody,
        plannerId: RequestBody,
        planningId: RequestBody
    ): FundingRegisterResponse

    suspend fun toggleLike(fundingId: Long): FundingLikeResponse
    suspend fun getComments(fundingId: Long): List<CommentRegisterResponse>
    suspend fun postComment(fundingId: Long, body: CommentRegisterRequest): CommentRegisterResponse
    suspend fun updateComment(commentId: Long, newText: String): CommentUpdateResponse
    suspend fun deleteComment(commentId: Long)
    suspend fun checkCommentPassword(commentId: Long, password: String): Boolean

    suspend fun getNotices(fundingId: Long): List<FundingNoticeResponse>
    suspend fun supportFunding(fundingId: Long, req: FundingSupportRequest): FundingSupportResponse
    suspend fun cancelSupport(supportId: Long)
    suspend fun getSupportHistory(): List<UserSupportHistoryResponse>
    suspend fun getContractedPlannings(): List<FundingPlanningResponse>
    suspend fun getFundingHistory(): Result<List<FundingHistoryResponse>>
    suspend fun getSupportsHistory(): Result<List<MyFundingResponse>>
    suspend fun getLikedFundingHistory(): Result<List<LikedFundingResponse>>
    suspend fun getFundingCommentHistory(): Result<List<FundingCommentHistoryResponse>>
}

