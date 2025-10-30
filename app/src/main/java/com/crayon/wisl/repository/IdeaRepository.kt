package com.crayon.wisl.repository

import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailCommentResponse
import com.crayon.wisl.data.response.IdeaDetailResponse
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse

interface IdeaRepository {
    suspend fun getIdeas(
        lastIdeaId: Int? = null,
        size: Int = 10
    ): Result<IdeaResponse>

    suspend fun createIdea(body: IdeaRegisterRequest): Result<IdeaRegisterResponse>
    suspend fun getIdeaDetail(ideaId: Int): Result<IdeaDetailResponse>
    suspend fun getIdeaComments(ideaId: Int): Result<IdeaDetailCommentResponse>
}