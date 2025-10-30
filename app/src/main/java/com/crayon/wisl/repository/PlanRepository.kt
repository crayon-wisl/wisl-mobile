package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.data.response.PlanningCommentHistoryResponse
import com.crayon.wisl.data.response.PlanningsResponse

interface PlanRepository {
    suspend fun getPlanHistory(): Result<List<PlanListResponse>>

    suspend fun getLikedPlanHistory(): Result<List<PlanLikeResponse>>

    suspend fun getAllPlannings(): Result<PlanningsResponse>

    suspend fun getPlanningCommentHistory(): Result<List<PlanningCommentHistoryResponse>>
}