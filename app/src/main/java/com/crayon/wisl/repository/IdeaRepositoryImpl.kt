package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.IdeaApi
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailCommentResponse
import com.crayon.wisl.data.response.IdeaDetailResponse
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
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 아이디어 목록 조회 요청")
        Log.d(TAG, "   - lastIdeaId: $lastIdeaId")
        Log.d(TAG, "   - size: $size")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getIdeas(lastIdeaId, size)

            Log.d(TAG, "✅ 아이디어 목록 조회 성공")
            Log.d(TAG, "   - 총 아이디어 개수: ${response.ideas.size}")
            Log.d(TAG, "   - hasNext: ${response.hasNext}")

            response.ideas.forEachIndexed { index, idea ->
                Log.d(TAG, "   [${index + 1}] ID: ${idea.ideaId}")
                Log.d(TAG, "       제목: ${idea.title}")
                Log.d(TAG, "       카테고리: ${idea.category}")
                Log.d(TAG, "       작성자: ${idea.authorInfo.nickname}")
                Log.d(TAG, "       좋아요: ${idea.likedCount}")
            }

            Log.d(TAG, "====================================")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 아이디어 목록 조회 실패: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun createIdea(
        body: IdeaRegisterRequest
    ): Result<IdeaRegisterResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📤 아이디어 등록 요청")
        Log.d(TAG, "   - title: ${body.title}")
        Log.d(TAG, "   - category: ${body.category}")
        Log.d(TAG, "====================================")

        return runCatching {
            val response = ideaApi.createIdea(body)
            Log.d(TAG, "✅ 아이디어 등록 성공")
            Log.d(TAG, "====================================")
            response
        }.onFailure { e ->
            Log.e(TAG, "❌ 아이디어 등록 실패: ${e.message}", e)
            Log.e(TAG, "====================================")
        }
    }

    override suspend fun getIdeaDetail(ideaId: Int): Result<IdeaDetailResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 아이디어 상세 조회 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getIdeaDetail(ideaId)

            Log.d(TAG, "✅ 아이디어 상세 조회 성공")
            Log.d(TAG, "   - ID: ${response.ideaId}")
            Log.d(TAG, "   - 제목: ${response.title}")
            Log.d(TAG, "   - 작성자: ${response.authorInfo.nickname}")
            Log.d(TAG, "   - 카테고리: ${response.category}")
            Log.d(TAG, "   - 좋아요 수: ${response.likedCount}")
            Log.d(TAG, "   - 좋아요 여부: ${response.isLiked}")
            Log.d(TAG, "   - 본인 글: ${response.isMine}")
            Log.d(TAG, "   - 이미지 개수: ${response.imageUrls.size}")
            response.imageUrls.forEachIndexed { index, url ->
                Log.d(TAG, "       [${index + 1}] $url")
            }
            Log.d(TAG, "====================================")

            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 아이디어 상세 조회 실패: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun getIdeaComments(ideaId: Int): Result<IdeaDetailCommentResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 아이디어 댓글 조회 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getIdeaComments(ideaId)

            Log.d(TAG, "✅ 댓글 조회 성공")
            Log.d(TAG, "   - 총 댓글 개수: ${response.comments.size}")
            response.comments.forEachIndexed { index, comment ->
                Log.d(TAG, "   [${index + 1}] ${comment.authorInfo.nickname}: ${comment.content.take(30)}...")
            }
            Log.d(TAG, "====================================")

            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 조회 실패: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }
}