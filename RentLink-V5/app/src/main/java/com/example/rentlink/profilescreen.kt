package com.example.rentlink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

// Tab "Cá nhân": hồ sơ lấy từ Firestore + đăng xuất
@Composable
fun ProfileScreen(onLogout: () -> Unit, onSettings: () -> Unit = {}) {
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onLogout()
            return@LaunchedEffect
        }
        UserRepository.loadProfile(
            uid,
            onSuccess = { profile = it; loading = false },
            onError = { failed = true; loading = false }
        )
    }

    Column(
        Modifier.fillMaxSize().background(Bg).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            loading -> CircularProgressIndicator(color = Green)
            failed -> Text("Không tải được thông tin, hãy kiểm tra kết nối mạng", color = Color.Gray)
            profile == null -> Text("Chưa có thông tin hồ sơ", color = Color.Gray)
            else -> {
                Text(profile!!.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text(profile!!.email, color = Color.Gray)
                Text(profile!!.phone, color = Color.Gray)
            }
        }
        Spacer(Modifier.height(24.dp))
        OutlineButton("Cài đặt") { onSettings() }
        OutlineButton("Đăng xuất") {
            FirebaseAuth.getInstance().signOut()
            onLogout()
        }
    }
}