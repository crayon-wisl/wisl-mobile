package com.crayon.wisl.fcm

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.crayon.wisl.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.random.Random
import com.crayon.wisl.R
import com.crayon.wisl.data.request.FcmTokenRequest
import com.crayon.wisl.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject lateinit var authRepository: AuthRepository

    // Service의 생명주기에 맞춘 코루틴 스코프
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "FCM"

        // 채팅
        const val TYPE_CHAT = "CHAT"

        // 계약서
        const val TYPE_CONTRACT_SIGNED = "CONTRACT_SIGNED"
        const val TYPE_CONTRACT_COMPLETED = "CONTRACT_COMPLETED"

        // 댓글/문의
        const val TYPE_COMMENT_IDEA = "COMMENT_IDEA"
        const val TYPE_COMMENT_PLAN = "COMMENT_PLAN"
        const val TYPE_COMMENT_FUNDING = "COMMENT_FUNDING"
        const val TYPE_REPLY = "REPLY"

        // 제안서
        const val TYPE_PROPOSAL = "PROPOSAL"
        const val TYPE_PROPOSAL_ACCEPTED = "PROPOSAL_ACCEPTED"
        const val TYPE_PROPOSAL_REJECTED = "PROPOSAL_REJECTED"

        // 펀딩
        const val TYPE_FUNDING_SUCCESS = "FUNDING_SUCCESS"
        const val TYPE_FUNDING_FAILED = "FUNDING_FAILED"
        const val TYPE_PAYMENT_SUCCESS = "PAYMENT_SUCCESS"
        const val TYPE_PAYMENT_FAILED = "PAYMENT_FAILED"
        const val TYPE_FUNDING_GOAL_REACHED = "FUNDING_GOAL_REACHED"
    }

    override fun onNewToken(token: String) {
        Log.i("FCM", "새 토큰: $token")
        serviceScope.launch {
            try {
                authRepository.updateFcmToken(token).onSuccess {
                    Log.d(TAG, "FCM 토큰 서버 등록 성공 ✅")
                }.onFailure { e ->
                    Log.e(TAG, "FCM 토큰 서버 등록 실패 ❌: ${e.message}", e)
                }
            } catch (e: Exception) {
                Log.e(TAG, "FCM 토큰 등록 중 예외 발생: ${e.message}", e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d("FCM", "onMessageReceived() 호출됨. " +
                "hasNotif=${message.notification != null}, data=${message.data}")

        val type = message.data["type"] ?: ""
        val title = message.data["title"] ?: "Wisl"
        val body = message.data["body"] ?: ""

        Log.d("FCM", "type=$type, title=$title, body=$body")

        // Intent 생성
        val intent = createDeepLinkIntent(type)
        val pendingIntent = PendingIntent.getActivity(
            this,
            Random.nextInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 알림 권한 체크
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("FCM", "알림 권한 없음 → 표시 생략")
            return
        }

        // 알림 생성 및 표시
        val notification = NotificationCompat.Builder(this, NotificationChannels.DEFAULT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .build()

        NotificationManagerCompat.from(this).notify(Random.nextInt(), notification)
    }

    private fun createDeepLinkIntent(type: String): Intent {
        return Intent(this, MainActivity::class.java).apply {
            action = "FCM_NOTIFICATION_$type"
            putExtra("notification_timestamp", System.currentTimeMillis())
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP

            // type만 전달 (화면 이동은 AppNavHost에서 처리)
            when (type) {
                TYPE_CHAT -> {
                    putExtra("deeplink_type", "chat")
                }
                TYPE_CONTRACT_SIGNED, TYPE_CONTRACT_COMPLETED -> {
                    putExtra("deeplink_type", "contract")
                }
                TYPE_COMMENT_IDEA -> {
                    putExtra("deeplink_type", "idea_detail")
                }
                TYPE_COMMENT_PLAN, TYPE_PROPOSAL -> {
                    putExtra("deeplink_type", "plan_detail")
                }
                TYPE_COMMENT_FUNDING, TYPE_FUNDING_SUCCESS, TYPE_FUNDING_FAILED,
                TYPE_PAYMENT_SUCCESS, TYPE_PAYMENT_FAILED, TYPE_FUNDING_GOAL_REACHED -> {
                    putExtra("deeplink_type", "funding_detail")
                }
                TYPE_REPLY -> {
                    putExtra("deeplink_type", "comment_detail")
                }
                TYPE_PROPOSAL_ACCEPTED, TYPE_PROPOSAL_REJECTED -> {
                    putExtra("deeplink_type", "proposal_detail")
                }
                else -> {
                    putExtra("deeplink_type", "main")
                }
            }
        }
    }
}