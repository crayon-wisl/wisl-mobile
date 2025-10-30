package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.ApiService
import com.crayon.wisl.data.response.PointHistoryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PointRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PointRepository {

    companion object {
        private const val TAG = "PointRepository"
    }

    override suspend fun getPointHistory(): Result<PointHistoryResponse> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "포인트 내역 조회 API 호출")
                val response = apiService.getPointHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "포인트 내역 조회 성공 ✅")
                    Log.d(TAG, "  - 전체 포인트: ${body.totalPoint}")
                    Log.d(TAG, "  - 내역 개수: ${body.pointList.size}")
                    Result.success(body)
                } else {
                    Log.e(TAG, "포인트 내역 조회 실패 ❌ code=${response.code()}")
                    Result.failure(Exception("포인트 내역 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "포인트 내역 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }
}
