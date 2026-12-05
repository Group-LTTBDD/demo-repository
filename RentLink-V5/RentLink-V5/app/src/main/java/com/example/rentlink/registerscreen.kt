package com.example.rentlink

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(onBack: () -> Unit, onCreate: (phoneDigits: String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var agree by remember { mutableStateOf(false) }

    val phoneDigits = phone.filter { it.isDigit() }
    val emailOk = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passOk =
        password.length >= 8 && password.any { it.isLetter() } && password.any { it.isDigit() }
    val valid = name.isNotBlank() && emailOk && phoneDigits.length in 9..11 && passOk && agree

    Column(
        Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text(
            "Tạo tài khoản RentLink",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Text("Thuê đồ bạn cần, cho thuê đồ bạn có", color = Color.Gray)

        AppTextField("Họ và tên", name, { name = it })
        AppTextField("Email", email, { email = it }, Icons.Default.Email, KeyboardType.Email)
        AppTextField(
            "Số điện thoại",
            phone,
            { phone = it },
            Icons.Default.Phone,
            KeyboardType.Phone
        )
        AppTextField("Mật khẩu", password, { password = it }, isPassword = true)
        Text("Ít nhất 8 ký tự, gồm chữ và số.", color = Color.Gray, fontSize = 13.sp)

        Row(verticalAlignment = Alignment.Top) {
            Checkbox(checked = agree, onCheckedChange = { agree = it })
            Text(
                "Tôi đồng ý với Điều khoản sử dụng và Chính sách riêng tư.",
                modifier = Modifier.padding(top = 12.dp),
                fontSize = 14.sp
            )
        }

        PrimaryButton("Tạo tài khoản", enabled = valid) {
            SignupDraft.name = name.trim()
            SignupDraft.email = email.trim()
            SignupDraft.password = password
            onCreate(phoneDigits)
        }

        InfoCard(
            "Linh hoạt theo nhu cầu",
            "Tìm đồ để thuê hoặc đăng những món đồ bạn ít sử dụng cho người khác thuê"
        )
    }
}
