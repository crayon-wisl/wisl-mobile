package com.crayon.wisl.api

import com.crayon.wisl.data.response.FundingCommentHistoryResponse
import com.crayon.wisl.data.response.FundingHistoryResponse
import com.crayon.wisl.data.response.LikedFundingResponse
import com.crayon.wisl.data.response.MyFundingResponse
import retrofit2.Response
import retrofit2.http.GET

interface FundingApi {
    @GET("/fundings/fundings/history")
    suspend fun getFundingHistory(): Response<List<FundingHistoryResponse>>

    @GET("/fundings/fundings/supports/history")
    suspend fun getSupportsHistory(): Response<List<MyFundingResponse>>

    @GET("/fundings/fundings/likes/history")
    suspend fun getLikedFundingHistory(): Response<List<LikedFundingResponse>>

    @GET("/fundings/fundings/comments/history")
    suspend fun getFundingCommentHistory(): Response<List<FundingCommentHistoryResponse>>
}
