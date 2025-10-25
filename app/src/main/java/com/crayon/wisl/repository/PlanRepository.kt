package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PlanListResponse

interface PlanRepository {
    suspend fun getPlanHistory(): Result<List<PlanListResponse>>
}