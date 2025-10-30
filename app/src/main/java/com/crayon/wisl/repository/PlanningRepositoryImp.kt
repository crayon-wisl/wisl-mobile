// com/crayon/wisl/repository/PlanningRepository.kt
package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.SortType
import com.crayon.wisl.api.PlanningApi
import com.crayon.wisl.data.request.CommentRegisterRequest
import com.crayon.wisl.data.request.PasswordCheckRequest
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.PlanningRegisterResponse
import com.crayon.wisl.data.response.PlanningResponse
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.util.asPart
import okhttp3.MultipartBody
import javax.inject.Inject

class PlanningRepositoryImpl @Inject constructor(
    private val api: PlanningApi
) : PlanningRepository {
    data class Page(
        val items: List<PlanningResponse>,
        val nextCursor: String?,
        val hasNext: Boolean
    )

    override suspend fun fetchPage(
        categories: Set<Category>?,
        statuses: Set<PlanningStatus>?,
        cursor: String?,
        title: String?,
        size: Int,
        sort: SortType
    ): Page {
        val res = api.getPlannings(
            category = categories?.map { it.name },
            status = statuses?.map { it.name },
            cursor = cursor,
            title = title,
            size = size,
            sortType = sort
        )
        return Page(
            items = res.content.plannings,
            nextCursor = res.nextCursor,
            hasNext = res.hasNext
        )
    }

    override suspend fun fetchDetail(id: Long): PlanningDetailResponse {
        return api.getPlanningDetail(id)
    }

    override suspend fun registerPlanning(
        title: String,
        content: String,
        category: Category,
        pdf: MultipartBody.Part
    ): PlanningRegisterResponse {
        return api.registerPlanning(
            title = title.asPart(),
            content = content.asPart(),
            category = category.name.asPart(),
            pdf = pdf
        )
    }

    override suspend fun toggleLike(planningId: Long) = api.toggleLike(planningId)

    override suspend fun getComments(planningId: Long) = api.getComments(planningId)

    override suspend fun postComment(planningId: Long, body: CommentRegisterRequest): com.crayon.wisl.data.response.CommentRegisterResponse {
        Log.d("PlanningRepo", "====================================")
        Log.d("PlanningRepo", "🌐 API 호출 준비: POST /plannings/plannings/$planningId/comment")
        Log.d("PlanningRepo", "📦 Request Body:")
        Log.d("PlanningRepo", "   - comment: \"${body.comment}\"")
        Log.d("PlanningRepo", "   - createdAt: \"${body.createdAt}\"")
        Log.d("PlanningRepo", "   - password: ${if (body.password != null) "\"${body.password}\" (String, type=${body.password::class.simpleName})" else "null"}")
        Log.d("PlanningRepo", "   - parentId: ${body.parentId}")
        Log.d("PlanningRepo", "====================================")

        return try {
            val response = api.postComment(planningId, body)
            Log.d("PlanningRepo", "✅ API 응답 성공")
            Log.d("PlanningRepo", "📥 Response:")
            Log.d("PlanningRepo", "   - commentId: ${response.commentId}")
            Log.d("PlanningRepo", "   - comment: ${response.comment}")
            Log.d("PlanningRepo", "   - userName: ${response.userName}")
            Log.d("PlanningRepo", "   - hasPassword: ${response.hasPassword}")
            Log.d("PlanningRepo", "   - parentId: ${response.parentId}")
            Log.d("PlanningRepo", "====================================")
            response
        } catch (e: Exception) {
            Log.e("PlanningRepo", "❌ API 호출 실패")
            Log.e("PlanningRepo", "   - 에러: ${e.message}")
            Log.e("PlanningRepo", "   - 타입: ${e::class.simpleName}")
            Log.e("PlanningRepo", "====================================", e)
            throw e
        }
    }

    override suspend fun updateComment(commentId: Long, newText: String) =
        api.updateComment(commentId, newText)

    override suspend fun deleteComment(commentId: Long) {
        Log.d("PlanningRepo", "====================================")
        Log.d("PlanningRepo", "🗑️ 댓글 삭제 API 호출: DELETE /plannings/plannings/comments/$commentId")

        val response = api.deleteComment(commentId)

        if (response.isSuccessful) {
            Log.d("PlanningRepo", "✅ 댓글 삭제 성공 - HTTP ${response.code()}")
            Log.d("PlanningRepo", "====================================")
        } else {
            Log.e("PlanningRepo", "❌ 댓글 삭제 실패 - HTTP ${response.code()}")
            Log.e("PlanningRepo", "   - 에러: ${response.errorBody()?.string()}")
            Log.e("PlanningRepo", "====================================")
            throw Exception("댓글 삭제 실패: ${response.code()}")
        }
    }

    override suspend fun checkCommentPassword(commentId: Long, password: String) =
        api.checkCommentPassword(commentId, PasswordCheckRequest(password))

    override suspend fun getProposals(planningId: Long) = api.getProposalsByPlanning(planningId)

    override suspend fun registerProposal(planningId: Long, title: String, pdf: MultipartBody.Part) =
        api.registerProposal(planningId, title = title.asPart(), pdf = pdf)

    override suspend fun updatePlanning(
        planningId: Long,
        title: String,
        content: String,
        category: Category,
        pdf: MultipartBody.Part?
    ) = api.updatePlanning(
        planningId,
        title = title.asPart(),
        content = content.asPart(),
        category = category.name.asPart(),
        pdf = pdf
    )

    override suspend fun deletePlanning(planningId: Long) = api.deletePlanning(planningId)

    override suspend fun markMatched(planningId: Long) = api.markPlanningMatched(planningId)

    override suspend fun getPlanningCommentHistory() = api.getPlanningCommentHistory()
}
