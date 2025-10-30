package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.UserApi
import com.crayon.wisl.data.request.SignatureRequest
import com.crayon.wisl.data.response.UserInfoResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {

    companion object {
        private const val TAG = "UserRepository"
    }

    override suspend fun getUserInfo(): Result<UserInfoResponse> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "유저 정보 조회 API 호출")
                val response = userApi.getUserInfo()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Log.d(TAG, "유저 정보 조회 성공 ✅ role=${body.role}, email=${body.email}")
                    Result.success(body)
                } else {
                    Log.e(
                        TAG,
                        "유저 정보 조회 실패 ❌ code=${response.code()}, message=${response.message()}"
                    )
                    Result.failure(Exception("유저 정보 조회 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "유저 정보 조회 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }

    override suspend fun registerSignature(signatureImage: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "저작권 서명 등록 API 호출, 데이터: $signatureImage")
                val request = SignatureRequest(signatureImage)
                val response = userApi.registerSignature(request)

                if (response.isSuccessful) {
                    Log.d(TAG, "저작권 서명 등록 성공 ✅")
                    Result.success(Unit)
                } else {
                    // 에러 응답 본문 로깅
                    val errorBody = response.errorBody()?.string()
                    Log.e(
                        TAG,
                        "저작권 서명 등록 실패 ❌ code=${response.code()}, message=${response.message()}, body=$errorBody"
                    )
                    Result.failure(Exception("저작권 서명 등록 실패: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "저작권 서명 등록 예외 발생: ${e.message}", e)
                Result.failure(e)
            }
        }
}