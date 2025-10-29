package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.IdeaApi
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import javax.inject.Inject

class IdeaRepositoryImpl @Inject constructor(
    private val ideaApi: IdeaApi
) : IdeaRepository {

    companion object {
        private const val TAG = "IdeaRepository"
    }

    override suspend fun getIdeas(
        lastIdeaId: Int?,
        size: Int
    ): Result<IdeaResponse> {
        Log.d(TAG, "아이디어 목록 조회 시도 (lastIdeaId=$lastIdeaId, size=$size)")

        return try {
            val response = ideaApi.getIdeas(lastIdeaId, size)
            Log.d(TAG, "아이디어 목록 조회 성공 ✅ ideas=${response.ideas.size}개")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "아이디어 목록 조회 실패 ❌: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun createIdea(
        body: IdeaRegisterRequest
    ): Result<IdeaRegisterResponse> {
        Log.d(TAG, "아이디어 등록 시도 (title=${body.title}, category=${body.category})")

        return runCatching {
            val response = ideaApi.createIdea(body)
            Log.d(TAG, "아이디어 등록 성공 ✅ ")
            response
        }.onFailure { e ->
            Log.e(TAG, "아이디어 등록 실패 ❌: ${e.message}", e)
        }
    }
}