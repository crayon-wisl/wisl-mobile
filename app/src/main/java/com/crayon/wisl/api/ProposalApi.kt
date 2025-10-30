package com.crayon.wisl.api

import com.crayon.wisl.data.response.ProposalHistoryResponse
import retrofit2.Response
import retrofit2.http.GET

interface ProposalApi {
    @GET("/plannings/proposals/history")
    suspend fun getProposalsHistory(): Response<List<ProposalHistoryResponse>>
}