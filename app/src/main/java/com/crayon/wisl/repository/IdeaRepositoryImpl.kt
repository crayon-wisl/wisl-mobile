// IdeaRepositoryImpl.kt
package com.crayon.wisl.repository

import IdeaDetailCommentResponse
import android.util.Log
import com.crayon.wisl.api.IdeaApi
import com.crayon.wisl.data.request.CommentCreateRequest
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaDetailResponse
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.data.response.IdeaResponse
import com.crayon.wisl.data.response.LikeToggleResponse
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import javax.inject.Inject

class IdeaRepositoryImpl @Inject constructor(
    private val ideaApi: IdeaApi,
    private val gson: Gson  // ✅ Gson 주입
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

    override suspend fun getMyIdeas(
        lastIdeaId: Int?,
        size: Int
    ): Result<IdeaResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 내 아이디어 목록 조회 요청")
        Log.d(TAG, "   - lastIdeaId: $lastIdeaId")
        Log.d(TAG, "   - size: $size")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getMyIdeas(lastIdeaId, size)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "✅ 내 아이디어 목록 조회 성공")
                Log.d(TAG, "   - 총 아이디어 개수: ${body.ideas.size}")
                Log.d(TAG, "   - hasNext: ${body.hasNext}")

                body.ideas.forEachIndexed { index, idea ->
                    Log.d(TAG, "   [${index + 1}] ID: ${idea.ideaId}")
                    Log.d(TAG, "       제목: ${idea.title}")
                    Log.d(TAG, "       카테고리: ${idea.category}")
                    Log.d(TAG, "       좋아요: ${idea.likedCount}")
                }

                Log.d(TAG, "====================================")
                Result.success(body)
            } else {
                Log.e(TAG, "❌ 내 아이디어 목록 조회 실패: ${response.code()}")
                Log.e(TAG, "====================================")
                Result.failure(Exception("내 아이디어 조회 실패: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 내 아이디어 목록 조회 예외: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun getMyLikedIdeas(
        lastLikeId: Int?,
        size: Int
    ): Result<com.crayon.wisl.data.response.LikedIdeasResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 좋아요한 아이디어 목록 조회 요청")
        Log.d(TAG, "   - lastLikeId: $lastLikeId")
        Log.d(TAG, "   - size: $size")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getMyLikedIdeas(lastLikeId, size)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "✅ 좋아요한 아이디어 목록 조회 성공")
                Log.d(TAG, "   - 총 아이디어 개수: ${body.ideas.size}")
                Log.d(TAG, "   - hasNext: ${body.hasNext}")
                Log.d(TAG, "====================================")
                Result.success(body)
            } else {
                Log.e(TAG, "❌ 좋아요한 아이디어 목록 조회 실패: ${response.code()}")
                Log.e(TAG, "====================================")
                Result.failure(Exception("좋아요한 아이디어 조회 실패: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 좋아요한 아이디어 목록 조회 예외: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun getMyCommentedIdeas(): Result<com.crayon.wisl.data.response.LikedIdeasResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📥 댓글단 아이디어 목록 조회 요청")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.getMyCommentedIdeas()

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "✅ 댓글단 아이디어 목록 조회 성공")
                Log.d(TAG, "   - 총 아이디어 개수: ${body.ideas.size}")
                Log.d(TAG, "   - hasNext: ${body.hasNext}")
                Log.d(TAG, "====================================")
                Result.success(body)
            } else {
                Log.e(TAG, "❌ 댓글단 아이디어 목록 조회 실패: ${response.code()}")
                Log.e(TAG, "====================================")
                Result.failure(Exception("댓글단 아이디어 조회 실패: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글단 아이디어 목록 조회 예외: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun createIdea(
        request: IdeaRegisterRequest,
        imageParts: List<MultipartBody.Part>
    ): Result<IdeaRegisterResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📤 아이디어 등록 요청 (multipart)")
        Log.d(TAG, "   - title: ${request.title}")
        Log.d(TAG, "   - category: ${request.category}")
        Log.d(TAG, "   - images: ${imageParts.size}개")
        Log.d(TAG, "====================================")

        return runCatching {
            // ✅ JSON 객체를 RequestBody로 변환
            val jsonString = gson.toJson(request)
            val requestBody = jsonString.toRequestBody("application/json".toMediaTypeOrNull())

            val response = ideaApi.createIdea(requestBody, imageParts)
            Log.d(TAG, "✅ 아이디어 등록 성공 (ideaId=${response.ideaId})")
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
            val response = ideaApi.getIdeaComments(ideaId) // 이제 List<CommentDto> 타입

            Log.d(TAG, "✅ 댓글 조회 성공")
            Log.d(TAG, "   - 총 댓글 개수: ${response.size}")
            response.forEachIndexed { index, comment ->
                Log.d(
                    TAG,
                    "   [${index + 1}] ${comment.authorInfo.nickname}: ${comment.content.take(30)}..."
                )
            }
            Log.d(TAG, "====================================")

            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 조회 실패: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }


    override suspend fun updateIdea(
        ideaId: Int,
        request: IdeaRegisterRequest,
        imageParts: List<MultipartBody.Part>
    ): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📤 아이디어 수정 요청 (multipart)")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "   - title: ${request.title}")
        Log.d(TAG, "   - category: ${request.category}")
        Log.d(TAG, "   - images: ${imageParts.size}개")
        Log.d(TAG, "====================================")
        return try {
            // ✅ JSON 객체를 RequestBody로 변환
            val jsonString = gson.toJson(request)
            val requestBody = jsonString.toRequestBody("application/json".toMediaTypeOrNull())
            val response = ideaApi.updateIdea(ideaId, requestBody, imageParts)
            if (response.isSuccessful) {
                Log.d(TAG, "✅ 아이디어 수정 성공")
                Log.d(TAG, "   HTTP 코드: ${response.code()}")
                Log.d(TAG, "====================================")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 아이디어 수정 실패")
                Log.e(TAG, "   HTTP 코드: ${response.code()}")
                Log.e(TAG, "   에러 메시지: ${response.errorBody()?.string()}")
                when (response.code()) {
                    400 -> Log.e(TAG, "   사유: 잘못된 요청 (댓글이 달린 글)")
                    403 -> Log.e(TAG, "   사유: 권한 없음")
                    404 -> Log.e(TAG, "   사유: 아이디어를 찾을 수 없음")
                }
                Log.e(TAG, "====================================")
                Result.failure(retrofit2.HttpException(response))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 아이디어 수정 예외: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun deleteIdea(ideaId: Int): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "🗑️ 아이디어 삭제 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "====================================")

        return try {
            val response = ideaApi.deleteIdea(ideaId)

            if (response.isSuccessful) {
                Log.d(TAG, "✅ 아이디어 삭제 성공")
                Log.d(TAG, "   HTTP 코드: ${response.code()}")
                Log.d(TAG, "====================================")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 아이디어 삭제 실패")
                Log.e(TAG, "   HTTP 코드: ${response.code()}")
                Log.e(TAG, "   에러 메시지: ${response.errorBody()?.string()}")

                when (response.code()) {
                    400 -> Log.e(TAG, "   사유: 잘못된 요청 (댓글이 달린 글)")
                    403 -> Log.e(TAG, "   사유: 권한 없음")
                    404 -> Log.e(TAG, "   사유: 아이디어를 찾을 수 없음")
                }
                Log.e(TAG, "====================================")

                Result.failure(retrofit2.HttpException(response))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 아이디어 삭제 예외: ${e.message}", e)
            Log.e(TAG, "====================================")
            Result.failure(e)
        }
    }

    override suspend fun toggleLike(ideaId: Int): Result<LikeToggleResponse> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "❤️ 좋아요 토글 요청 (ideaId=$ideaId)")
        Log.d(TAG, "====================================")

        return try {
            val res = ideaApi.toggleLike(ideaId)
            Log.d(TAG, "✅ 좋아요 토글 성공 isLiked=${res.isLiked}, likedCount=${res.likedCount}")
            Result.success(res)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 좋아요 토글 실패: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun createComment(ideaId: Int, content: String): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "📝 댓글 등록 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "   - content: ${content.take(50)}")
        Log.d(TAG, "====================================")

        return try {
            val res = ideaApi.createComment(ideaId, CommentCreateRequest(content))
            if (res.isSuccessful) {
                Log.d(TAG, "✅ 댓글 등록 성공 (code=${res.code()})")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 댓글 등록 실패 (code=${res.code()}) body=${res.errorBody()?.string()}")
                Result.failure(HttpException(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 등록 예외: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun updateComment(ideaId: Int, commentId: Int, content: String): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "✏️ 댓글 수정 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "   - commentId: $commentId")
        Log.d(TAG, "   - content: ${content.take(50)}")
        Log.d(TAG, "====================================")

        return try {
            val res = ideaApi.updateComment(ideaId, commentId, CommentCreateRequest(content))
            if (res.isSuccessful) {
                Log.d(TAG, "✅ 댓글 수정 성공 (code=${res.code()})")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 댓글 수정 실패 (code=${res.code()}) body=${res.errorBody()?.string()}")
                Result.failure(HttpException(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 수정 예외: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun deleteComment(ideaId: Int, commentId: Int): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "🗑️ 댓글 삭제 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "   - commentId: $commentId")
        Log.d(TAG, "====================================")

        return try {
            val res = ideaApi.deleteComment(ideaId, commentId)
            if (res.isSuccessful) {
                Log.d(TAG, "✅ 댓글 삭제 성공 (code=${res.code()})")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 댓글 삭제 실패 (code=${res.code()}) body=${res.errorBody()?.string()}")
                Result.failure(HttpException(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 삭제 예외: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun toggleCommentLike(
        ideaId: Int,
        commentId: Int
    ): Result<Unit> {
        Log.d(TAG, "====================================")
        Log.d(TAG, "💬 댓글 좋아요 토글 요청")
        Log.d(TAG, "   - ideaId: $ideaId")
        Log.d(TAG, "   - commentId: $commentId")
        Log.d(TAG, "====================================")

        return try {
            val res = ideaApi.toggleCommentLike(ideaId, commentId)
            if (res.isSuccessful) {
                Log.d(TAG, "✅ 댓글 좋아요 토글 성공 (code=${res.code()})")
                Result.success(Unit)
            } else {
                Log.e(TAG, "❌ 댓글 좋아요 토글 실패 (code=${res.code()}) body=${res.errorBody()?.string()}")
                Result.failure(HttpException(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 댓글 좋아요 토글 예외: ${e.message}", e)
            Result.failure(e)
        }
    }

}