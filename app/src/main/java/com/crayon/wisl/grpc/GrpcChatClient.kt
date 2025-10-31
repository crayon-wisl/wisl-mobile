package com.crayon.wisl.grpc

import com.crayon.wisl.util.TokenManager
import io.grpc.*
import kotlinx.coroutines.runBlocking
import org.ssafy.chattingservice.grpc.ChatServiceGrpc
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 채널(+인터셉터) → 스텁 생성 책임.
 * 토큰이 갱신돼도 매번 newStub()을 호출하면 최신 토큰이 헤더에 실림.
 */
@Singleton
class GrpcChatClient @Inject constructor(
    private val channel: ManagedChannel,
    private val tokenManager: TokenManager
) {

    /** Authorization 헤더 자동 부착용 CallCredentials */
    private class AuthCallCredentials(
        private val tokenProvider: suspend () -> String?
    ) : CallCredentials() {
        override fun applyRequestMetadata(
            requestInfo: RequestInfo,
            appExecutor: Executor,
            applier: MetadataApplier
        ) {
            appExecutor.execute {
                try {
                    // 비동기적으로 토큰 가져오기 (runBlocking 사용하지만 별도 스레드에서 실행)
                    val token = runBlocking { tokenProvider() }
                    val headers = Metadata()
                    if (!token.isNullOrBlank()) {
                        val authKey: Metadata.Key<String> =
                            Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER)
                        headers.put(authKey, "Bearer $token")
                    }
                    applier.apply(headers)
                } catch (e: Exception) {
                    applier.fail(Status.UNAUTHENTICATED.withCause(e))
                }
            }
        }

        override fun thisUsesUnstableApi() {
            // CallCredentials는 아직 stable API가 아님을 명시
        }
    }

    /** 매 호출 시 최신 토큰으로 스텁 생성 */
    fun newChatStub(): ChatServiceGrpc.ChatServiceStub {
        val callCredentials = AuthCallCredentials {
            tokenManager.getAccessToken()
        }

        return ChatServiceGrpc.newStub(channel)
            .withCallCredentials(callCredentials)
    }

    /** 필요시 채널 종료 */
    fun shutdown() {
        try {
            channel.shutdown()
        } catch (_: Exception) { /* no-op */ }
    }
}
