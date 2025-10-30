package com.crayon.wisl.api

import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailCommentResponse
import com.crayon.wisl.data.response.IdeaDetailResponse
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface IdeaApi {
    @GET("/ideas/ideas")
    suspend fun getIdeas(
        @Query("lastIdeaId") lastIdeaId: Int? = null,
        @Query("size") size: Int = 10
    ): IdeaResponse

    @POST("/ideas/ideas")
    suspend fun createIdea(
        @Body body: IdeaRegisterRequest
    ): IdeaRegisterResponse

    // ✅ 아이디어 상세 조회
    @GET("/ideas/ideas/{ideaId}")
    suspend fun getIdeaDetail(
        @Path("ideaId") ideaId: Int
    ): IdeaDetailResponse

    // ✅ 아이디어 댓글 조회
    @GET("/ideas/ideas/{ideaId}/comments")
    suspend fun getIdeaComments(
        @Path("ideaId") ideaId: Int
    ): IdeaDetailCommentResponse
}