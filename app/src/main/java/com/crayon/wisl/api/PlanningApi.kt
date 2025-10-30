package com.crayon.wisl.api

import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.PasswordCheckRequest
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.data.response.SliceResponsePlanningsScrollResponse
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface PlanningApi {
    @GET("/plannings/plannings")
    suspend fun getPlannings(
        @Query("category") category: List<String>? = null,
        @Query("status") status: List<String>? = null,
        @Query("cursor") cursor: String? = null,
        @Query("title") title: String? = null,
        @Query("size") size: Int = 10,
        @Query("sortType") sortType: SortType = SortType.LATEST
    ): SliceResponsePlanningsScrollResponse

    @GET("/plannings/plannings/{planningId}")
    suspend fun getPlanningDetail(
        @Path("planningId") id: Long
    ): PlanningDetailResponse

    // com/crayon/wisl/api/PlanningApi.kt
    @Multipart
    @POST("/plannings/plannings")
    suspend fun registerPlanning(
        @Part("title") title: RequestBody,
        @Part("content") content: RequestBody,
        @Part("category") category: RequestBody, // enum 문자열
        @Part pdf: MultipartBody.Part
    ): PlanningRegisterResponse

    // ---- 추가: 좋아요 토글 ----
    @POST("/plannings/plannings/{planningId}/likes")
    suspend fun toggleLike(@Path("planningId") id: Long): LikeResponse

    // ---- 추가: 댓글 ----
    @GET("/plannings/plannings/{planningId}/comments")
    suspend fun getComments(@Path("planningId") id: Long): List<CommentRegisterResponse>

    @POST("/plannings/plannings/{planningId}/comment")
    suspend fun postComment(
        @Path("planningId") id: Long,
        @Body body: CommentRegisterRequest
    ): CommentRegisterResponse

    @PATCH("/plannings/plannings/comments/{commentId}")
    suspend fun updateComment(
        @Path("commentId") commentId: Long,
        @Body newText: String
    ): CommentUpdateResponse

    @DELETE("/plannings/plannings/comments/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: Long): retrofit2.Response<Unit>

    @POST("/plannings/plannings/comments/{commentId}")
    suspend fun checkCommentPassword(
        @Path("commentId") commentId: Long,
        @Body body: PasswordCheckRequest
    ): Boolean

    // ---- 추가: 제안서 (기획안 하위) ----
    @GET("/plannings/plannings/{planningId}/proposals")
    suspend fun getProposalsByPlanning(@Path("planningId") planningId: Long): List<ProposalRegisterResponse>

    @Multipart
    @POST("/plannings/plannings/{planningId}/proposals")
    suspend fun registerProposal(
        @Path("planningId") planningId: Long,
        @Part("title") title: RequestBody,
        @Part pdf: MultipartBody.Part
    ): ProposalRegisterResponse

    // ---- 추가: 기획안 수정/삭제/상태 ----
    @Multipart @PUT("/plannings/plannings/{planningId}")
    suspend fun updatePlanning(
        @Path("planningId") planningId: Long,
        @Part("title") title: RequestBody,
        @Part("content") content: RequestBody,
        @Part("category") category: RequestBody,
        @Part pdf: MultipartBody.Part? = null // 파일 변경 없으면 null
    ): PlanningRegisterResponse

    @DELETE("/plannings/plannings/{planningId}")
    suspend fun deletePlanning(@Path("planningId") planningId: Long)

    @PATCH("/plannings/plannings/{planningId}")
    suspend fun markPlanningMatched(@Path("planningId") planningId: Long)

    @GET("/plannings/plannings/comments/history")
    suspend fun getPlanningCommentHistory(): List<PlanningCommentHistoryResponse>
}

enum class SortType { LATEST, POPULAR }