package com.crayon.wisl.repository

import com.crayon.wisl.data.response.ProposalDetailResponse
import com.crayon.wisl.data.response.ProposalHistoryResponse
import com.crayon.wisl.data.response.ProposalRegisterResponse
import okhttp3.MultipartBody

interface ProposalRepository {
    suspend fun getProposalsHistory(): Result<List<ProposalHistoryResponse>>

    suspend fun getProposal(id: Long): Result<ProposalDetailResponse>
    suspend fun updateProposal(id: Long, title: String, pdf: MultipartBody.Part?): Result<ProposalDetailResponse>
    suspend fun acceptProposal(id: Long): Result<ProposalRegisterResponse>
    suspend fun rejectProposal(id: Long): Result<ProposalRegisterResponse>
    suspend fun deleteProposal(id: Long): Result<Unit>
}