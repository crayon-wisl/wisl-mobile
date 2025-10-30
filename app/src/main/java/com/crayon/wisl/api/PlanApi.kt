package com.crayon.wisl.api

import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.data.response.PlanningCommentHistoryResponse
import com.crayon.wisl.data.response.PlanningsResponse
import retrofit2.Response
import retrofit2.http.GET

interface PlanApi {
    @GET("/plannings/plannings/history")
    suspend fun getPlanHistory(): Response<List<PlanListResponse>>

    @GET("/plannings/plannings/likes/history")
    suspend fun getLikedPlanHistory(): Response<List<PlanLikeResponse>>

    @GET("/plannings/plannings")
    suspend fun getAllPlannings(): Response<PlanningsResponse>

    @GET("/plannings/plannings/comments/history")
    suspend fun getPlanningCommentHistory(): Response<List<PlanningCommentHistoryResponse>>
}