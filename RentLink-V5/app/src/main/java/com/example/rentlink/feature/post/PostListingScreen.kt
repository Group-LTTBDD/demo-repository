package com.example.rentlink.feature.post

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth

// Tab "Đăng đồ": dùng lại form của màn chỉnh sửa, lưu bài đăng lên Firestore.
@Composable
fun PostListingScreen(onPosted: () -> Unit) {
    val context = LocalContext.current
    var listing by remember { mutableStateOf(RentalListing.blank()) }
    var saving by remember { mutableStateOf(false) }

    EditRentalListingScreen(
        value = listing,
        onValueChange = { listing = it },
        cover = ColorPainter(Color(0xFFBFD8D2)),
        onManagePhotos = {
            Toast.makeText(context, "Tính năng thêm ảnh sẽ được bổ sung sau", Toast.LENGTH_SHORT).show()
        },
        onSave = { l ->
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null) {
                Toast.makeText(context, "Bạn cần đăng nhập để đăng đồ", Toast.LENGTH_LONG).show()
            } else {
                saving = true
                ListingRepository.create(uid, l) { ok ->
                    saving = false
                    if (ok) {
                        Toast.makeText(context, "Đã đăng bài cho thuê", Toast.LENGTH_SHORT).show()
                        listing = RentalListing.blank()
                        onPosted()
                    } else {
                        Toast.makeText(context, "Không đăng được, kiểm tra mạng hoặc quyền Firestore", Toast.LENGTH_LONG).show()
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
