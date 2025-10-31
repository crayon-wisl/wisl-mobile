package com.crayon.wisl.di

import android.content.Context
import com.crayon.wisl.BuildConfig
import com.crayon.wisl.api.*
import com.crayon.wisl.util.AuthInterceptor
import com.crayon.wisl.util.TokenAuthenticator
import com.crayon.wisl.util.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.grpc.ManagedChannel
import io.grpc.okhttp.OkHttpChannelBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.inject.Provider
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ✅ HTTPS로 변경 (+ 맨 끝에 / 권장)
    private const val BASE_URL =
        "https://prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com/"

    // ✅ gRPC는 게이트웨이(HTTPS)로 붙는다: host:443
    private const val GRPC_HOST =
        "prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com"
    private const val GRPC_PORT = 443

    // ─────────────────────────────────────────────────────────────────────────────
    // SSL/TrustManager (자체서명 인증서 신뢰)
    // ─────────────────────────────────────────────────────────────────────────────

    /** res/raw/server_crt.(crt|pem) 를 로드해서 SSLContext와 X509TrustManager 생성 */
    private fun buildSslContextAndTrustManager(context: Context): Pair<SSLContext, X509TrustManager> {
        val cf = CertificateFactory.getInstance("X.509")

        // raw 리소스 이름: server_crt (확장자는 .crt/.pem 아무거나 가능)
        val caCert = context.resources.openRawResource(
            com.crayon.wisl.R.raw.server
        ).use { inStream ->
            cf.generateCertificate(inStream)
        }

        // 메모리 키스토어에 인증서 주입
        val ks = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null, null)
            setCertificateEntry("server", caCert)
        }

        // 신뢰 관리자
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply {
            init(ks)
        }
        val trustManager = tmf.trustManagers.first() as X509TrustManager

        // TLS 컨텍스트
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, arrayOf(trustManager), null)
        }
        return sslContext to trustManager
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // gRPC (OkHttpChannelBuilder + TLS)
    // ─────────────────────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideGrpcChannel(
        @ApplicationContext context: Context
    ): ManagedChannel {
        val (sslContext, _) = buildSslContextAndTrustManager(context)

        // ★ 테스트 편의를 위해 hostnameVerifier 우회. 운영 전환 시 제거!
        return OkHttpChannelBuilder
            .forAddress(GRPC_HOST, GRPC_PORT)
            .sslSocketFactory(sslContext.socketFactory)
            .hostnameVerifier { _, _ -> true } // ← SAN/CN 일치하면 지워도 됨
            .keepAliveTime(30, TimeUnit.SECONDS)
            .keepAliveTimeout(10, TimeUnit.SECONDS)
            .keepAliveWithoutCalls(true)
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

    // ─────────────────────────────────────────────────────────────────────────────
    // Retrofit (HTTPS + 자체서명 신뢰 OkHttp)
    // ─────────────────────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        val (sslContext, trustManager) = buildSslContextAndTrustManager(context)

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustManager)
            .hostnameVerifier { _, _ -> true } // ← 운영 전환 시 제거 + SAN 일치 필요
            .addInterceptor(logging)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): com.google.gson.Gson =
        com.google.gson.GsonBuilder()
            .setLenient()
            .serializeNulls()
            .create()


    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: com.google.gson.Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson)) // ← 여기
            .build()
    }


    // ─────────────────────────────────────────────────────────────────────────────
    // Interceptor / Authenticator
    // ─────────────────────────────────────────────────────────────────────────────
    @Provides @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor =
        AuthInterceptor(tokenManager)

    @Provides @Singleton
    fun provideTokenAuthenticator(
        tokenManager: TokenManager,
        authApiProvider: Provider<AuthApi>
    ): TokenAuthenticator = TokenAuthenticator(tokenManager, authApiProvider)

    // ─────────────────────────────────────────────────────────────────────────────
    // APIs
    // ─────────────────────────────────────────────────────────────────────────────
    @Provides @Singleton fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
    @Provides @Singleton fun provideAlarmApi(retrofit: Retrofit): AlarmApi = retrofit.create(AlarmApi::class.java)
    @Provides @Singleton fun providePlanApi(retrofit: Retrofit): PlanApi = retrofit.create(PlanApi::class.java)
    @Provides @Singleton fun provideProposalApi(retrofit: Retrofit): ProposalApi = retrofit.create(ProposalApi::class.java)
    @Provides @Singleton fun providePlanningApi(retrofit: Retrofit): PlanningApi = retrofit.create(PlanningApi::class.java)
    @Provides @Singleton fun provideChatApi(retrofit: Retrofit): ChatApi = retrofit.create(ChatApi::class.java)
    @Provides @Singleton fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)
    @Provides @Singleton fun provideIdeaApi(retrofit: Retrofit): IdeaApi = retrofit.create(IdeaApi::class.java)
    @Provides @Singleton fun provideApiService(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)
    @Provides @Singleton fun provideFundingApi(retrofit: Retrofit): FundingApi = retrofit.create(FundingApi::class.java)
}
