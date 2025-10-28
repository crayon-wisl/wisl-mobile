package com.crayon.wisl.repository

import com.crayon.wisl.data.response.UserInfoResponse

interface UserRepository {
    suspend fun getUserInfo(): Result<UserInfoResponse>
}