package com.example.rentlink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
@Composable
fun WelcomeScreen(onStart: () -> Unit, onLogin: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Text("rentlink", fontSize = 28.sp, color = Green, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(16.dp))
        Image(
            painter = painterResource(R.drawable.anh1),
            contentDescription = "Ảnh minh họa RentLink",
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(20.dp))
        Text("THUÊ DỄ DÀNG — CHIA SẺ TIỆN LỢI", color = Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Đồ bạn cần,\nngay quanh bạn",
            fontSize = 34.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Spacer(Modifier.height(20.dp))
        InfoCard(
            "Kết nối giữa người thuê và người cho thuê",
            "RentLink là nền tảng trung gian giúp bạn tìm kiếm, cho thuê và quản lý giao dịch thuận tiện trong cùng một ứng dụng"
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Bắt đầu khám phá RentLink", onClick = onStart)
        Spacer(Modifier.height(12.dp))
        OutlineButton("Đã có tài khoản? Đăng nhập", onClick = onLogin)
    }
}