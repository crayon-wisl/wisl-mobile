package com.crayon.wisl.repository

import com.crayon.wisl.api.IdeaApi
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import javax.inject.Inject

class IdeaRepositoryImpl @Inject constructor(
    private val ideaApi: IdeaApi
) : IdeaRepository {

    override suspend fun getIdeas(
        lastIdeaId: Int?,
        size: Int
    ): Result<IdeaResponse> {
        return try {
            val response = ideaApi.getIdeas(lastIdeaId, size)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createIdea(
        body: IdeaRegisterRequest
    ): Result<IdeaRegisterResponse> = runCatching { ideaApi.createIdea( body) }
}