package com.crayon.wisl.data.response

import kotlinx.serialization.Serializable

@Serializable
data class EmailAvailabilityResponse(
    val available: Boolean
)