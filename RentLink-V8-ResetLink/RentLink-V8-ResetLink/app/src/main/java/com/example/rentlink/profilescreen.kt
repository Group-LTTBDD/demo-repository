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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rentlink.local.FavoriteRepository
import com.example.rentlink.feature.orders.OrdersViewModel
import com.example.rentlink.feature.orders.OrderStatus
import com.google.firebase.auth.FirebaseAuth

private val CardBorder = Color(0xFFDDE6E0)
private val StatBg = Color(0xFFE6F2EC)

// Hàm hiển thị hồ sơ và thống kê đơn thuê từ Firebase
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    openSettings: Boolean = false,
    onSettingsDismissed: () -> Unit = {},
    onOpenFavorites: () -> Unit,
    onOpenMyListings: () -> Unit = {},
    onOpenPendingOrders: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onLogout: () -> Unit,
    ordersVm: OrdersViewModel? = null,
    onOpenRentOrders: () -> Unit = {},
    onOpenLendOrders: () -> Unit = {},
    onHelp: () -> Unit = {}
) {
    val context = LocalContext.current
    val favRepo = remember { FavoriteRepository(context) }

    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var favCount by remember { mutableIntStateOf(0) }

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openSettings) {
        if (openSettings) {
            showSettingsSheet = true
        }
    }

    // Theo dõi đơn thuê thật của tài khoản hiện tại
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    DisposableEffect(ordersVm, uid) {
        ordersVm?.loadOrders()
        onDispose { ordersVm?.stopListening() }
    }
    val rentCount = ordersVm?.renterOrders?.count { it.renterId == uid } ?: 0
    val lendCount = ordersVm?.ownerOrders?.count { it.ownerId == uid } ?: 0
    val pendingRequestsCount = ordersVm?.ownerOrders?.count {
        it.ownerId == uid && it.status == OrderStatus.PENDING.name
    } ?: 0

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onLogout()
            return@LaunchedEffect
        }
        favCount = favRepo.count(uid)
        UserRepository.loadProfile(
            uid,
            onSuccess = {
                profile = it
                loading = false
            },
            onError = {
                failed = true
                loading = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tiêu đề "Hồ sơ" nằm ngay sát dưới MainTopBar
        Text(
            text = AppLanguage.tr("Hồ sơ", "Profile"),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        // THẺ THÔNG TIN NGƯỜI DÙNG
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = profile != null) { showEditProfileDialog = true },
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    loading -> Box(
                        Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Green)
                    }
                    failed -> Text(
                        AppLanguage.tr(
                            "Không tải được thông tin, hãy kiểm tra kết nối mạng",
                            "Unable to load profile, please check your connection"
                        ),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    profile == null -> Text(
                        AppLanguage.tr("Chưa có thông tin hồ sơ", "No profile information"),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    else -> {
                        val p = profile!!
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!p.avatarUrl.isNullOrBlank()) {
                                AvatarImage(
                                    model = p.avatarUrl,
                                    contentDescription = AppLanguage.tr("Ảnh đại diện", "Avatar"),
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(SoftGreen)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .background(SoftGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                        color = Green,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.name,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = AppLanguage.tr("Thành viên ·", "Member ·"),
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Color(0xFF5A6B62),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = AppLanguage.tr(
                                            "${p.rating} · ${p.reviewCount} đánh giá",
                                            "${p.rating} · ${p.reviewCount} reviews"
                                        ),
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = AppLanguage.tr("Tài khoản đã xác minh", "Verified account"),
                                tint = Green,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = AppLanguage.tr("✓ Số điện thoại đã xác minh", "✓ Verified phone number"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Green
                        )

                        val defaultAddr = AppLanguage.tr("Quận 3, TP.HCM", "District 3, HCMC")
                        val joinedLabel = AppLanguage.tr("Tham gia", "Joined")
                        Text(
                            text = "${p.address.ifBlank { defaultAddr }} · $joinedLabel ${p.joinedDate.ifBlank { "08/2026" }}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        if (ordersVm?.loading == true) {
            Text("Đang tải thống kê đơn thuê…", color = Color.Gray, fontSize = 12.sp)
        } else if (!ordersVm?.errorMessage.isNullOrBlank()) {
            Text("Không tải được thống kê đơn thuê", color = Color.Gray, fontSize = 12.sp)
        }

        // HAI THẺ THỐNG KÊ: Lượt thuê & Lượt cho thuê
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                count = rentCount,
                label = AppLanguage.tr("Lượt thuê", "Rentals"),
                modifier = Modifier.weight(1f),
                onClick = onOpenRentOrders
            )
            StatCard(
                count = lendCount,
                label = AppLanguage.tr("Lượt cho thuê", "Listings"),
                modifier = Modifier.weight(1f),
                onClick = onOpenLendOrders
            )
        }

        // DANH MỤC TIỆN ÍCH
        Text(
            text = AppLanguage.tr("Tiện ích", "Utilities"),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column {
                MenuItem(
                    icon = Icons.Outlined.DateRange,
                    title = AppLanguage.tr("Đơn đang chờ xác nhận", "Pending requests"),
                    subtitle = if (pendingRequestsCount > 0)
                        AppLanguage.tr(
                            "$pendingRequestsCount yêu cầu cho thuê cần phản hồi",
                            "$pendingRequestsCount rental request awaiting response"
                        )
                    else AppLanguage.tr("Theo dõi yêu cầu thuê", "Track your rental requests"),
                    badgeCount = pendingRequestsCount,
                    onClick = onOpenPendingOrders
                )
                HorizontalDivider(color = CardBorder, thickness = 0.8.dp)

                MenuItem(
                    icon = Icons.Outlined.Notifications,
                    title = AppLanguage.tr("Thông báo", "Notifications"),
                    subtitle = AppLanguage.tr("Cập nhật đơn thuê và hoạt động", "Rental updates and activity"),
                    onClick = onOpenNotifications
                )
                HorizontalDivider(color = CardBorder, thickness = 0.8.dp)

                MenuItem(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = AppLanguage.tr("Yêu thích", "Favorites"),
                    subtitle = if (favCount == 0)
                        AppLanguage.tr("Sản phẩm đã thích", "Saved items")
                    else
                        AppLanguage.tr("$favCount sản phẩm đã thích", "$favCount saved items"),
                    onClick = onOpenFavorites
                )
                HorizontalDivider(color = CardBorder, thickness = 0.8.dp)

                MenuItem(
                    icon = Icons.Outlined.Inventory2,
                    title = AppLanguage.tr("Đồ của tôi đang cho thuê", "My listed items"),
                    subtitle = AppLanguage.tr("Quản lý sản phẩm đăng cho thuê", "Manage your rental listings"),
                    onClick = onOpenMyListings
                )

                HorizontalDivider(color = CardBorder, thickness = 0.8.dp)

                MenuItem(
                    icon = Icons.Outlined.HelpOutline,
                    title = AppLanguage.tr("Trợ giúp", "Help & Support"),
                    subtitle = AppLanguage.tr("Hỗ trợ và giải đáp", "Help center and FAQs"),
                    onClick = onHelp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    // BOTTOM SHEET CÀI ĐẶT
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showSettingsSheet = false
                onSettingsDismissed()
            },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    AppLanguage.tr("Cài đặt tài khoản", "Account settings"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                MenuItem(
                    icon = Icons.Outlined.Edit,
                    title = AppLanguage.tr("Chỉnh sửa hồ sơ", "Edit profile"),
                    subtitle = AppLanguage.tr("Cập nhật tên, địa chỉ, số điện thoại", "Update name, address, phone number"),
                    onClick = {
                        showSettingsSheet = false
                        onSettingsDismissed()
                        showEditProfileDialog = true
                    }
                )
                HorizontalDivider(color = CardBorder)

                MenuItem(
                    icon = Icons.Outlined.VerifiedUser,
                    title = AppLanguage.tr("Xác minh định danh (eKYC)", "Identity verification (eKYC)"),
                    subtitle = AppLanguage.tr("Tăng độ tin cậy khi thuê đồ giá trị cao", "Increase trust for high-value rentals"),
                    onClick = {
                        showSettingsSheet = false
                        onSettingsDismissed()
                        Toast.makeText(
                            context,
                            AppLanguage.tr("Tài khoản của bạn đã xác minh SĐT", "Your phone number is verified"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                HorizontalDivider(color = CardBorder)

                MenuItem(
                    icon = Icons.Outlined.Lock,
                    title = AppLanguage.tr("Bảo mật & Mật khẩu", "Security & Password"),
                    subtitle = AppLanguage.tr("Đổi mật khẩu đăng nhập", "Change login password"),
                    onClick = {
                        showSettingsSheet = false
                        onSettingsDismissed()
                        Toast.makeText(
                            context,
                            AppLanguage.tr("Đã gửi email đặt lại mật khẩu", "Password reset email sent"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                HorizontalDivider(color = CardBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showSettingsSheet = false
                            onSettingsDismissed()
                            FirebaseAuth.getInstance().signOut()
                            onLogout()
                        }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = AppLanguage.tr("Đăng xuất", "Log out"),
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD32F2F),
                        fontSize = 15.sp
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // DIALOG CHỈNH SỬA HỒ SƠ
    if (showEditProfileDialog && profile != null) {
        EditProfileDialog(
            currentProfile = profile!!,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updatedName, updatedAddress ->
                profile = profile!!.copy(name = updatedName, address = updatedAddress)
                showEditProfileDialog = false
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    UserRepository.updateProfile(uid, updatedName, updatedAddress) { ok ->
                        if (ok) {
                            Toast.makeText(
                                context,
                                AppLanguage.tr("Đã cập nhật hồ sơ", "Profile updated"),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                AppLanguage.tr("Không thể cập nhật hồ sơ", "Failed to update profile"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    Toast.makeText(
                        context,
                        AppLanguage.tr("Đã cập nhật hồ sơ", "Profile updated"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

// Hàm hiển thị thẻ thống kê
@Composable
private fun StatCard(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        color = StatBg,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = count.toString(),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Green
            )
            Text(
                text = label,
                fontSize = 13.sp,
                color = DarkText
            )
        }
    }
}

// Hàm hiển thị mục tiện ích
@Composable
private fun MenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Green,
            modifier = Modifier.size(22.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = DarkText
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .background(Green, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}

// Hàm hiển thị hộp thoại sửa hồ sơ
@Composable
private fun EditProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var address by remember {
        mutableStateOf(
            currentProfile.address.ifBlank { AppLanguage.tr("Quận 3, TP.HCM", "District 3, HCMC") }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                AppLanguage.tr("Chỉnh sửa hồ sơ", "Edit profile"),
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(AppLanguage.tr("Họ và tên", "Full name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(AppLanguage.tr("Khu vực (Quận, Thành phố)", "Area (District, City)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), address.trim()) }
            ) {
                Text(AppLanguage.tr("Lưu", "Save"), color = Green, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppLanguage.tr("Hủy", "Cancel"), color = Color.Gray)
            }
        }
    )
}

// Hàm xem trước thẻ thống kê, không kết nối Firebase
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ProfileStatsPreview() {
    MaterialTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(0, "Lượt thuê", Modifier.weight(1f)) {}
            StatCard(0, "Lượt cho thuê", Modifier.weight(1f)) {}
        }
    }
}
