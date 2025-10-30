// com/crayon/wisl/repository/PlanningRepository.kt
package com.crayon.wisl.repository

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

    override suspend fun postComment(planningId: Long, body: CommentRegisterRequest) =
        api.postComment(planningId, body)

    override suspend fun updateComment(commentId: Long, newText: String) =
        api.updateComment(commentId, newText)

    override suspend fun deleteComment(commentId: Long) =
        api.deleteComment(commentId)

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
