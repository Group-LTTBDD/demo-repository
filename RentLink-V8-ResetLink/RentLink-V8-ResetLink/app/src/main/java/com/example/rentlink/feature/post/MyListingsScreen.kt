package com.example.rentlink.feature.post

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

private const val MAX_EDIT_PHOTOS = 10

// Hàm chọn bài đăng và chỉnh sửa bằng giao diện sẵn có
@Composable
fun MyListingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    var rows by remember(uid) { mutableStateOf<List<Pair<String, RentalListing>>?>(null) }
    var loading by remember(uid) { mutableStateOf(true) }
    var selected by remember(uid) { mutableStateOf<String?>(null) }
    var draft by remember(uid) { mutableStateOf(EditableRentalListing()) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }

    val openPhotoPicker = rememberPhotoPickerLauncher(
        maxItems = MAX_EDIT_PHOTOS,
        currentCount = draft.photos.size
    ) { newUris ->
        val updated = (draft.photos + newUris).distinct().take(MAX_EDIT_PHOTOS)
        draft = draft.copy(photos = updated)
    }

    val openCamera = rememberCameraWithPermissionLauncher(
        onPhotoCaptured = { capturedUri ->
            if (draft.photos.size < MAX_EDIT_PHOTOS) {
                val updated = (draft.photos + capturedUri).distinct()
                draft = draft.copy(photos = updated)
            }
        },
        onPermissionDenied = {
            showPermissionDialog = true
        }
    )

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Cần cấp quyền truy cập") },
            text = {
                Text("Để chụp ảnh sản phẩm, vui lòng cấp quyền Camera trong Cài đặt ứng dụng.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        openAppSettings(context)
                    }
                ) {
                    Text("Mở Cài đặt")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    LaunchedEffect(uid, refresh) {
        loading = true
        if (uid.isBlank()) {
            loading = false
            error = "Bạn chưa đăng nhập"
        } else {
            ListingRepository.mine(uid) { result ->
                rows = result
                loading = false
                error = if (result == null) "Không tải được bài đăng" else ""
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        TextButton(
            enabled = !saving,
            onClick = {
                if (selected != null) selected = null else onBack()
            }
        ) {
            Text("Quay lại")
        }

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        val id = selected
        if (id != null) {
            EditRentalListingScreen(
                value = draft,
                onValueChange = { draft = it },
                onAddPhotos = openPhotoPicker,
                onTakePhoto = openCamera,
                onRemovePhoto = { uri: Uri ->
                    draft = draft.copy(photos = draft.photos.filterNot { it == uri })
                },
                onSetCoverPhoto = { index: Int ->
                    if (index in 1 until draft.photos.size) {
                        val mutable = draft.photos.toMutableList()
                        val chosen = mutable.removeAt(index)
                        mutable.add(0, chosen)
                        draft = draft.copy(photos = mutable)
                    }
                },
                saving = saving,
                onSave = { edited ->
                    if (!saving) {
                        saving = true
                        val updatedListing = edited.toRentalListing()
                        ListingRepository.update(id, uid, updatedListing) { ok ->
                            saving = false
                            if (ok) {
                                selected = null
                                refresh++
                            } else {
                                error = "Không lưu được thay đổi"
                            }
                        }
                    }
                }
            )
        } else if (loading) {
            CircularProgressIndicator(Modifier.padding(16.dp))
        } else {
            ListingChoices(
                rows = rows.orEmpty(),
                onRetry = { refresh++ },
                onSelect = { pair ->
                    selected = pair.first
                    draft = pair.second.toEditableListing()
                    error = ""
                }
            )
        }
    }
}

private fun RentalListing.toEditableListing(): EditableRentalListing = EditableRentalListing(
    photos = photos,
    name = name,
    category = category,
    description = description,
    condition = condition,
    tested = tested,
    accessories = accessories,
    dailyPrice = dailyPrice,
    deposit = deposit,
    area = area,
    meetingPoint = meetingPoint,
    deliveryMethod = deliveryMethod,
    availableFrom = availableFrom,
    availableUntil = availableUntil,
    pickupHours = pickupHours,
    confirmed = confirmed
)

private fun EditableRentalListing.toRentalListing(): RentalListing = RentalListing(
    photos = photos,
    name = name,
    category = category,
    description = description,
    condition = condition,
    tested = tested,
    accessories = accessories,
    dailyPrice = dailyPrice,
    deposit = deposit,
    area = area,
    meetingPoint = meetingPoint,
    deliveryMethod = deliveryMethod,
    availableFrom = availableFrom,
    availableUntil = availableUntil,
    pickupHours = pickupHours,
    confirmed = confirmed
)

// Hàm hiển thị danh sách bài đăng
@Composable
private fun ListingChoices(
    rows: List<Pair<String, RentalListing>>,
    onRetry: () -> Unit,
    onSelect: (Pair<String, RentalListing>) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Đồ của tôi đang cho thuê", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onRetry) { Text("Tải lại") }
        }
        if (rows.isEmpty()) {
            item { Text("Chưa có bài đăng để hiển thị") }
        }
        items(rows, key = { it.first }) { pair ->
            OutlinedCard(onClick = { onSelect(pair) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(pair.second.name)
                    Text("${pair.second.dailyPrice} đ/ngày")
                    Text("Chỉnh sửa bài đăng")
                }
            }
        }
    }
}

// Hàm xem trước danh sách bài đăng
@Preview(showBackground = true)
@Composable
private fun MyListingsPreview() {
    MaterialTheme {
        ListingChoices(
            rows = listOf("demo" to RentalListing(name = "Máy chiếu", dailyPrice = "150000")),
            onRetry = {},
            onSelect = {}
        )
    }
}