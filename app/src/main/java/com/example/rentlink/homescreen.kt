package com.example.rentlink

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

data class SampleItem(val title: String, val price: String, val owner: String)

private val sampleItems = listOf(
    SampleItem("Máy ảnh Canon EOS M50", "150.000đ/ngày", "Linh"),
    SampleItem("Lều cắm trại 4 người", "80.000đ/ngày", "Minh"),
    SampleItem("Khoan pin Bosch", "60.000đ/ngày", "Hùng"),
    SampleItem("Loa kéo karaoke", "120.000đ/ngày", "Trang")
)

// Nội dung tab Trang chủ. KHÔNG tự có thanh dưới: thanh điều hướng do AppNavHost lo.
@Composable
fun HomeScreen(onOpenSearch: () -> Unit) {
    var name by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserRepository.loadProfile(uid, onSuccess = { name = it?.name.orEmpty() }, onError = {})
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Bg),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (name.isBlank()) "Xin chào" else "Xin chào, $name",
                    fontSize = 26.sp, fontWeight = FontWeight.Bold, color = DarkText
                )
                Text("Hôm nay bạn muốn thuê gì?", color = Color.Gray)
            }
        }
        // Chạm vào ô tìm kiếm -> sang tab Khám phá (màn tìm kiếm của nhóm)
        item {
            Row(
                Modifier.fillMaxWidth().height(56.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = Color.Gray)
                Spacer(Modifier.width(12.dp))
                Text("Tìm đồ để thuê", color = Color.Gray)
            }
        }
        item {
            Text("Gần bạn", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = DarkText)
        }
        items(sampleItems) { ItemCard(it) }
    }
}

@Composable
private fun ItemCard(item: SampleItem) {
    Column(
        Modifier.fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Box(
            Modifier.fillMaxWidth().height(120.dp)
                .background(SoftGreen, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { Text("Ảnh", color = Green) }
        Spacer(Modifier.height(10.dp))
        Text(item.title, fontWeight = FontWeight.SemiBold, color = DarkText)
        Text(item.price, color = Green, fontSize = 14.sp)
        Text("Chủ đồ: ${item.owner}", color = Color.Gray, fontSize = 13.sp)
    }
}