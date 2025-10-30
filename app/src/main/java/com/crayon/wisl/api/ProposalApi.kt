package com.crayon.wisl.api

import com.crayon.wisl.data.response.ProposalDetailResponse
import com.crayon.wisl.data.response.ProposalHistoryResponse
import com.crayon.wisl.data.request.ProposalStatusUpdateRequest
import com.crayon.wisl.data.response.ProposalRegisterResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface ProposalApi {
    @GET("/plannings/proposals/history")
    suspend fun getProposalsHistory(): Response<List<ProposalHistoryResponse>>

    // ✅ 제안서 상세 조회
    @GET("/proposals/{proposalId}")
    suspend fun getProposal(
        @Path("proposalId") id: Long
    ): Response<ProposalDetailResponse>

    // ✅ 제안서 수정 (Multipart)
    @Multipart
    @PUT("/proposals/{proposalId}")
    suspend fun updateProposal(
        @Path("proposalId") id: Long,
        @Part("title") title: RequestBody,
        @Part pdf: MultipartBody.Part? = null
    ): Response<ProposalDetailResponse>

    // ✅ 제안 상태 변경 (수락 / 거절 공용)
    @POST("/proposals/{proposalId}")
    suspend fun updateProposalStatus(
        @Path("proposalId") id: Long,
        @Body body: ProposalStatusUpdateRequest
    ): Response<ProposalRegisterResponse>

    // ✅ 별도 거절 엔드포인트 (서버가 따로 정의했다면)
    @PATCH("/proposals/{proposalId}/reject")
    suspend fun rejectProposal(
        @Path("proposalId") id: Long
    ): Response<ProposalRegisterResponse>

    // ✅ 제안서 삭제
    @DELETE("/proposals/{proposalId}")
    suspend fun deleteProposal(
        @Path("proposalId") id: Long
    ): Response<Unit>
}
