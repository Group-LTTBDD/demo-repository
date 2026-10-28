package com.example.rentlink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NewPasswordScreen(onDone: () -> Unit) {
    var pass by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    val ok = pass.length >= 8 && pass.any { it.isLetter() } && pass.any { it.isDigit() } && pass == again

    Column(
        Modifier.fillMaxSize().background(Bg).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Text("Đặt mật khẩu mới", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
        AppTextField("Mật khẩu mới", pass, { pass = it }, isPassword = true)
        AppTextField("Nhập lại mật khẩu", again, { again = it }, isPassword = true)
        Text("Ít nhất 8 ký tự, gồm chữ và số.", color = Color.Gray, fontSize = 13.sp)
        if (again.isNotEmpty() && pass != again) Text("Mật khẩu nhập lại chưa khớp", color = Color(0xFFD32F2F), fontSize = 13.sp)
        // TODO: gọi backend đổi mật khẩu ở đây rồi mới onDone()
        PrimaryButton("Đổi mật khẩu", enabled = ok, onClick = onDone)
    }
}