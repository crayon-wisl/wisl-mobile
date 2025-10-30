package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.FundingApi
import com.crayon.wisl.data.response.FundingHistoryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FundingRepositoryImpl @Inject constructor(
    private val fundingApi: FundingApi
) : FundingRepository {

    companion object {
        private const val TAG = "FundingRepository"
    }

    override suspend fun getFundingHistory(): Result<List<FundingHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "펀딩 내역 조회 API 호출")
                val response = fundingApi.getFundingHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "펀딩 내역 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "펀딩 내역 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("펀딩 내역 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "펀딩 내역 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getSupportsHistory(): Result<List<com.crayon.wisl.data.response.MyFundingResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "펀딩 후원 내역 조회 API 호출")
                val response = fundingApi.getSupportsHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "펀딩 후원 내역 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "펀딩 후원 내역 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("펀딩 후원 내역 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "펀딩 후원 내역 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getLikedFundingHistory(): Result<List<com.crayon.wisl.data.response.LikedFundingResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "좋아요한 펀딩 목록 조회 API 호출")
                val response = fundingApi.getLikedFundingHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "좋아요한 펀딩 목록 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "좋아요한 펀딩 목록 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("좋아요한 펀딩 목록 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "좋아요한 펀딩 목록 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun getFundingCommentHistory(): Result<List<com.crayon.wisl.data.response.FundingCommentHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "댓글단 펀딩 목록 조회 API 호출")
                val response = fundingApi.getFundingCommentHistory()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "댓글단 펀딩 목록 조회 성공 ✅ count=${body.size}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "댓글단 펀딩 목록 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("댓글단 펀딩 목록 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "댓글단 펀딩 목록 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }
}
