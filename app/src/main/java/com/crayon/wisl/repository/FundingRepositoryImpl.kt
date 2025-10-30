package com.crayon.wisl.repository

import com.crayon.wisl.api.FundingApi
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.FundingSupportRequest
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

class FundingRepositoryImpl @Inject constructor(
    private val api: FundingApi
) : FundingRepository {

    override suspend fun fetchPage(
        categories: Set<Category>?,
        cursor: String?,
        title: String?,
        size: Int,
        sort: SortType
    ): FundingRepository.Page {
        val res = api.getFundings(
            category = categories?.toList(),
            cursor = cursor,
            title = title,
            size = size,
            sortType = sort
        )
        return FundingRepository.Page(
            items = res.content.fundings,
            nextCursor = res.nextCursor,
            hasNext = res.hasNext
        )
    }

    override suspend fun fetchDetail(id: Long): FundingDetailResponse = api.getFundingDetail(id)

    override suspend fun registerFunding(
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
    ): FundingRegisterResponse = api.registerFunding(
        title = title,
        content = content,
        category = category,
        thumbnail = thumbnail,
        targetAmount = targetAmount,
        fundingFile = fundingFile,
        fundingStartDate = fundingStartDate,
        fundingEndDate = fundingEndDate,
        paymentDate = paymentDate,
        deliveryDate = deliveryDate,
        plannerId = plannerId,
        planningId = planningId
    )

    override suspend fun toggleLike(fundingId: Long) = api.toggleLike(fundingId)

    override suspend fun getComments(fundingId: Long) = api.getComments(fundingId)

    override suspend fun postComment(fundingId: Long, body: CommentRegisterRequest) = api.postComment(fundingId, body)

    override suspend fun updateComment(commentId: Long, newText: String) = api.updateComment(commentId, newText)

    override suspend fun deleteComment(commentId: Long) = api.deleteComment(commentId)

    override suspend fun checkCommentPassword(commentId: Long, password: String) =
        api.checkCommentPassword(commentId, com.crayon.wisl.data.request.PasswordCheckRequest(password))

    override suspend fun getNotices(fundingId: Long) = api.getNotices(fundingId)

    override suspend fun supportFunding(fundingId: Long, req: FundingSupportRequest) = api.supportFunding(fundingId, req)

    override suspend fun cancelSupport(supportId: Long) = api.cancelSupport(supportId)

    override suspend fun getSupportHistory() = api.getSupportHistory()

    override suspend fun getContractedPlannings() = api.getContractedPlannings()

    override suspend fun getUploadedFundingHistory() = api.getUploadedFundingHistory()
}

