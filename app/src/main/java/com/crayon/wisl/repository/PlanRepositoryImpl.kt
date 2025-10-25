package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.PlanApi
import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlanRepositoryImpl @Inject constructor(
    private val planApi: PlanApi
) : PlanRepository {

    override suspend fun getPlanHistory(): Result<List<PlanListResponse>> = withContext(Dispatchers.IO) {
        try {
            Log.d("PlanRepository", "➡기획안 목록 API 호출 시작")
            val response = planApi.getPlanHistory()

            if (response.isSuccessful) {
                val body = response.body().orEmpty()
                Log.d("PlanRepository", "호출 성공, 데이터 개수: ${body.size}")
                Result.success(body)
            } else {
                Log.e("PlanRepository", "호출 실패, 코드: ${response.code()}, 메시지: ${response.message()}")
                Result.failure(Exception("API 실패: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("PlanRepository", "예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getLikedPlanHistory(): Result<List<PlanLikeResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d("PlanRepository", "➡️ 좋아요한 기획안 목록 API 호출 시작")
                val response = planApi.getLikedPlanHistory()

                if (response.isSuccessful) {
                    val body = response.body().orEmpty()
                    Log.d("PlanRepository", "✅ 호출 성공, 데이터 개수: ${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        "PlanRepository",
                        "❌ 호출 실패, 코드: ${response.code()}, 메시지: ${response.message()}"
                    )
                    Result.failure(Exception("API 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e("PlanRepository", "🔥 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }
}
