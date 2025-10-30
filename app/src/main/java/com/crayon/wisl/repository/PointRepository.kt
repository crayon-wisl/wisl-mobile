package com.crayon.wisl.repository

import com.crayon.wisl.data.response.PointHistoryResponse

interface PointRepository {
    suspend fun getPointHistory(): Result<PointHistoryResponse>
}
