package com.crayon.wisl.repository

import com.crayon.wisl.data.response.ProposalHistoryResponse

interface ProposalRepository {
    suspend fun getProposalsHistory(): Result<List<ProposalHistoryResponse>>
}