package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.FcmApi
import com.crayon.wisl.data.request.FcmTokenRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FcmRepositoryImpl @Inject constructor(
    private val fcmApi: FcmApi
) : FcmRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override suspend fun registerToken(token: String?): Result<Unit> {
        return try {
            val response = fcmApi.registerToken(FcmTokenRequest(token))
            if (response.isSuccessful) {
                Log.d("FcmRepository", "FCM 토큰 등록 성공: $token")
                Result.success(Unit)
            } else {
                Log.e("FcmRepository", "FCM 토큰 등록 실패: ${response.code()}")
                Result.failure(Exception("토큰 등록 실패: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("FcmRepository", "FCM 토큰 등록 예외: ${e.message}")
            Result.failure(e)
        }
    }

    override fun registerTokenAsync(token: String?) {
        scope.launch {
            try {
                registerToken(token)
            } catch (e: Exception) {
                Log.e("FcmRepository", "비동기 토큰 등록 실패: ${e.message}")
            }
        }
    }
}