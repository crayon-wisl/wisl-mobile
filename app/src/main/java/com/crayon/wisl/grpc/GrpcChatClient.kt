package com.crayon.wisl.grpc

import com.crayon.wisl.util.TokenManager
import io.grpc.*
import io.grpc.stub.MetadataUtils
import kotlinx.coroutines.runBlocking
import org.ssafy.chattingservice.grpc.ChatServiceGrpc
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

    /** Authorization 헤더 자동 부착용 인터셉터 */
    private class AuthClientInterceptor(
        private val tokenProvider: () -> String?
    ) : ClientInterceptor {
        override fun <ReqT, RespT> interceptCall(
            method: MethodDescriptor<ReqT, RespT>,
            callOptions: CallOptions,
            next: Channel
        ): ClientCall<ReqT, RespT> {
            val headers = Metadata()
            val token = tokenProvider.invoke()
            if (!token.isNullOrBlank()) {
                val AUTH_KEY: Metadata.Key<String> =
                    Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER)
                headers.put(AUTH_KEY, "Bearer $token")
            }
            val forwardingCall = next.newCall(method, callOptions)
            return object : ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(forwardingCall) {
                override fun start(responseListener: Listener<RespT>, headersOrig: Metadata) {
                    // 메타데이터 합치기
                    val merged = Metadata()
                    merged.merge(headersOrig)
                    merged.merge(headers)
                    super.start(responseListener, merged)
                }
            }
        }
    }

    /** 매 호출 시 최신 토큰으로 스텁 생성 */
    fun newChatStub(): ChatServiceGrpc.ChatServiceStub {
        val intercepted: Channel = ClientInterceptors.intercept(
            channel,
            AuthClientInterceptor {
                // suspend -> sync bridge
                runBlocking { tokenManager.getAccessToken() } ?: ""
            }
        )
        return ChatServiceGrpc.newStub(intercepted)
    }

    /** 필요시 채널 종료 */
    fun shutdown() {
        try {
            channel.shutdown()
        } catch (_: Exception) { /* no-op */ }
    }
}
