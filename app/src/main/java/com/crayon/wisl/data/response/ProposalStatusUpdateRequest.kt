package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class ProposalStatusUpdateRequest(val status: String)