package com.crayon.wisl.repository

interface FcmRepository {
    suspend fun registerToken(token: String?): Result<Unit>
    fun registerTokenAsync(token: String? = null)
}