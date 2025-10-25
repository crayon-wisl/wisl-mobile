package com.crayon.wisl.api

import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse
import retrofit2.Response
import retrofit2.http.GET

interface PlanApi {
    @GET("/plannings/history")
    suspend fun getPlanHistory(): Response<List<PlanListResponse>>

    @GET("/plannings/likes/history")
    suspend fun getLikedPlanHistory(): Response<List<PlanLikeResponse>>
}