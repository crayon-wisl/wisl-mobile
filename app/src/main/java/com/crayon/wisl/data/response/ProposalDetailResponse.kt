package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class ProposalDetailResponse(
    val id: Long,
    val title: String,
    val pdfUrl: String
)