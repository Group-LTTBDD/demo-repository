package com.example.rentlink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit, onSend: (phoneDigits: String) -> Unit) {
    var phone by remember { mutableStateOf("") }
    val digits = phone.filter { it.isDigit() }

    Column(
        Modifier.fillMaxSize().background(Bg).padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text("Quên mật khẩu?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Text("Nhập số điện thoại đã đăng ký. Chúng tôi sẽ gửi mã OTP qua tin nhắn SMS.", color = Color.Gray)
        AppTextField("Số điện thoại", phone, { phone = it }, Icons.Default.Phone, KeyboardType.Phone)
        PrimaryButton("Gửi mã OTP", enabled = digits.length in 9..11) { onSend(digits) }
        OutlineButton("Quay lại đăng nhập", onClick = onBack)
    }
}