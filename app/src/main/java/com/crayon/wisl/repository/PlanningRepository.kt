package com.crayon.wisl.repository

import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.CommentRegisterResponse
import com.crayon.wisl.data.response.CommentUpdateResponse
import com.crayon.wisl.data.response.LikeResponse
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.PlanningRegisterResponse
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.data.response.ProposalRegisterResponse
import com.crayon.wisl.repository.PlanningRepositoryImpl.Page
import okhttp3.MultipartBody

interface PlanningRepository {
    suspend fun fetchPage(
        categories: Set<Category>?,
        statuses: Set<PlanningStatus>?,
        cursor: String?,
        title: String?,
        size: Int,
        sort: SortType
    ): Page

    suspend fun fetchDetail(id: Long): PlanningDetailResponse

    suspend fun registerPlanning(
        title: String,
        content: String,
        category: Category,
        pdf: MultipartBody.Part
    ): PlanningRegisterResponse

    // NEW
    suspend fun toggleLike(planningId: Long): LikeResponse
    suspend fun getComments(planningId: Long): List<CommentRegisterResponse>
    suspend fun postComment(planningId: Long, body: CommentRegisterRequest): CommentRegisterResponse
    suspend fun updateComment(commentId: Long, newText: String): CommentUpdateResponse
    suspend fun deleteComment(commentId: Long)
    suspend fun checkCommentPassword(commentId: Long, password: String): Boolean

    suspend fun getProposals(planningId: Long): List<ProposalRegisterResponse>
    suspend fun registerProposal(planningId: Long, title: String, pdf: MultipartBody.Part): ProposalRegisterResponse

    suspend fun updatePlanning(planningId: Long, title: String, content: String, category: Category, pdf: MultipartBody.Part?): PlanningRegisterResponse
    suspend fun deletePlanning(planningId: Long)
    suspend fun markMatched(planningId: Long)

    suspend fun getPlanningCommentHistory(): List<com.crayon.wisl.data.response.PlanningCommentHistoryResponse>

}