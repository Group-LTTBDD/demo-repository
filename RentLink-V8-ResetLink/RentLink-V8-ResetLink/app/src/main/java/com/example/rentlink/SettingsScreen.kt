package com.example.rentlink

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import com.google.firebase.auth.FirebaseAuth

private val CardBorder = Color(0xFFDDE6E0)

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onHelp: () -> Unit = {}
) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    // Giá trị gốc để so sánh xem có thay đổi gì chưa
    var originalName by remember { mutableStateOf("") }
    val notificationPrefs = remember { context.getSharedPreferences("rentlink_settings", 0) }
    var originalNotification by remember(uid) { mutableStateOf(notificationPrefs.getBoolean("notification_$uid", true)) }

    // Giá trị tạm thời đang chỉnh sửa trên giao diện (chỉ áp dụng khi bấm "Lưu")
    var draftName by remember { mutableStateOf("") }
    var draftAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var draftNotification by remember(uid) { mutableStateOf(originalNotification) }

    // Kiểm tra xem người dùng đã thay đổi thông tin nào chưa
    val hasChanges = remember(
        draftName, originalName,
        draftAvatarUri,
        draftNotification, originalNotification
    ) {
        draftName.trim() != originalName.trim() ||
                draftAvatarUri != null ||
                draftNotification != originalNotification
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            draftAvatarUri = uri
        }
    }

    LaunchedEffect(uid) {
        if (uid == null) {
            onLogout()
            return@LaunchedEffect
        }
        UserRepository.loadProfile(
            uid,
            onSuccess = { loadedProfile ->
                profile = loadedProfile
                if (loadedProfile != null) {
                    originalName = loadedProfile.name
                    draftName = loadedProfile.name
                }
                loading = false
            },
            onError = {
                loading = false
            }
        )
    }

    // Hàm lưu toàn bộ thay đổi
    fun saveAllChanges() {
        if (!hasChanges || saving || uid == null) return
        saving = true

        notificationPrefs.edit().putBoolean("notification_$uid", draftNotification).apply()
        originalNotification = draftNotification

        val trimmedName = draftName.trim().ifBlank { originalName }
        val nameChanged = trimmedName != originalName
        val avatarUri = draftAvatarUri

        fun toast(vi: String, en: String) =
            Toast.makeText(context, AppLanguage.tr(vi, en), Toast.LENGTH_SHORT).show()

        fun saveNameThenFinish() {
            if (!nameChanged) {
                saving = false
                toast("Đã lưu thay đổi", "Changes saved")
                return
            }
            val addr = profile?.address ?: "Quận 3, TP.HCM"
            UserRepository.updateProfile(uid, trimmedName, addr) { ok ->
                saving = false
                if (ok) {
                    originalName = trimmedName
                    draftName = trimmedName
                    profile = profile?.copy(name = trimmedName)
                    toast("Đã lưu thay đổi", "Changes saved")
                } else toast("Lỗi lưu dữ liệu, thử lại sau", "Failed to save changes")
            }
        }

        if (avatarUri != null) {
            UserRepository.encodeAvatar(context, avatarUri) { dataUri ->
                if (dataUri == null) {
                    saving = false
                    toast("Không xử lý được ảnh", "Failed to process image")
                    return@encodeAvatar
                }
                UserRepository.updateAvatarUrl(uid, dataUri) { ok ->
                    if (ok) {
                        profile = profile?.copy(avatarUrl = dataUri)
                        draftAvatarUri = null
                        saveNameThenFinish()
                    } else {
                        saving = false
                        toast("Lỗi lưu dữ liệu, thử lại sau", "Failed to save changes")
                    }
                }
            }
        } else {
            saveNameThenFinish()
        }
    }

    Scaffold(
        containerColor = Bg,
        // Thanh tiêu đề cố định trên cùng có nút Back và nút Lưu nhanh
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = AppLanguage.tr("Quay lại", "Back"),
                        tint = DarkText
                    )
                }

                if (hasChanges) {
                    TextButton(
                        onClick = { saveAllChanges() },
                        enabled = !saving
                    ) {
                        Text(
                            text = if (saving) AppLanguage.tr("Đang lưu...", "Saving...")
                            else AppLanguage.tr("Lưu", "Save"),
                            color = Green,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        // Nút Lưu cố định ở cạnh dưới màn hình (sáng xanh khi có thay đổi)
        bottomBar = {
            Surface(
                color = Bg,
                shadowElevation = if (hasChanges) 6.dp else 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { saveAllChanges() },
                        enabled = hasChanges && !saving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFD5E2DC),
                            disabledContentColor = Color(0xFF7D9389)
                        )
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = AppLanguage.tr("Lưu thay đổi", "Save changes"),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tiêu đề & Mô tả
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = AppLanguage.tr("Cài đặt", "Settings"),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Text(
                    text = AppLanguage.tr(
                        "Thông tin tài khoản và tùy chọn của bạn.",
                        "Your account information and preferences."
                    ),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            // THẺ TÀI KHOẢN
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = AppLanguage.tr("Tài khoản", "Account"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    if (loading) {
                        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Green)
                        }
                    } else {
                        val p = profile ?: UserProfile("Người dùng Rentlink", "user@rentlink.vn", "090 123 4567")

                        // Khu vực Avatar
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clickable { imagePickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                val imageModel: Any? = draftAvatarUri ?: p.avatarUrl?.takeIf { it.isNotBlank() }
                                if (imageModel != null) {
                                    AvatarImage(
                                        model = imageModel,
                                        contentDescription = "Avatar",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(SoftGreen)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(SoftGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = draftName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Green
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Green, CircleShape)
                                        .padding(5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Text(
                                text = AppLanguage.tr("Chỉnh sửa ảnh đại diện", "Change profile photo"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Green,
                                modifier = Modifier.clickable { imagePickerLauncher.launch("image/*") }
                            )
                        }

                        AccountFieldRow(
                            label = AppLanguage.tr("Họ và tên", "Full name"),
                            value = draftName.ifBlank { p.name },
                            editable = true,
                            onClick = { showEditNameDialog = true }
                        )

                        AccountFieldRow(
                            label = AppLanguage.tr("Email đăng ký", "Registered email"),
                            value = p.email.ifBlank { AppLanguage.tr("Chưa cập nhật", "Not updated") }
                        )

                        AccountFieldRow(
                            label = AppLanguage.tr("Số điện thoại đã xác minh", "Verified phone number"),
                            value = p.phone.ifBlank { AppLanguage.tr("Chưa cập nhật", "Not updated") }
                        )

                        Text(
                            text = AppLanguage.tr(
                                "Ảnh đại diện và thông tin liên hệ dùng cho các đơn thuê của bạn.",
                                "Profile photo and contact info are used for your rental orders."
                            ),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // THẺ THÔNG BÁO
            SettingsOptionCard(
                icon = Icons.Outlined.Notifications,
                title = AppLanguage.tr("Thông báo", "Notifications"),
                subtitle = if (draftNotification)
                    AppLanguage.tr("Đang bật thông báo đơn thuê", "Rental notifications enabled")
                else
                    AppLanguage.tr("Đã tắt thông báo", "Notifications disabled"),
                trailing = {
                    Switch(
                        checked = draftNotification,
                        onCheckedChange = { draftNotification = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Green
                        )
                    )
                },
                onClick = { draftNotification = !draftNotification }
            )

            // THẺ BẢO MẬT
            SettingsOptionCard(
                icon = Icons.Outlined.Lock,
                title = AppLanguage.tr("Bảo mật & Mật khẩu", "Security & Password"),
                subtitle = AppLanguage.tr("Đổi mật khẩu và xác minh 2 lớp", "Change password and 2FA"),
                onClick = {
                    val email = profile?.email
                    if (!email.isNullOrBlank()) {
                        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        Toast.makeText(
                            context,
                            AppLanguage.tr("Đã gửi liên kết đổi mật khẩu tới $email", "Password reset link sent to $email"),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )

            // THẺ TRỢ GIÚP
            SettingsOptionCard(
                icon = Icons.Outlined.HelpOutline,
                title = AppLanguage.tr("Trợ giúp", "Help & Support"),
                subtitle = AppLanguage.tr("Hỗ trợ và giải đáp", "Help center and FAQs"),
                onClick = onHelp
            )

            // NÚT ĐĂNG XUẤT
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutConfirmDialog = true },
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppLanguage.tr("Đăng xuất", "Log out"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD32F2F)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // DIALOG SỬA TÊN (Cập nhật vào draftName, chờ bấm nút Lưu)
    if (showEditNameDialog) {
        var tempName by remember { mutableStateOf(draftName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    AppLanguage.tr("Cập nhật họ và tên", "Update full name"),
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text(AppLanguage.tr("Họ và tên", "Full name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempName.isNotBlank()) {
                        draftName = tempName.trim()
                        showEditNameDialog = false
                    }
                }) {
                    Text(AppLanguage.tr("Xong", "Done"), color = Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(AppLanguage.tr("Hủy", "Cancel"), color = Color.Gray)
                }
            }
        )
    }

    // DIALOG XÁC NHẬN ĐĂNG XUẤT
    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = Color.White,
            title = { Text(AppLanguage.tr("Đăng xuất", "Log out"), fontWeight = FontWeight.Bold, color = DarkText) },
            text = {
                Text(
                    AppLanguage.tr(
                        "Bạn có chắc chắn muốn đăng xuất khỏi tài khoản Rentlink không?",
                        "Are you sure you want to log out of your Rentlink account?"
                    ),
                    color = Color.DarkGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirmDialog = false
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                }) {
                    Text(AppLanguage.tr("Đăng xuất", "Log out"), color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text(AppLanguage.tr("Ở lại", "Stay"), color = Color.Gray)
                }
            }
        )
    }
}

@Composable
private fun AccountFieldRow(
    label: String,
    value: String,
    editable: Boolean = false,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = editable, onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DarkText)
        }
        if (editable) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = Green,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SettingsOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        }
    }
}