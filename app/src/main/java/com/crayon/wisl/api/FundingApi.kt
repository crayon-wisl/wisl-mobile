package com.crayon.wisl.api

import com.crayon.wisl.data.response.FundingCommentHistoryResponse
import com.crayon.wisl.data.response.FundingHistoryResponse
import com.crayon.wisl.data.response.LikedFundingResponse
import com.crayon.wisl.data.response.MyFundingResponse
import retrofit2.Response
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.PasswordCheckRequest
import com.crayon.wisl.data.request.FundingSupportRequest
import com.crayon.wisl.data.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface FundingApi {
    // List fundings with filters
    @GET("/fundings/fundings")
    suspend fun getFundings(
        @Query("category") category: List<Category>? = null,
        @Query("cursor") cursor: String? = null,
        @Query("title") title: String? = null,
        @Query("size") size: Int = 10,
        @Query("sortType") sortType: SortType = SortType.LATEST
    ): SliceResponseFundingsScrollResponse

    // Funding detail
    @GET("/fundings/fundings/{fundingId}")
    suspend fun getFundingDetail(
        @Path("fundingId") id: Long
    ): FundingDetailResponse

    // Register funding (multipart)
    @Multipart
    @POST("/fundings/fundings")
    suspend fun registerFunding(
        @Part("title") title: RequestBody,
        @Part("content") content: RequestBody,
        @Part("category") category: RequestBody, // enum string
        @Part thumbnail: MultipartBody.Part,
        @Part("targetAmount") targetAmount: RequestBody,
        @Part fundingFile: MultipartBody.Part,
        @Part("fundingStartDate") fundingStartDate: RequestBody,
        @Part("fundingEndDate") fundingEndDate: RequestBody,
        @Part("paymentDate") paymentDate: RequestBody,
        @Part("deliveryDate") deliveryDate: RequestBody,
        @Part("plannerId") plannerId: RequestBody,
        @Part("planningId") planningId: RequestBody
        // NOTE: rewards[] omitted here for brevity; can be added if needed.
    ): FundingRegisterResponse

    // Like toggle
    @POST("/fundings/fundings/{fundingId}/likes")
    suspend fun toggleLike(@Path("fundingId") id: Long): FundingLikeResponse

    // Comments
    @GET("/fundings/fundings/{fundingId}/comments")
    suspend fun getComments(@Path("fundingId") id: Long): List<CommentRegisterResponse>

    @POST("/fundings/fundings/{fundingId}/comments")
    suspend fun postComment(
        @Path("fundingId") id: Long,
        @Body body: CommentRegisterRequest
    ): CommentRegisterResponse

    @PATCH("/fundings/fundings/comments/{commentId}")
    suspend fun updateComment(
        @Path("commentId") commentId: Long,
        @Body newText: String
    ): CommentUpdateResponse

    @DELETE("/fundings/fundings/comments/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: Long)

    @POST("/fundings/fundings/comments/{commentId}")
    suspend fun checkCommentPassword(
        @Path("commentId") commentId: Long,
        @Body body: PasswordCheckRequest
    ): Boolean

    // Notices
    @GET("/fundings/fundings/{fundingId}/notices")
    suspend fun getNotices(@Path("fundingId") id: Long): List<FundingNoticeResponse>

    // Supports
    @POST("/fundings/fundings/{fundingId}/supports")
    suspend fun supportFunding(
        @Path("fundingId") id: Long,
        @Body req: FundingSupportRequest
    ): FundingSupportResponse

    @DELETE("/fundings/fundings/supports/{supportId}")
    suspend fun cancelSupport(@Path("supportId") supportId: Long)

    @GET("/fundings/fundings/supports/history")
    suspend fun getSupportHistory(): List<UserSupportHistoryResponse>

    // Planning linkage
    @GET("/fundings/fundings/plannings/contracted")
    suspend fun getContractedPlannings(): List<FundingPlanningResponse>

    // User uploaded fundings history
    @GET("/fundings/fundings/history")
    suspend fun getFundingHistory(): Response<List<FundingHistoryResponse>>

    @GET("/fundings/fundings/supports/history")
    suspend fun getSupportsHistory(): Response<List<MyFundingResponse>>

    @GET("/fundings/fundings/likes/history")
    suspend fun getLikedFundingHistory(): Response<List<LikedFundingResponse>>

    @GET("/fundings/fundings/comments/history")
    suspend fun getFundingCommentHistory(): Response<List<FundingCommentHistoryResponse>>
}
