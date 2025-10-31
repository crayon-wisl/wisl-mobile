package com.crayon.wisl.repository

import com.crayon.wisl.data.response.AlarmListResponse
import retrofit2.Response

interface AlarmRepository {

    suspend fun getAlarms(): Response<List<AlarmListResponse>>

    suspend fun markAlarmAsRead(notificationId: Int): Response<Unit>

    suspend fun deleteAlarm(notificationId: Int): Response<Unit>

    suspend fun deleteAllAlarms(): Response<Unit>
}