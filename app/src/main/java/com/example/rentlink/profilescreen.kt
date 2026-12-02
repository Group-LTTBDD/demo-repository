package com.example.rentlink

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.local.FavoriteRepository
import com.google.firebase.auth.FirebaseAuth

private val CardBorder = Color(0xFFDDE6E0)

// Tab "Cá nhân": hồ sơ (Firestore), tiện ích (có mục Yêu thích) và đăng xuất
@Composable
fun ProfileScreen(onOpenFavorites: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val favRepo = remember { FavoriteRepository(context) }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var favCount by remember { mutableIntStateOf(0) }

    // Mục chưa làm: báo cho người dùng biết
    val comingSoon = {
        Toast.makeText(context, "Tính năng đang được phát triển", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onLogout()
            return@LaunchedEffect
        }
        favCount = favRepo.count(uid)
        UserRepository.loadProfile(
            uid,
            onSuccess = { profile = it; loading = false },
            onError = { failed = true; loading = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Hồ sơ", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)

        // Thẻ thông tin người dùng
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    loading -> CircularProgressIndicator(color = Green)
                    failed -> Text("Không tải được thông tin, hãy kiểm tra kết nối mạng", color = Color.Gray)
                    profile == null -> Text("Chưa có thông tin hồ sơ", color = Color.Gray)
                    else -> {
                        val p = profile!!
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(56.dp).background(SoftGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    p.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                    color = Green, fontWeight = FontWeight.Bold, fontSize = 22.sp
                                )
                            }
                            Column {
                                Text(p.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                Text(p.email, fontSize = 13.sp, color = Color.Gray)
                            }
                        }
                        Text("✓ Số điện thoại đã xác minh · ${p.phone}", fontSize = 13.sp, color = Green)
                    }
                }
            }
        }

        Text("Tiện ích", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = DarkText)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column {
                MenuItem(Icons.Outlined.DateRange, "Đơn đang chờ xác nhận", "Theo dõi yêu cầu thuê", comingSoon)
                HorizontalDivider(color = CardBorder)
                MenuItem(Icons.Outlined.Notifications, "Thông báo", "Cập nhật đơn thuê và hoạt động", comingSoon)
                HorizontalDivider(color = CardBorder)
                MenuItem(
                    Icons.Outlined.FavoriteBorder, "Yêu thích",
                    if (favCount == 0) "Sản phẩm đã thích" else "$favCount sản phẩm đã thích",
                    onOpenFavorites
                )
                HorizontalDivider(color = CardBorder)
                MenuItem(Icons.Outlined.Info, "Trợ giúp", "Hỗ trợ và giải đáp", comingSoon)
            }
        }

        OutlineButton("Đăng xuất") {
            FirebaseAuth.getInstance().signOut()
            onLogout()
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MenuItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = DarkText)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}
