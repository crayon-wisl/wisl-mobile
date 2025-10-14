package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.components.CustomTopAppBar
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
fun UserTypeSelectionScreen(
    onBackPressedCallback: () -> Unit,
    onGeneralUserSignUpClick: () -> Unit,
    onCompanyUserSignUpClick: () -> Unit
) {
    var selectedType by remember { mutableStateOf<Boolean?>(null) } // true: 일반, false: 기업

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        CustomTopAppBar(
            title = "회원가입",
            onBackClick = onBackPressedCallback
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "회원가입",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Main_Navy
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "회원 유형을 선택해 주세요.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Gray_01
                )

                Spacer(modifier = Modifier.height(48.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 일반회원 카드
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .shadow(
                                elevation = if (selectedType == true) 12.dp else 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                clip = false
                            )
                            .background(
                                color = if (selectedType == true) Main_Navy else White,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = if (selectedType == true) 2.dp else 1.5.dp,
                                color = Main_Navy,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                selectedType = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // 아이콘 영역 (실제로는 drawable 리소스 사용)
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        color = if (selectedType == true) White.copy(alpha = 0.2f) else Main_Navy.copy(
                                            alpha = 0.1f
                                        ),
                                        shape = RoundedCornerShape(40.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // 사람 아이콘 (실제로는 Icon 사용)
                                Text(
                                    text = "👤",
                                    fontSize = 40.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "일반회원",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedType == true) White else Main_Navy
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "취준생, 졸업직장 등록자용",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selectedType == true) White.copy(alpha = 0.8f) else Gray_01
                            )
                        }
                    }

                    // 기업회원 카드
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .shadow(
                                elevation = if (selectedType == false) 12.dp else 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                clip = false
                            )
                            .background(
                                color = if (selectedType == false) Main_Navy else White,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = if (selectedType == false) 2.dp else 1.5.dp,
                                color = Main_Navy,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                selectedType = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // 아이콘 영역
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        color = if (selectedType == false) White.copy(alpha = 0.2f) else Main_Navy.copy(
                                            alpha = 0.1f
                                        ),
                                        shape = RoundedCornerShape(40.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // 빌딩 아이콘
                                Text(
                                    text = "🏢",
                                    fontSize = 40.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "기업회원",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedType == false) White else Main_Navy
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "채용을 위한 기업용",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selectedType == false) White.copy(alpha = 0.8f) else Gray_01
                            )
                        }
                    }
                }
            }

            // 다음 버튼
            if (selectedType != null) {
                Button(
                    onClick = {
                        if (selectedType == true) {
                            onGeneralUserSignUpClick()
                        } else {
                            onCompanyUserSignUpClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Main_Navy)
                ) {
                    Text(
                        text = "다음",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}