// com/crayon/wisl/repository/PlanningRepository.kt
package com.crayon.wisl.repository

import com.crayon.wisl.api.SortType
import com.crayon.wisl.api.PlanningApi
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
            category = categories?.toList(),
            status = statuses?.toList(),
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
}
