package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.ProposalApi
import com.crayon.wisl.data.request.ProposalStatusUpdateRequest
import com.crayon.wisl.data.response.ProposalDetailResponse
import com.crayon.wisl.data.response.ProposalHistoryResponse
import com.crayon.wisl.data.response.ProposalRegisterResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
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
    override suspend fun getProposal(id: Long): Result<ProposalDetailResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getProposal(id)
                if (!res.isSuccessful) error("API 실패: ${res.code()}")
                requireNotNull(res.body())
            }
        }

    override suspend fun updateProposal(
        id: Long, title: String, pdf: MultipartBody.Part?
    ): Result<ProposalDetailResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.updateProposal(
                id = id,
                title = title.toRequestBody(),
                pdf = pdf
            )
            if (!res.isSuccessful) error("API 실패: ${res.code()}")
            requireNotNull(res.body())
        }
    }

    override suspend fun acceptProposal(id: Long): Result<ProposalRegisterResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.updateProposalStatus(id, ProposalStatusUpdateRequest("ACCEPTED"))
                if (!res.isSuccessful) error("API 실패: ${res.code()}")
                requireNotNull(res.body())
            }
        }

    override suspend fun rejectProposal(id: Long): Result<ProposalRegisterResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.rejectProposal(id)
                if (res.isSuccessful) return@runCatching requireNotNull(res.body())

                val fb = api.updateProposalStatus(id, ProposalStatusUpdateRequest("REJECTED"))
                if (!fb.isSuccessful) error("API 실패: ${fb.code()}")
                requireNotNull(fb.body())
            }
        }

    override suspend fun deleteProposal(id: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.deleteProposal(id)
                if (!res.isSuccessful) error("API 실패: ${res.code()}")
                Unit
            }
        }
}