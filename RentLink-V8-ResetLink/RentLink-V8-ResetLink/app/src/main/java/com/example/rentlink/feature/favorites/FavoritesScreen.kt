package com.example.rentlink.feature.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.ProductImage as AsyncImage
import com.example.rentlink.data.model.Product
import com.example.rentlink.feature.booking.RentCard
import com.example.rentlink.feature.booking.RentDark
import com.example.rentlink.feature.booking.RentGreen
import com.example.rentlink.feature.booking.RentLight
import com.example.rentlink.feature.booking.RentPage
import com.example.rentlink.feature.booking.daily
import com.example.rentlink.feature.booking.money
import com.example.rentlink.local.FavoriteRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// Danh sách sản phẩm đã thả tim, đọc từ SQLite (xem được cả khi mất mạng).
@Composable
fun FavoritesScreen(onBack: () -> Unit, onProductClick: (Product) -> Unit) {
    val context = LocalContext.current
    val repo = remember { FavoriteRepository(context) }
    val uid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "guest" }
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<Product>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        items = repo.getAll(uid)
        loaded = true
    }

    RentPage("Yêu thích", onBack) {
        if (loaded && items.isEmpty()) {
            Text(
                "Bạn chưa lưu sản phẩm nào. Mở một sản phẩm và bấm biểu tượng trái tim để lưu lại.",
                color = Color.Gray
            )
        } else if (items.isNotEmpty()) {
            Text("${items.size} sản phẩm đã thích", color = Color.Gray, fontSize = 13.sp)
        }

        items.forEach { p ->
            RentCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onProductClick(p) },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = p.image.ifBlank { null },
                        contentDescription = p.name,
                        modifier = Modifier
                            .size(76.dp)
                            .background(RentLight, RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold, color = RentDark)
                        Text(money(daily(p)) + "/ngày", color = RentGreen, fontWeight = FontWeight.Medium)
                        if (p.ownerName.isNotBlank()) {
                            Text("Chủ đồ: ${p.ownerName}", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    // Bấm trái tim để bỏ khỏi danh sách yêu thích
                    IconButton(onClick = {
                        scope.launch {
                            repo.remove(uid, p)
                            items = repo.getAll(uid)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Bỏ yêu thích",
                            tint = Color.Red
                        )
                    }
                }
            }
        }
    }
}
