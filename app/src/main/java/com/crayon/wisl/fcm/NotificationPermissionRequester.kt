package com.crayon.wisl.fcm

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
fun NotificationPermissionRequester(
    autoRequest: Boolean = true,
    onGranted: () -> Unit
) {
    val context = LocalContext.current

    // Android 13 미만은 권한 필요 없음
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(Unit) { onGranted() }
        return
    }

    var showRationaleDialog by remember { mutableStateOf(false) }
    var permissionRequested by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onGranted()
        } else {
            showRationaleDialog = true
        }
    }

    // 자동 요청
    LaunchedEffect(autoRequest) {
        if (autoRequest && !permissionRequested) {
            permissionRequested = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Rationale 다이얼로그
    if (showRationaleDialog) {
        PermissionRationaleDialog(
            onDismiss = {
                showRationaleDialog = false
            },
            onOpenSettings = {
                showRationaleDialog = false
                openAppNotificationSettings(context)
            }
        )
    }
}

@Composable
private fun PermissionRationaleDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    AlertDialog(
        modifier = Modifier.padding(24.dp),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "알림 권한이 필요합니다",
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = Main_Navy
            )
        },
        text = {
            Text(
                text = "채팅·댓글·계약서·펀딩 등 중요한 소식을 실시간으로 받아보세요",
                color = Gray_01,
                lineHeight = 22.sp,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                border = BorderStroke(
                    1.dp,
                    Main_Navy
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = "설정에서 허용하기",
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(
                    1.dp,
                    Main_Navy
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "나중에",
                    color = Dark_Navy_01,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        containerColor = White,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp)
    )
}

private fun openAppNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}