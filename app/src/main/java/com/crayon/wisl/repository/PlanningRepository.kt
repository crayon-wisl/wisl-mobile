package com.crayon.wisl.repository

import com.crayon.wisl.api.SortType
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.data.response.PlanningDetailResponse
import com.crayon.wisl.data.response.PlanningRegisterResponse
import com.crayon.wisl.data.response.PlanningStatus
import com.crayon.wisl.repository.PlanningRepositoryImpl.Page
import okhttp3.MultipartBody

interface PlanningRepository {
    suspend fun fetchPage(
        categories: Set<Category>?,
        statuses: Set<PlanningStatus>?,
        cursor: String?,
        title: String?,
        size: Int,
        sort: SortType
    ): Page

    suspend fun fetchDetail(id: Long): PlanningDetailResponse

    suspend fun registerPlanning(
        title: String,
        content: String,
        category: Category,
        pdf: MultipartBody.Part
    ): PlanningRegisterResponse
}