package com.example.rentlink.feature.post

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.material3.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.google.firebase.auth.FirebaseAuth

// Số lượng ảnh tối đa của một bài đăng
private const val MAX_PHOTOS = 10

// Hàm hiển thị màn hình đăng đồ cho thuê
@Composable
fun PostListingScreen(
    onPosted: () -> Unit
) {

    val context = LocalContext.current

    // Thông tin bài đăng
    var listing by remember {
        mutableStateOf(RentalListing.blank())
    }

    // Trạng thái lưu bài đăng
    var saving by remember {
        mutableStateOf(false)
    }

    // ==============================
    // BẢN NHÁP (SQLite)
    // ==============================
    val draftRepo = remember { DraftRepository(context) }
    val draftUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "guest" }
    val draftScope = rememberCoroutineScope()
    var draftLoaded by remember { mutableStateOf(false) }

    // Mở màn hình: khôi phục bản nháp gần nhất (nếu có)
    LaunchedEffect(Unit) {
        draftRepo.load(draftUid)?.let {
            listing = it
            Toast.makeText(context, "Đã khôi phục bản nháp của bạn", Toast.LENGTH_SHORT).show()
        }
        draftLoaded = true
    }

    // Tự lưu nháp sau khi ngừng gõ 0,6 giây
    LaunchedEffect(listing, draftLoaded) {
        if (draftLoaded) {
            delay(600)
            draftRepo.saveOrClear(draftUid, listing)
        }
    }

    // Danh sách ảnh đã chọn
    var selectedPhotos by remember {
        mutableStateOf<List<Uri>>(emptyList())
    }

    // Trạng thái hộp thoại cấp quyền
    var showPermissionDialog by remember {
        mutableStateOf(false)
    }

    // ==============================
    // TÍCH HỢP CHỨC NĂNG ẢNH
    // ==============================

    // Mở bộ sưu tập ảnh
    val openPhotoPicker = rememberPhotoPickerLauncher(
        maxItems = MAX_PHOTOS,
        currentCount = selectedPhotos.size
    ) { newUris ->

        selectedPhotos = (selectedPhotos + newUris)
            .distinct()
            .take(MAX_PHOTOS)
    }

    // Mở máy ảnh để chụp sản phẩm
    val openCamera = rememberCameraWithPermissionLauncher(
        onPhotoCaptured = { capturedUri ->

            if (selectedPhotos.size < MAX_PHOTOS) {

                selectedPhotos =
                    (selectedPhotos + capturedUri).distinct()
            }
        },

        onPermissionDenied = {
            showPermissionDialog = true
        }
    )

    // Hộp thoại khi chưa cấp quyền máy ảnh
    if (showPermissionDialog) {

        AlertDialog(
            onDismissRequest = {
                showPermissionDialog = false
            },

            title = {
                Text("Cần cấp quyền truy cập")
            },

            text = {
                Text(
                    "Vui lòng cấp quyền sử dụng máy ảnh " +
                            "trong Cài đặt ứng dụng."
                )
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

                TextButton(
                    onClick = {
                        showPermissionDialog = false
                    }
                ) {
                    Text("Đóng")
                }
            }
        )
    }

    // Lấy ảnh đầu tiên làm ảnh bìa
    val coverPainter = if (selectedPhotos.isNotEmpty()) {

        rememberPhotoPainter(
            uri = selectedPhotos.first()
        )

    } else {

        ColorPainter(Color(0xFFBFD8D2))
    }

    // ==============================
    // KẾT NỐI GIAO DIỆN ĐĂNG ĐỒ
    // ==============================

    EditRentalListingScreen(

        value = listing,

        onValueChange = {
            listing = it
        },

        // Hiển thị ảnh bìa
        cover = coverPainter,

        // Giữ tham số cũ để tương thích giao diện
        onManagePhotos = openPhotoPicker,

        // Danh sách ảnh đã chọn
        photos = selectedPhotos,

        // Kết nối bộ sưu tập
        onAddPhotos = openPhotoPicker,

        // Kết nối máy ảnh
        onTakePhoto = openCamera,

        // Xóa ảnh khỏi danh sách
        onRemovePhoto = { uriToRemove ->

            selectedPhotos = selectedPhotos.filterNot {
                it == uriToRemove
            }
        },

        // Đưa ảnh được chọn lên đầu làm ảnh bìa
        onSetCoverPhoto = { index ->

            if (index in selectedPhotos.indices && index > 0) {

                val mutable = selectedPhotos.toMutableList()

                val selected = mutable.removeAt(index)

                mutable.add(0, selected)

                selectedPhotos = mutable
            }
        },

        // ==============================
        // LƯU BÀI ĐĂNG LÊN FIRESTORE
        // ==============================

        onSave = { l ->

            val uid = FirebaseAuth.getInstance()
                .currentUser?.uid

            if (uid == null) {

                Toast.makeText(
                    context,
                    "Bạn cần đăng nhập để đăng đồ",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                saving = true

                ListingRepository.create(uid, l) { ok ->

                    saving = false

                    if (ok) {

                        Toast.makeText(
                            context,
                            "Đã đăng bài cho thuê",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Xóa dữ liệu sau khi đăng thành công
                        listing = RentalListing.blank()
                        draftScope.launch { draftRepo.clear(draftUid) }

                        selectedPhotos = emptyList()

                        // Quay về trang chủ
                        onPosted()

                    } else {

                        Toast.makeText(
                            context,
                            "Không đăng được, kiểm tra mạng hoặc quyền Firestore",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        },

        saving = saving,

        title = "Đăng đồ cho thuê",

        subtitle = "Điền thông tin món đồ bạn muốn cho thuê.",

        saveLabel = "Đăng bài"
    )
}

// Hàm xem trước giao diện đăng đồ
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun PostListingScreenPreview() {

    var listing by remember {
        mutableStateOf(RentalListing.blank())
    }

    MaterialTheme {

        EditRentalListingScreen(
            value = listing,
            onValueChange = {
                listing = it
            },
            cover = ColorPainter(Color(0xFFBFD8D2)),
            onManagePhotos = {},
            onSave = {},
            title = "Đăng đồ cho thuê",
            subtitle = "Điền thông tin món đồ bạn muốn cho thuê.",
            saveLabel = "Đăng bài",
            photos = emptyList(),
            onAddPhotos = {},
            onTakePhoto = {},
            onRemovePhoto = {},
            onSetCoverPhoto = {}
        )
    }
}