package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.FundingApi
import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.FundingSupportRequest
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.crayon.wisl.data.response.FundingHistoryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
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
        val categoryParam = categories?.takeIf { it.isNotEmpty() }?.map { it.name }
        val titleParam = title?.takeIf { it.isNotBlank() }

        val res = api.getFundings(
            category = categoryParam,
            cursor = cursor,
            title = titleParam,
            size = size,
            sortType = sort
        )
        return FundingRepository.Page(
            items = res.content.fundings,   // ← DTO 구조에 맞게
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

    override suspend fun postComment(fundingId: Long, body: CommentRegisterRequest) =
        api.postComment(fundingId, body)

    override suspend fun updateComment(commentId: Long, newText: String) =
        api.updateComment(commentId, newText)

    override suspend fun deleteComment(commentId: Long) = api.deleteComment(commentId)

    override suspend fun checkCommentPassword(commentId: Long, password: String) =
        api.checkCommentPassword(
            commentId,
            com.crayon.wisl.data.request.PasswordCheckRequest(password)
        )

    override suspend fun getNotices(fundingId: Long) = api.getNotices(fundingId)

    override suspend fun supportFunding(fundingId: Long, req: FundingSupportRequest) =
        api.supportFunding(fundingId, req)

    override suspend fun cancelSupport(supportId: Long) = api.cancelSupport(supportId)

    override suspend fun getSupportHistory() = api.getSupportHistory()

    override suspend fun getContractedPlannings() = api.getContractedPlannings()

    companion object {
        private const val TAG = "FundingRepository"
    }

    override suspend fun getFundingHistory(): Result<List<FundingHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "펀딩 내역 조회 API 호출")
                val response = api.getFundingHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "펀딩 내역 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "펀딩 내역 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("펀딩 내역 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "펀딩 내역 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getSupportsHistory(): Result<List<com.crayon.wisl.data.response.MyFundingResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "펀딩 후원 내역 조회 API 호출")
                val response = api.getSupportsHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "펀딩 후원 내역 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "펀딩 후원 내역 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("펀딩 후원 내역 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "펀딩 후원 내역 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getLikedFundingHistory(): Result<List<com.crayon.wisl.data.response.LikedFundingResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "좋아요한 펀딩 목록 조회 API 호출")
                val response = api.getLikedFundingHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "좋아요한 펀딩 목록 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "좋아요한 펀딩 목록 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("좋아요한 펀딩 목록 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "좋아요한 펀딩 목록 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getFundingCommentHistory(): Result<List<com.crayon.wisl.data.response.FundingCommentHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "댓글단 펀딩 목록 조회 API 호출")
                val response = api.getFundingCommentHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "댓글단 펀딩 목록 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "댓글단 펀딩 목록 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("댓글단 펀딩 목록 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "댓글단 펀딩 목록 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }
}

