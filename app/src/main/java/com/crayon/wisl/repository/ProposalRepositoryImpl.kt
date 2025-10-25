package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.ProposalApi
import com.crayon.wisl.data.response.ProposalHistoryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProposalRepositoryImpl @Inject constructor(
    private val api: ProposalApi
) : ProposalRepository {

    override suspend fun getProposalsHistory(): Result<List<ProposalHistoryResponse>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d("ProposalRepo", "➡️ 제안서 목록 API 호출 시작")
                val res = api.getProposalsHistory()
                if (res.isSuccessful) {
                    val body = res.body().orEmpty()
                    Log.d("ProposalRepo", "✅ 성공, 개수: ${body.size}")
                    Result.success(body)
                } else {
                    Log.e("ProposalRepo", "❌ 실패 code=${res.code()} msg=${res.message()}")
                    Result.failure(Exception("API 실패: ${res.code()}"))
                }
            } catch (e: Exception) {
                Log.e("ProposalRepo", "🔥 예외: ${e.message}", e)
                Result.failure(e)
            }
        }
}