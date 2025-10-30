package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.PlanApi
import com.crayon.wisl.api.PlanningApi
import com.crayon.wisl.data.response.PlanLikeResponse
import com.crayon.wisl.data.response.PlanListResponse
import com.crayon.wisl.data.response.PlanningsResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlanRepositoryImpl @Inject constructor(
    private val planApi: PlanApi,
    private val planningApi: PlanningApi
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

    override suspend fun getAllPlannings(): Result<PlanningsResponse> =
        withContext(Dispatchers.IO) {
            try {
                Log.d("PlanRepository", "➡️ 모든 기획안 목록 API 호출 시작")
                val response = planApi.getAllPlannings()

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        Log.d("PlanRepository", "✅ 호출 성공, 데이터 개수: ${body.content.plannings.size}, hasNext: ${body.hasNext}")
                        Result.success(body)
                    } else {
                        Log.e("PlanRepository", "❌ 응답 body가 null")
                        Result.failure(Exception("응답 데이터가 없습니다"))
                    }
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

    override suspend fun getPlanningCommentHistory(): Result<List<com.crayon.wisl.data.response.PlanningCommentHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d("PlanRepository", "➡️ 댓글단 기획안 목록 API 호출 시작")
                val list = planningApi.getPlanningCommentHistory()
                Log.d("PlanRepository", "✅ 호출 성공, 데이터 개수: ${list.size}")
                Log.d("PlanRepository", "📦 첫 번째 데이터: ${list.firstOrNull()}")
                Result.success(list)
            } catch (e: Exception) {
                Log.e("PlanRepository", "🔥 예외 발생 - 타입: ${e::class.simpleName}, 메시지: ${e.message}", e)
                Result.failure(e)
            }
        }
}
