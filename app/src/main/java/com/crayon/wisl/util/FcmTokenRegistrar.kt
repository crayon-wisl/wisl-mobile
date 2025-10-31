package com.crayon.wisl.util

import android.util.Log
import com.crayon.wisl.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class FcmTokenRegistrar @Inject constructor(
    private val authRepository: AuthRepository
) {
    companion object { private const val TAG = "FcmTokenRegistrar" }

    fun registerOnce(scope: CoroutineScope) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                scope.launch {
                    authRepository.updateFcmToken(token)
                        .onSuccess { Log.d(TAG, "FCM 토큰 등록 성공 ✅") }
                        .onFailure { e -> Log.e(TAG, "FCM 토큰 등록 실패: ${e.message}") }
                }
            } else {
                Log.e(TAG, "FCM 토큰 가져오기 실패", task.exception)
            }
        }
    }
}