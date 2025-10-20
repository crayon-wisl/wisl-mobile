package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White
import com.crayon.wisl.ui.theme.Yellow_02

// ui/screens/ProposalOfferScreen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposalOfferScreen(
    author: String,
    pdfs: List<PdfSource>,
    onDecline: () -> Unit,
    onAccept: () -> Unit
) {
    Scaffold(
        containerColor = White,
        bottomBar = {
            Surface(color = White, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Button(
                        onClick = onDecline,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Main_Navy, // 스샷의 남색
                            contentColor = White
                        )
                    ) { Text("거절", fontSize = 18.sp, fontWeight = FontWeight.Medium) }

                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Yellow_02, // 스샷의 노랑
                            contentColor = White
                        )
                    ) { Text("수락", fontSize = 18.sp, fontWeight = FontWeight.Medium) }
                }
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(inner)
        ) {
            Text("협업하실래요?", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 23.dp))
            Spacer(Modifier.height(11.dp))
            HorizontalDivider(Modifier.height(1.dp), color = Color(0xFFF4F4F4))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                item { Spacer(Modifier.height(8.dp)) }
                item { PdfListViewer(sources = pdfs) }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
