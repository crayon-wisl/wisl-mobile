package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse

interface PlanRepository {
    suspend fun getPlanHistory(): Result<List<PlanListResponse>>

    suspend fun getLikedPlanHistory(): Result<List<PlanLikeResponse>>
}