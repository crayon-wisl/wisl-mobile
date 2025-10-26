package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class ProposalRegisterResponse(
    val id: Long,
    val title: String,
    val pdfUrl: String,
    val status: String // ACCEPTED / REJECTED / WAITING
)