// IdeaApi.kt
package com.crayon.wisl.api

import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailCommentResponse
import com.crayon.wisl.data.response.IdeaDetailResponse
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import com.crayon.wisl.data.response.LikedIdeasResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface IdeaApi {
    @GET("/ideas/ideas")
    suspend fun getIdeas(
        @Query("lastIdeaId") lastIdeaId: Int? = null,
        @Query("size") size: Int = 10
    ): IdeaResponse

    @GET("/ideas/ideas/my")
    suspend fun getMyIdeas(
        @Query("lastIdeaId") lastIdeaId: Int? = null,
        @Query("size") size: Int = 10
    ): Response<IdeaResponse>

    @GET("/ideas/ideas/my-likes")
    suspend fun getMyLikedIdeas(
        @Query("lastLikeId") lastLikeId: Int? = null,
        @Query("size") size: Int = 10
    ): Response<LikedIdeasResponse>

    @GET("/ideas/ideas/my-commented")
    suspend fun getMyCommentedIdeas(): Response<LikedIdeasResponse>

    // ✅ @RequestPart("data") + @RequestPart("images") 형식
    @Multipart
    @POST("/ideas/ideas")
    suspend fun createIdea(
        @Part("data") request: RequestBody,  // JSON을 RequestBody로
        @Part images: List<MultipartBody.Part>  // 이미지 파일들
    ): IdeaRegisterResponse

    @GET("/ideas/ideas/{ideaId}")
    suspend fun getIdeaDetail(
        @Path("ideaId") ideaId: Int
    ): IdeaDetailResponse

    @GET("/ideas/ideas/{ideaId}/comments")
    suspend fun getIdeaComments(
        @Path("ideaId") ideaId: Int
    ): IdeaDetailCommentResponse

    // ✅ @RequestPart("data") + @RequestPart("images") 형식
    @Multipart
    @PUT("/ideas/ideas/{ideaId}")
    suspend fun updateIdea(
        @Path("ideaId") ideaId: Int,
        @Part("data") request: RequestBody,  // JSON을 RequestBody로
        @Part images: List<MultipartBody.Part>  // 이미지 파일들
    ): Response<Unit>

    @DELETE("/ideas/ideas/{ideaId}")
    suspend fun deleteIdea(
        @Path("ideaId") ideaId: Int
    ): Response<Unit>
}