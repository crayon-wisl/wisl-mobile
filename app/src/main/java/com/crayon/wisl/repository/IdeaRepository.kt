// IdeaRepository.kt
package com.crayon.wisl.repository

import IdeaDetailCommentResponse
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailResponse
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import com.crayon.wisl.data.response.LikedIdeasResponse
import com.crayon.wisl.data.response.LikeToggleResponse
import okhttp3.MultipartBody

interface IdeaRepository {
    suspend fun getIdeas(
        lastIdeaId: Int?,
        size: Int
    ): Result<IdeaResponse>

    suspend fun getMyIdeas(
        lastIdeaId: Int?,
        size: Int
    ): Result<IdeaResponse>

    suspend fun getMyLikedIdeas(
        lastLikeId: Int?,
        size: Int
    ): Result<LikedIdeasResponse>

    suspend fun getMyCommentedIdeas(): Result<LikedIdeasResponse>

    // ✅ request 객체 + 이미지 파트
    suspend fun createIdea(
        request: IdeaRegisterRequest,
        imageParts: List<MultipartBody.Part>
    ): Result<IdeaRegisterResponse>

    suspend fun getIdeaDetail(ideaId: Int): Result<IdeaDetailResponse>

    suspend fun getIdeaComments(ideaId: Int): Result<IdeaDetailCommentResponse>

    // ✅ request 객체 + 이미지 파트
    suspend fun updateIdea(
        ideaId: Int,
        request: IdeaRegisterRequest,
        imageParts: List<MultipartBody.Part>
    ): Result<Unit>

    suspend fun deleteIdea(ideaId: Int): Result<Unit>

    suspend fun toggleLike(ideaId: Int): Result<LikeToggleResponse>

    suspend fun createComment(ideaId: Int, content: String): Result<Unit>

    suspend fun updateComment(ideaId: Int, commentId: Int, content: String): Result<Unit>

    suspend fun deleteComment(ideaId: Int, commentId: Int): Result<Unit>

    suspend fun toggleCommentLike(ideaId: Int, commentId: Int): Result<Unit>
}