package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class PlanningRegisterResponse(
    val id: Long,
    val title: String,
    val content: String,
    val category: Category, // 기존 enum 재사용 (DIGITAL_IT ... JEWELRY_ACCESSORY)
    val pdf: String,        // 업로드된 PDF의 URL 혹은 파일명
    val userId: Long
)