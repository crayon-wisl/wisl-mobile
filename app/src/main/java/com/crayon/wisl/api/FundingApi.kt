package com.crayon.wisl.api

import com.crayon.wisl.data.response.FundingHistoryResponse
import retrofit2.Response
import retrofit2.http.GET

interface FundingApi {
    @GET("/fundings/fundings/history")
    suspend fun getFundingHistory(): Response<List<FundingHistoryResponse>>
}
