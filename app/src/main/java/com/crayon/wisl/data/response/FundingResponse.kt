package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// 샘플 데이터용 (기존)
data class Funding(
    val id: Int,
    val title: String,
    val category: String,
    val currentAmount: String,
    val targetAmount: String,
    val percentage: Int,
    val supporterCount: String,
    val date: String,
    val imageUrl: String? = null
)

// API 응답용
data class FundingHistoryResponse(
    val id: Int,
    val title: String,
    val category: String,
    val supportCount: Int,
    val curAmount: Int,
    val targetPercent: Int,
    val createdAt: String,
    val thumbnailImage: String?
) {
    // UI 표시용 변환된 값들
    val displayCategory: String
        get() = when (category) {
            "DIGITAL_IT" -> "디지털/IT"
            "HEALTH" -> "건강"
            "FASHION" -> "패션"
            "FOOD" -> "음식"
            "EDUCATION" -> "교육"
            else -> category
        }

    val displayAmount: String
        get() = java.text.NumberFormat.getNumberInstance().format(curAmount)

    val displaySupportCount: String
        get() = "${supportCount}명 펀딩 중"

    val displayDate: String
        get() = try {
            val dateTime = LocalDateTime.parse(createdAt, DateTimeFormatter.ISO_DATE_TIME)
            dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))
        } catch (e: Exception) {
            createdAt.take(10).replace("-", ".")
        }
}