package com.crayon.wisl.repository

import com.crayon.wisl.data.response.LoginResponse

interface AuthRepository {

    /**
     * Google ID Token으로 로그인
     */
    suspend fun loginWithGoogle(idToken: String): Result<LoginResponse>

    /**
     * 이메일/비밀번호로 로그인
     */
    suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse>

    /**
     * Google 로그인 시작 (ID Token 가져오기)
     */
    suspend fun getGoogleIdToken(clientId: String): Result<String>
}