package com.crayon.wisl.di

import android.content.Context
import com.crayon.wisl.BuildConfig
import com.crayon.wisl.api.AlarmApi
import com.crayon.wisl.api.ApiService
import com.crayon.wisl.api.AuthApi
import com.crayon.wisl.api.ChatApi
import com.crayon.wisl.api.FundingApi
import com.crayon.wisl.api.IdeaApi
import com.crayon.wisl.api.PlanApi
import com.crayon.wisl.api.PlanningApi
import com.crayon.wisl.api.ProposalApi
import com.crayon.wisl.api.UserApi
import com.crayon.wisl.repository.ChatGrpcRepository
import com.crayon.wisl.util.AuthInterceptor
import com.crayon.wisl.util.TokenAuthenticator
import com.crayon.wisl.util.TokenManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.ssafy.chattingservice.grpc.ChatServiceGrpc
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Provider
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "http://prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com" // TODO: 실제 서버 URL로 변경

    // TODO: gRPC 서버 주소를 백엔드 팀에게 확인 필요
    // 현재 연결 불가: ECONNREFUSED - 서버가 응답하지 않음
    private const val GRPC_SERVER_URL = "prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com"  // gRPC 서버 실제 IP 확인 필요
    private const val GRPC_SERVER_PORT = 9090  // gRPC 포트 확인 필요 (Spring Boot gRPC 기본: 9090)

    @Provides
    @Singleton
    fun provideGrpcChannel(): ManagedChannel {
        return ManagedChannelBuilder.forAddress(
            GRPC_SERVER_URL,
            GRPC_SERVER_PORT
        )
            .usePlaintext() // 개발/사내망이면 plaintext, 운영 TLS면 useTransportSecurity()
            .keepAliveTime(30, TimeUnit.SECONDS)
            .keepAliveTimeout(10, TimeUnit.SECONDS)
            .keepAliveWithoutCalls(true)
            .idleTimeout(60, TimeUnit.SECONDS) // 유휴 시 정리(선택)
            .build()
    }

    @Provides
    @Singleton
    fun provideGrpcChatClient(
        channel: ManagedChannel,
        tokenManager: TokenManager
    ): com.crayon.wisl.grpc.GrpcChatClient {
        return com.crayon.wisl.grpc.GrpcChatClient(channel, tokenManager)
    }


    // ✅ Gson 제공
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .serializeNulls()  // null 값도 JSON에 포함
            .create()
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        tokenManager: TokenManager
    ): AuthInterceptor = AuthInterceptor(tokenManager)

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        tokenManager: TokenManager,
        authApiProvider: Provider<AuthApi>
    ): TokenAuthenticator = TokenAuthenticator(tokenManager, authApiProvider)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY  // BASIC -> BODY로 변경하여 전체 요청/응답 확인
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)        // AccessToken 자동 추가
            .authenticator(tokenAuthenticator)      // RefreshToken 자동 갱신
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)         // 연결 실패 시 재시도
            .build()
    }

    // ✅ Gson을 주입받아서 사용
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * Api
     * */
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAlarmApi(retrofit: Retrofit): AlarmApi {
        return retrofit.create(AlarmApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlanApi(retrofit: Retrofit): PlanApi {
        return retrofit.create(PlanApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProposalApi(retrofit: Retrofit): ProposalApi {
        return retrofit.create(ProposalApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlanningApi(retrofit: Retrofit): PlanningApi {
        return retrofit.create(PlanningApi::class.java)
    }

    @Provides
    @Singleton
    fun provideChatApi(retrofit: Retrofit): ChatApi {
        return retrofit.create(ChatApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideIdeaApi(retrofit: Retrofit): IdeaApi {
        return retrofit.create(IdeaApi::class.java)
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideFundingApi(retrofit: Retrofit): FundingApi {
        return retrofit.create(FundingApi::class.java)
    }
}
