package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.AlarmApi
import com.crayon.wisl.data.response.AlarmListResponse
import retrofit2.Response
import javax.inject.Inject

class AlarmRepositoryImpl @Inject constructor(
    private val alarmApi: AlarmApi
) : AlarmRepository {

    override suspend fun getAlarms(): Response<List<AlarmListResponse>> {
        Log.d("AlarmRepository", "getAlarms 요청 시작")

        return try {
            val response = alarmApi.getAlarms()

            if (response.isSuccessful) {
                val alarms = response.body() ?: emptyList()
                Log.d("AlarmRepository", "getAlarms 성공 - code: ${response.code()}, 알림 ${alarms.size}개")
            } else {
                Log.e("AlarmRepository", "getAlarms 실패 - code: ${response.code()}, message: ${response.message()}")
            }

            response
        } catch (e: Exception) {
            Log.e("AlarmRepository", "getAlarms 예외 발생", e)
            throw e
        }
    }

    override suspend fun markAlarmAsRead(notificationId: Int): Response<Unit> {
        Log.d("AlarmRepository", "markAlarmAsRead 요청 시작 - notificationId: $notificationId")

        return try {
            val response = alarmApi.markAlarmAsRead(notificationId)

            if (response.isSuccessful) {
                Log.d("AlarmRepository", "markAlarmAsRead 성공 - code: ${response.code()}")
            } else {
                Log.e("AlarmRepository", "markAlarmAsRead 실패 - code: ${response.code()}, message: ${response.message()}")
            }

            response
        } catch (e: Exception) {
            Log.e("AlarmRepository", "markAlarmAsRead 예외 발생", e)
            throw e
        }
    }

    override suspend fun deleteAlarm(notificationId: Int): Response<Unit> {
        Log.d("AlarmRepository", "deleteAlarm 요청 시작 - notificationId: $notificationId")

        return try {
            val response = alarmApi.deleteAlarm(notificationId)

            if (response.isSuccessful) {
                Log.d("AlarmRepository", "deleteAlarm 성공 - code: ${response.code()}")
            } else {
                Log.e("AlarmRepository", "deleteAlarm 실패 - code: ${response.code()}, message: ${response.message()}")
            }

            response
        } catch (e: Exception) {
            Log.e("AlarmRepository", "deleteAlarm 예외 발생", e)
            throw e
        }
    }

    override suspend fun deleteAllAlarms(): Response<Unit> {
        Log.d("AlarmRepository", "deleteAllAlarms 요청 시작")

        return try {
            val response = alarmApi.deleteAllAlarms()

            if (response.isSuccessful) {
                Log.d("AlarmRepository", "deleteAllAlarms 성공 - code: ${response.code()}")
            } else {
                Log.e("AlarmRepository", "deleteAllAlarms 실패 - code: ${response.code()}, message: ${response.message()}")
            }

            response
        } catch (e: Exception) {
            Log.e("AlarmRepository", "deleteAllAlarms 예외 발생", e)
            throw e
        }
    }
}