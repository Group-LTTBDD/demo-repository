package com.example.rentlink

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val emailOk = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    Column(
        Modifier.fillMaxSize().background(Bg).padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text("Quên mật khẩu?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Text(
            "Nhập email đã đăng ký. Chúng tôi sẽ gửi liên kết để bạn đặt lại mật khẩu.",
            color = Color.Gray
        )
        AppTextField("Email", email, { email = it }, Icons.Default.Email, KeyboardType.Email)

        message?.let {
            Text(it, color = if (isError) Color(0xFFD32F2F) else Green, fontSize = 13.sp)
        }

        PrimaryButton(
            if (loading) "Đang gửi..." else "Gửi liên kết đặt lại mật khẩu",
            enabled = emailOk && !loading
        ) {
            loading = true
            message = null
            FirebaseAuth.getInstance().sendPasswordResetEmail(email.trim())
                .addOnCompleteListener { task ->
                    loading = false
                    isError = !task.isSuccessful
                    message = if (task.isSuccessful)
                        "Nếu email đã đăng ký, bạn sẽ nhận được liên kết trong ít phút. Nhớ kiểm tra cả thư mục Spam."
                    else "Không gửi được: ${task.exception?.localizedMessage}"
                }
        }
        OutlineButton("Quay lại đăng nhập", onClick = onBack)
    }
}