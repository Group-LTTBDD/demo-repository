package com.example.rentlink

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

// Model lưu thông tin hồ sơ người dùng
data class UserProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String? = null,
    val rating: Double = 5.0,
    val reviewCount: Int = 0,
    val address: String = "",
    val joinedDate: String = ""
)

object UserRepository {

    // Kết nối Firebase Firestore và Authentication
    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()

    // Hàm chuyển dữ liệu hồ sơ thành Map để lưu Firebase
    private fun profileToMap(
        profile: UserProfile
    ): Map<String, Any?> {

        return hashMapOf(
            "name" to profile.name,
            "email" to profile.email,
            "phone" to profile.phone,
            "avatarUrl" to profile.avatarUrl,
            "rating" to profile.rating,
            "reviewCount" to profile.reviewCount,
            "address" to profile.address,
            "joinedDate" to profile.joinedDate,
            "createdAt" to FieldValue.serverTimestamp()
        )
    }

    // Hàm chuyển document Firebase thành UserProfile
    private fun documentToProfile(
        doc: DocumentSnapshot
    ): UserProfile {

        return UserProfile(
            name = doc.getString("name").orEmpty(),
            email = doc.getString("email").orEmpty(),
            phone = doc.getString("phone").orEmpty(),
            avatarUrl = doc.getString("avatarUrl"),
            rating = doc.getDouble("rating") ?: 5.0,
            reviewCount = doc.getLong("reviewCount")
                ?.toInt() ?: 0,
            address = doc.getString("address").orEmpty(),
            joinedDate = doc.getString("joinedDate").orEmpty()
        )
    }

    // Hàm lưu hồ sơ khi đăng ký tài khoản
    fun saveProfile(
        uid: String,
        profile: UserProfile,
        onDone: (Boolean) -> Unit
    ) {

        val ref = db.collection("users").document(uid)

        // Chỉ tạo hồ sơ nếu chưa tồn tại
        db.runTransaction { transaction ->

            val doc = transaction.get(ref)

            if (!doc.exists()) {
                transaction.set(
                    ref,
                    profileToMap(profile)
                )
            }

            true

        }.addOnCompleteListener {
            onDone(it.isSuccessful)
        }
    }

    // Hàm cập nhật tên và địa chỉ người dùng
    fun updateProfile(
        uid: String,
        name: String,
        address: String,
        onDone: (Boolean) -> Unit = {}
    ) {

        val updates = mapOf(
            "name" to name,
            "address" to address
        )

        db.collection("users")
            .document(uid)
            .set(updates, SetOptions.merge())
            .addOnCompleteListener {
                onDone(it.isSuccessful)
            }
    }

    // Hàm cập nhật ảnh đại diện
    fun updateAvatarUrl(
        uid: String,
        url: String,
        onDone: (Boolean) -> Unit
    ) {

        db.collection("users")
            .document(uid)
            .set(
                mapOf("avatarUrl" to url),
                SetOptions.merge()
            )
            .addOnCompleteListener {
                onDone(it.isSuccessful)
            }
    }

    // Hàm tạo hồ sơ từ tài khoản Authentication
    // Chỉ thực hiện khi Firestore chưa có hồ sơ
    private fun createMissingProfile(
        uid: String,
        onSuccess: (UserProfile?) -> Unit,
        onError: () -> Unit
    ) {

        val user = auth.currentUser

        // Chỉ tạo hồ sơ cho tài khoản đang đăng nhập
        if (user == null || user.uid != uid) {
            onSuccess(null)
            return
        }

        // Lấy email từ Authentication
        val email = user.email.orEmpty()

        // Lấy tên tài khoản, nếu chưa có thì dùng phần đầu email
        val name = user.displayName
            ?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").ifBlank {
                "Người dùng RentLink"
            }

        // Lấy ngày tạo tài khoản
        val createdTime = user.metadata?.creationTimestamp
            ?.takeIf { it > 0 }
            ?: System.currentTimeMillis()

        val joinedDate = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale("vi", "VN")
        ).format(Date(createdTime))

        // Tạo thông tin hồ sơ mặc định
        val profile = UserProfile(
            name = name,
            email = email,
            phone = user.phoneNumber.orEmpty(),
            avatarUrl = user.photoUrl?.toString(),
            rating = 5.0,
            reviewCount = 0,
            address = "",
            joinedDate = joinedDate
        )

        val ref = db.collection("users").document(uid)

        // Sử dụng transaction để tránh ghi đè hồ sơ đã có
        db.runTransaction { transaction ->

            val doc = transaction.get(ref)

            if (doc.exists()) {

                // Nếu hồ sơ đã được tạo thì lấy dữ liệu cũ
                documentToProfile(doc)

            } else {

                // Nếu chưa có thì tạo hồ sơ mới
                transaction.set(
                    ref,
                    profileToMap(profile)
                )

                profile
            }

        }.addOnSuccessListener { savedProfile ->

            // Kiểm tra tài khoản vẫn đang đăng nhập
            if (auth.currentUser?.uid == uid) {
                onSuccess(savedProfile)
            } else {
                onSuccess(null)
            }

        }.addOnFailureListener { error ->

            Log.e(
                "UserRepository",
                "Không thể tạo hồ sơ người dùng",
                error
            )

            onError()
        }
    }

    // Hàm tải hồ sơ người dùng
    // Tự động tạo hồ sơ nếu chưa có trong Firestore
    fun loadProfile(
        uid: String,
        onSuccess: (UserProfile?) -> Unit,
        onError: () -> Unit
    ) {

        if (uid.isBlank()) {
            onSuccess(null)
            return
        }

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                if (doc.exists()) {

                    // Trường hợp đã có hồ sơ
                    onSuccess(
                        documentToProfile(doc)
                    )

                } else {

                    // Trường hợp có tài khoản nhưng thiếu hồ sơ
                    createMissingProfile(
                        uid = uid,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }

            }.addOnFailureListener { error ->

                Log.e(
                    "UserRepository",
                    "Không thể tải hồ sơ người dùng",
                    error
                )

                onError()
            }
    }

    // Hàm nén ảnh đại diện thành JPEG 256x256
    // Sau đó chuyển thành chuỗi Base64 để lưu Firebase
    fun encodeAvatar(
        context: Context,
        uri: Uri,
        onDone: (String?) -> Unit
    ) {

        thread {

            val result: String? = try {

                val resolver = context.contentResolver

                // Đọc kích thước ảnh ban đầu
                val bounds = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }

                resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it,
                        null,
                        bounds
                    )
                }

                // Giảm kích thước ảnh để tiết kiệm bộ nhớ
                var sample = 1

                while (
                    bounds.outWidth / sample > 512 ||
                    bounds.outHeight / sample > 512
                ) {
                    sample *= 2
                }

                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                }

                // Đọc ảnh từ URI
                val bmp = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it,
                        null,
                        opts
                    )
                } ?: throw IllegalStateException(
                    "Không thể đọc ảnh"
                )

                // Cắt ảnh thành hình vuông
                val size = minOf(
                    bmp.width,
                    bmp.height
                )

                val square = Bitmap.createBitmap(
                    bmp,
                    (bmp.width - size) / 2,
                    (bmp.height - size) / 2,
                    size,
                    size
                )

                // Đổi kích thước thành 256x256
                val scaled = Bitmap.createScaledBitmap(
                    square,
                    256,
                    256,
                    true
                )

                // Nén ảnh sang định dạng JPEG
                val out = ByteArrayOutputStream()

                scaled.compress(
                    Bitmap.CompressFormat.JPEG,
                    80,
                    out
                )

                // Chuyển ảnh thành chuỗi Base64
                "data:image/jpeg;base64," +
                        Base64.encodeToString(
                            out.toByteArray(),
                            Base64.NO_WRAP
                        )

            } catch (e: Exception) {

                Log.e(
                    "UserRepository",
                    "Lỗi xử lý ảnh đại diện",
                    e
                )

                null
            }

            // Trả kết quả về luồng giao diện
            Handler(Looper.getMainLooper()).post {
                onDone(result)
            }
        }
    }
}