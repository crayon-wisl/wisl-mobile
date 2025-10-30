package com.crayon.wisl.repository

import com.crayon.wisl.data.response.FundingCommentHistoryResponse
import com.crayon.wisl.data.response.FundingHistoryResponse
import com.crayon.wisl.data.response.LikedFundingResponse
import com.crayon.wisl.data.response.MyFundingResponse

interface FundingRepository {
    suspend fun getFundingHistory(): Result<List<FundingHistoryResponse>>
    suspend fun getSupportsHistory(): Result<List<MyFundingResponse>>
    suspend fun getLikedFundingHistory(): Result<List<LikedFundingResponse>>
    suspend fun getFundingCommentHistory(): Result<List<FundingCommentHistoryResponse>>
}
