package com.crayon.wisl.api

import com.crayon.wisl.data.response.AlarmListResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface AlarmApi {

    @GET("/notifications")
    suspend fun getAlarms(): Response<AlarmListResponse>

    @PATCH("/notifications/{notificationId}")
    suspend fun markAlarmAsRead(
        @Path("notificationId") notificationId: Int
    ): Response<Unit>

    @DELETE("/notifications/{notificationId}")
    suspend fun deleteAlarm(
        @Path("notificationId") notificationId: Int
    ): Response<Unit>

    @DELETE("/notifications/all")
    suspend fun deleteAllAlarms(): Response<Unit>
}