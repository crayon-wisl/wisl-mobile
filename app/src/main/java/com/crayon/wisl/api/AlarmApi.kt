package com.crayon.wisl.api

import com.crayon.wisl.data.response.AlarmListResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface AlarmApi {

    /**
     * 알림 목록 조회
     * GET /notifications/notifications
     *
     * Response: 배열 직접 반환
     * [
     *   {
     *     "notificationId": 1,
     *     "title": "알림 제목",
     *     "body": "알림 내용",
     *     "isRead": false,
     *     "createdAt": "2025-10-31T06:12:07.385Z"
     *   }
     * ]
     */
    @GET("/notifications/notifications")
    suspend fun getAlarms(): Response<List<AlarmListResponse>>

    /**
     * 알림 읽음 처리
     * PATCH /notifications/notifications/{notificationId}
     */
    @PATCH("/notifications/notifications/{notificationId}")
    suspend fun markAlarmAsRead(
        @Path("notificationId") notificationId: Int
    ): Response<Unit>

    /**
     * 알림 삭제
     * DELETE /notifications/notifications/{notificationId}
     */
    @DELETE("/notifications/notifications/{notificationId}")
    suspend fun deleteAlarm(
        @Path("notificationId") notificationId: Int
    ): Response<Unit>

    /**
     * 전체 알림 삭제
     * DELETE /notifications/notifications/all
     */
    @DELETE("/notifications/notifications/all")
    suspend fun deleteAllAlarms(): Response<Unit>
}