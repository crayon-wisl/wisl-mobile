package com.crayon.wisl.repository

import com.crayon.wisl.data.response.FundingHistoryResponse

interface FundingRepository {
    suspend fun getFundingHistory(): Result<List<FundingHistoryResponse>>
}
