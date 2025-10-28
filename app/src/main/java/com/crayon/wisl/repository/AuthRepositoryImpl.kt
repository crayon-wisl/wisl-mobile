package com.crayon.wisl.repository

import android.app.Activity
import android.util.Log
import com.crayon.wisl.data.request.EmailLoginRequest
import com.crayon.wisl.data.request.GoogleLoginRequest
import com.crayon.wisl.data.response.LoginResponse
import com.crayon.wisl.source.GoogleAuthDataSource
import com.crayon.wisl.api.AuthApi
import com.crayon.wisl.data.request.CompanySignUpRequest
import com.crayon.wisl.data.request.SignUpRequest
import com.crayon.wisl.data.response.SignUpResponse
import com.crayon.wisl.util.TokenManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApi,
    private val googleAuthDataSource: GoogleAuthDataSource,
    private val tokenManager: TokenManager
) : AuthRepository {

    companion object {
        private const val TAG = "AuthRepository"
    }

    override suspend fun loginWithGoogle(idToken: String): Result<LoginResponse> {
        Log.d(TAG, "구글 로그인 시도 idToken: ${idToken})")

        return try {
            val response = authApiService.googleSocialLogin(GoogleLoginRequest(idToken))
            Log.d(TAG, "구글 로그인 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "구글 로그인 성공 ✅ accessToken=${body.accessToken}..., refreshToken=${body.refreshToken}")

                tokenManager.saveTokens(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken
                )
                Log.d(TAG, "구글 로그인 토큰 저장 완료")
                Result.success(body)
            } else {
                Log.e(TAG, "구글 로그인 실패 ❌ code=${response.code()}, message=${response.message()}")
                Result.failure(Exception("로그인 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "구글 로그인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<LoginResponse> {
        Log.d(TAG, "이메일 로그인 시도 (email=$email)")

        return try {
            val response = authApiService.emailLogin(EmailLoginRequest(email, password))
            Log.d(TAG, "이메일 로그인 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "이메일 로그인 성공 ✅ accessToken=${body.accessToken}, refreshToken=${body.refreshToken}")

                tokenManager.saveTokens(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken
                )
                Log.d(TAG, "이메일 로그인 토큰 저장 완료")
                Result.success(body)
            } else {
                Log.e(TAG, "이메일 로그인 실패 ❌ code=${response.code()}, message=${response.message()}")
                Result.failure(Exception("로그인 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "이메일 로그인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    /** 이메일 사용 가능 여부 확인 */
    /** 이메일 사용 가능 여부 확인 */
    override suspend fun checkEmailAvailable(email: String): Result<Boolean> {
        val trimmed = email.trim()
        Log.d(TAG, "이메일 중복 확인 시도 (email=$trimmed)")

        val start = System.currentTimeMillis()
        return try {
            val res = authApiService.checkEmail(trimmed)
            Log.d(TAG, "이메일 중복 확인 응답: code=${res.code()}, message=${res.message()}, time=${System.currentTimeMillis() - start}ms")

            if (res.isSuccessful && res.body() != null) {
                val available = res.body()!!.available
                Log.d(TAG, "이메일 사용 가능 여부 ✅ available=$available (email=$trimmed)")
                Result.success(available)
            } else {
                Log.e(TAG, "이메일 중복 확인 실패 ❌ code=${res.code()}, message=${res.message()}, errorBody=${res.errorBody()?.string()}")
                Result.failure(Exception("이메일 확인 실패: ${res.code()} - ${res.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "이메일 중복 확인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }


    override suspend fun getGoogleIdToken(clientId: String, activityContext: Activity): Result<String> {
        Log.d(TAG, "구글 ID 토큰 요청 (clientId=$clientId)")
        return googleAuthDataSource.getGoogleIdToken(clientId, activityContext)
    }

    override suspend fun checkNicknameAvailable(nickname: String): Result<Boolean> {
        val trimmed = nickname.trim()
        Log.d(TAG, "닉네임 중복 확인 시도 (nickname=$trimmed)")

        return try {
            val res = authApiService.checkNickname(trimmed)
            Log.d(TAG, "닉네임 중복 확인 응답: code=${res.code()}, message=${res.message()}")

            if (res.isSuccessful && res.body() != null) {
                val available = res.body()!!.available
                Log.d(TAG, "닉네임 사용 가능 여부 ✅ available=$available (nickname=$trimmed)")
                Result.success(available)
            } else {
                Log.e(TAG, "닉네임 중복 확인 실패 ❌ code=${res.code()}, message=${res.message()}, errorBody=${res.errorBody()?.string()}")
                Result.failure(Exception("닉네임 확인 실패: ${res.code()} - ${res.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "닉네임 중복 확인 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun signUpUser(
        email: String,
        password: String,
        nickname: String,
        gender: String,
        age: String
    ): Result<SignUpResponse> {
        Log.d(TAG, "회원가입 시도 (email=$email, password=$password, nickname=$nickname, gender=$gender, age=$age)")

        return try {
            val request = SignUpRequest(
                email = email.trim(),
                password = password,
                role = "USER",
                nickname = nickname.trim(),
                gender = gender,
                age = age
            )

            val response = authApiService.signUpUser(request)
            Log.d(TAG, "회원가입 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "회원가입 성공 ✅ id=${body.id}, email=${body.email}, role=${body.role}")
                Result.success(body)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "회원가입 실패 ❌ code=${response.code()}, message=${response.message()}, errorBody=$errorBody")
                Result.failure(Exception("회원가입 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "회원가입 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun signUpCompany(
        email: String,
        password: String,
        companyName: String,
        businessNumber: String
    ): Result<SignUpResponse> {
        Log.d(TAG, "기업 회원가입 시도 (email=$email, password=$password, companyName=$companyName, businessNumber=$businessNumber)")

        return try {
            val request = CompanySignUpRequest(
                email = email.trim(),
                password = password,
                role = "COMPANY",
                companyName = companyName.trim(),
                businessNumber = businessNumber.trim()
            )

            val response = authApiService.signUpCompany(request)
            Log.d(TAG, "기업 회원가입 응답: code=${response.code()}, message=${response.message()}")

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Log.d(TAG, "기업 회원가입 성공 ✅ id=${body.id}, email=${body.email}, role=${body.role}")
                Result.success(body)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "기업 회원가입 실패 ❌ code=${response.code()}, message=${response.message()}, errorBody=$errorBody")
                Result.failure(Exception("기업 회원가입 실패: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "기업 회원가입 예외 발생: ${e.message}", e)
            Result.failure(e)
        }
    }

}
