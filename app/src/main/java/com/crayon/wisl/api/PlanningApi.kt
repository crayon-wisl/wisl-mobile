package com.crayon.wisl.api

import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.data.response.SliceResponsePlanningsScrollResponse
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface PlanningApi {
    @GET("/plannings")
    suspend fun getPlannings(
        @Query("category") category: List<Category>? = null,
        @Query("status") status: List<PlanningStatus>? = null,
        @Query("cursor") cursor: String? = null,
        @Query("title") title: String? = null,
        @Query("size") size: Int = 10,
        @Query("sortType") sortType: SortType = SortType.LATEST
    ): SliceResponsePlanningsScrollResponse

    @GET("/plannings/{planningId}")
    suspend fun getPlanningDetail(
        @Path("planningId") id: Long
    ): PlanningDetailResponse

    // com/crayon/wisl/api/PlanningApi.kt
    @Multipart
    @POST("/plannings")
    suspend fun registerPlanning(
        @Part("title") title: RequestBody,
        @Part("content") content: RequestBody,
        @Part("category") category: RequestBody, // enum 문자열
        @Part pdf: MultipartBody.Part
    ): PlanningRegisterResponse

}

enum class SortType { LATEST, POPULAR }