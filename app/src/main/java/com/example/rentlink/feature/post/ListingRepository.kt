package com.example.rentlink.feature.post

import android.net.Uri
import android.util.Log
import com.example.rentlink.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

data class RentalListing(
    val photos: List<Uri> = emptyList(),
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val condition: String = "",
    val tested: Boolean = false,
    val accessories: String = "",
    val dailyPrice: String = "",
    val deposit: String = "",
    val area: String = "",
    val meetingPoint: String = "",
    val deliveryMethod: String = "",
    val availableFrom: String = "",
    val availableUntil: String = "",
    val pickupHours: String = "",
    val confirmed: Boolean = false
)

// Repository quản lý bài đăng cho thuê
object ListingRepository {

    private val db get() = FirebaseFirestore.getInstance()

    // Hàm chuyển bài đăng thành dữ liệu Firestore
    private fun fields(
        ownerId: String,
        l: RentalListing
    ) = hashMapOf<String, Any>(
        "ownerId" to ownerId,
        "name" to l.name.trim(),
        "category" to l.category,
        "description" to l.description.trim(),
        "condition" to l.condition.trim(),
        "tested" to l.tested,
        "accessories" to l.accessories.trim(),
        "dailyPrice" to (l.dailyPrice.toLongOrNull() ?: 0L),
        "deposit" to (l.deposit.toLongOrNull() ?: 0L),
        "area" to l.area.trim(),
        "meetingPoint" to l.meetingPoint.trim(),
        "deliveryMethod" to l.deliveryMethod.trim(),
        "availableFrom" to l.availableFrom,
        "availableUntil" to l.availableUntil,
        "pickupHours" to l.pickupHours.trim()
    )

    // Hàm lấy tên chủ đồ từ hồ sơ Firebase
    private fun loadOwnerName(
        uid: String,
        onDone: (String?) -> Unit
    ) {
        if (FirebaseAuth.getInstance().currentUser?.uid != uid) {
            onDone(null)
            return
        }

        UserRepository.loadProfile(
            uid = uid,
            onSuccess = { profile ->
                val user = FirebaseAuth.getInstance().currentUser

                if (user?.uid != uid) {
                    onDone(null)
                } else {
                    val name = profile?.name.orEmpty().trim()
                        .ifBlank {
                            user.displayName.orEmpty().trim()
                        }
                        .ifBlank {
                            "Chưa cập nhật tên"
                        }

                    onDone(name)
                }
            },
            onError = {
                onDone(null)
            }
        )
    }

    // Hàm tạo bài đăng mới kèm ảnh sản phẩm Base64
    fun create(
        ownerId: String,
        l: RentalListing,
        imageUrl: String = "",
        onDone: (Boolean) -> Unit
    ) {
        loadOwnerName(ownerId) { name ->
            if (name == null) {
                onDone(false)
                return@loadOwnerName
            }

            val data = fields(ownerId, l) + mapOf(
                "ownerName" to name,
                "imageUrl" to imageUrl,
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.collection("listings")
                .add(data)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.e(
                            "ListingRepo",
                            "Không thể tạo bài đăng",
                            task.exception
                        )
                    }

                    onDone(task.isSuccessful)
                }
        }
    }

    // Hàm đọc danh sách bài đăng của tài khoản hiện tại
    fun mine(
        uid: String,
        onDone: (List<Pair<String, RentalListing>>?) -> Unit
    ) {
        db.collection("listings")
            .whereEqualTo("ownerId", uid)
            .get()
            .addOnSuccessListener { result ->
                onDone(
                    result.documents.map {
                        it.id to decode(it)
                    }
                )
            }
            .addOnFailureListener {
                onDone(null)
            }
    }

    // Hàm theo dõi bài đăng theo thời gian thực
    fun listenMine(
        uid: String,
        onResult: (List<Pair<String, RentalListing>>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return db.collection("listings")
            .whereEqualTo("ownerId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(
                        error.localizedMessage
                            ?: "Không tải được bài đăng"
                    )
                } else if (snapshot != null) {
                    onResult(
                        snapshot.documents.map {
                            it.id to decode(it)
                        }
                    )
                }
            }
    }

    // Hàm chuyển document Firestore thành RentalListing
    private fun decode(
        d: DocumentSnapshot
    ) = RentalListing(
        name = d.getString("name").orEmpty(),
        category = d.getString("category").orEmpty(),
        description = d.getString("description").orEmpty(),
        condition = d.getString("condition").orEmpty(),
        tested = d.getBoolean("tested") ?: false,
        accessories = d.getString("accessories").orEmpty(),
        dailyPrice = d.getLong("dailyPrice")
            ?.toString().orEmpty(),
        deposit = d.getLong("deposit")
            ?.toString().orEmpty(),
        area = d.getString("area").orEmpty(),
        meetingPoint = d.getString("meetingPoint").orEmpty(),
        deliveryMethod = d.getString("deliveryMethod").orEmpty(),
        availableFrom = d.getString("availableFrom").orEmpty(),
        availableUntil = d.getString("availableUntil").orEmpty(),
        pickupHours = d.getString("pickupHours").orEmpty(),
        confirmed = false
    )

    // Hàm cập nhật bài đăng, giữ nguyên ảnh và ngày tạo
    fun update(
        id: String,
        uid: String,
        l: RentalListing,
        onDone: (Boolean) -> Unit
    ) {
        loadOwnerName(uid) { name ->
            if (name == null) {
                onDone(false)
                return@loadOwnerName
            }

            val ref = db.collection("listings")
                .document(id)

            db.runTransaction { tx ->
                val doc = tx.get(ref)

                // Kiểm tra quyền chỉnh sửa bài đăng
                check(
                    doc.exists() &&
                            doc.getString("ownerId") == uid &&
                            FirebaseAuth.getInstance().currentUser?.uid == uid
                )

                val updates = fields(uid, l) +
                        ("ownerName" to name)

                tx.update(ref, updates)

                true
            }.addOnCompleteListener {
                onDone(it.isSuccessful)
            }
        }
    }
}