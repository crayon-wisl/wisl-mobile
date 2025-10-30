package com.crayon.wisl.util

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * ISO 8601 형식의 시간을 "n시간 전" 형식으로 변환
 */
@RequiresApi(Build.VERSION_CODES.O)
fun calculateTimeAgo(createdAt: String): String {
    return try {
        val createdTime = ZonedDateTime.parse(createdAt, DateTimeFormatter.ISO_DATE_TIME)
        val now = Instant.now()
        val duration = Duration.between(createdTime.toInstant(), now)

        when {
            duration.toMinutes() < 1 -> "방금 전"
            duration.toMinutes() < 60 -> "${duration.toMinutes()}분 전"
            duration.toHours() < 24 -> "${duration.toHours()}시간 전"
            duration.toDays() < 7 -> "${duration.toDays()}일 전"
            duration.toDays() < 30 -> "${duration.toDays() / 7}주 전"
            duration.toDays() < 365 -> "${duration.toDays() / 30}달 전"
            else -> "${duration.toDays() / 365}년 전"
        }
    } catch (e: Exception) {
        "방금 전"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatTimeAgo(iso: String?): String {
    if (iso.isNullOrBlank()) return "방금 전"

    return try {
        // 타임존 정보가 없으면 Z를 추가 (UTC로 간주)
        val normalizedIso = when {
            iso.endsWith("Z") -> iso
            iso.contains("+") -> iso
            iso.lastIndexOf("-") > 10 -> iso  // 타임존이 있는 경우
            else -> iso + "Z"  // 타임존이 없으면 UTC로 간주
        }

        val instant = Instant.parse(normalizedIso)
        val now = Instant.now()
        val duration = Duration.between(instant, now)

        when {
            duration.toMinutes() < 1 -> "방금 전"
            duration.toMinutes() < 60 -> "${duration.toMinutes()}분 전"
            duration.toHours() < 24 -> "${duration.toHours()}시간 전"
            duration.toDays() < 7 -> "${duration.toDays()}일 전"
            duration.toDays() < 30 -> "${duration.toDays() / 7}주 전"
            duration.toDays() < 365 -> "${duration.toDays() / 30}개월 전"
            else -> "${duration.toDays() / 365}년 전"
        }
    } catch (e: Exception) {
        e.printStackTrace()
        "방금 전"
    }
}