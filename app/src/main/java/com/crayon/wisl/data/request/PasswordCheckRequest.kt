package com.crayon.wisl.data.request

import kotlinx.serialization.Serializable


@Serializable
data class PasswordCheckRequest(val password: String)