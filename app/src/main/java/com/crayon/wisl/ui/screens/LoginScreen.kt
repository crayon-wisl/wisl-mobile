package com.crayon.wisl.ui.screens

import androidx.compose.runtime.Composable
import com.crayon.wisl.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.White

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        // Logo
        Image(
            painter = painterResource(id = R.drawable.ic_wisl_logo),
            contentDescription = "Wisl Logo",
            modifier = Modifier.size(width = 250.dp, height = 169.dp)
        )

        Spacer(modifier = Modifier.height(45.dp))

        // 이메일 입력 필드
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("이메일", color = Gray_01) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                // Border 색상
                focusedBorderColor = Main_Navy,
                unfocusedBorderColor = Main_Navy,

                // 텍스트 색상
                focusedTextColor = Black,
                unfocusedTextColor = Black,

                // 커서 색상
                cursorColor = Main_Navy
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 비밀번호 입력 필드
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("비밀번호", color = Gray_01) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                // Border 색상
                focusedBorderColor = Main_Navy,
                unfocusedBorderColor = Main_Navy,

                // 텍스트 색상
                focusedTextColor = Black,
                unfocusedTextColor = Black,

                // 커서 색상
                cursorColor = Main_Navy
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(48.dp))

        // 로그인 버튼
        Button(
            onClick = { /* 로그인 로직 */ onLoginSuccess() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4A5A6A)
            )
        ) {
            Text(
                text = "로그인",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = White
            )
        }

        // 비밀번호 찾기 / 회원가입
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { /* 비밀번호 찾기 */ }) {
                Text(
                    text = "비밀번호 찾기",
                    color = Gray_01,
                    fontSize = 14.sp
                )
            }

            TextButton(onClick = { /* 회원가입 */ }) {
                Text(
                    text = "회원가입",
                    color = Gray_01,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(76.dp))

        // SNS 계정으로 로그인 구분선
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
            Text(
                text = "SNS 계정으로 로그인",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Gray_01,
                fontSize = 12.sp
            )
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SNS 로그인 버튼들
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Google 로그인
            IconButton(
                onClick = { /* Google 로그인 */ },
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google_logo),
                    contentDescription = "Google Login",
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.width(48.dp))

            // Kakao 로그인
            IconButton(
                onClick = { /* Kakao 로그인 */ },
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kakao_logo),
                    contentDescription = "Kakao Login",
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.width(48.dp))

            // Naver 로그인
            IconButton(
                onClick = { /* Naver 로그인 */ },
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_naver_logo),
                    contentDescription = "Naver Login",
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}