package com.example.rentlink

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import android.util.Log
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onForgot: () -> Unit,
    onRegister: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val valid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && password.isNotEmpty()

    fun login() {
        loading = true
        error = null
        Log.d("LoginScreen", "bắt đầu đăng nhập: ${email.trim()}")
        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                loading = false
                if (task.isSuccessful) {
                    Log.d("LoginScreen", "đăng nhập OK, uid=${task.result?.user?.uid}")
                    onSuccess()
                } else {
                    Log.e("LoginScreen", "đăng nhập lỗi", task.exception)
                    error = when (task.exception) {
                        is FirebaseAuthInvalidUserException,
                        is FirebaseAuthInvalidCredentialsException -> "Email hoặc mật khẩu không đúng"
                        is FirebaseNetworkException -> "Không có kết nối mạng"
                        else -> "Đăng nhập thất bại: ${task.exception?.localizedMessage}"
                    }
                }
            }
    }

    Column(
        Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text("Mừng bạn trở lại", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Text("Mọi nhu cầu thuê và cho thuê, ngay trên RentLink", color = Color.Gray)

        Box(
            Modifier.size(64.dp).background(SoftGreen, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Link, null, tint = Green) }

        AppTextField("Email", email, { email = it }, Icons.Default.Email, KeyboardType.Email)
        AppTextField("Mật khẩu", password, { password = it }, isPassword = true)

        TextButton(onClick = onForgot, contentPadding = PaddingValues(0.dp)) {
            Text("Quên mật khẩu?", color = Green, fontWeight = FontWeight.SemiBold)
        }

        error?.let { Text(it, color = Color(0xFFD32F2F), fontSize = 13.sp) }

        PrimaryButton(if (loading) "Đang đăng nhập..." else "Đăng nhập", enabled = valid && !loading) { login() }
        OutlineButton("Chưa có tài khoản? Đăng ký", onClick = onRegister)
        InfoCard(
            "Linh hoạt theo nhu cầu",
            "Tìm đồ để thuê hoặc đăng những món đồ bạn ít sử dụng cho người khác thuê"
        )
    }
}