package com.example.rentlink.feature.orders

import com.example.rentlink.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object OrderRepository {

    // Kết nối Firebase Firestore
    private val db
        get() = FirebaseFirestore.getInstance()

    private const val COLLECTION = "orders"

    // Hàm tạo yêu cầu thuê mới
    fun createOrder(
        order: RentalOrder,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {

        val uid = FirebaseAuth.getInstance()
            .currentUser?.uid.orEmpty()

        // Kiểm tra thông tin người thuê và chủ đồ
        if (
            uid.isBlank() ||
            order.renterId != uid ||
            order.ownerId.isBlank() ||
            order.ownerId == uid ||
            order.productId.isBlank() ||
            order.endDate <= order.startDate ||
            order.dailyPrice <= 0 ||
            order.deposit < 0
        ) {
            onError("Thông tin đơn thuê không hợp lệ.")
            return
        }

        // Lấy tên người thuê từ hồ sơ và tên chủ đồ từ bài đăng mới nhất.
        UserRepository.loadProfile(uid, onSuccess = { profile ->
            val renterName = profile?.name.orEmpty().trim()
            if (renterName.isBlank() || FirebaseAuth.getInstance().currentUser?.uid != uid) {
                onError("Vui lòng cập nhật tên trong hồ sơ trước khi thuê.")
            } else {
                db.collection("listings").document(order.productId).get()
                    .addOnSuccessListener { listing ->
                        val ownerName = listing.getString("ownerName").orEmpty().trim()
                        if (!listing.exists() || listing.getString("ownerId") != order.ownerId ||
                            FirebaseAuth.getInstance().currentUser?.uid != uid) {
                            onError("Thông tin chủ đồ không hợp lệ.")
                        } else {
                            // Cho phép thuê bài đăng cũ nếu ownerId hợp lệ
                            saveOrder(
                                order.copy(
                                    renterName = renterName,
                                    ownerName = ownerName.ifBlank {
                                        "Chưa cập nhật tên"
                                    }
                                ),
                                onSuccess,
                                onError
                            )
                        }
                    }
                    .addOnFailureListener { onError(it.message ?: "Không tải được bài đăng.") }
            }
        }, onError = { onError("Không tải được hồ sơ người thuê.") })
    }

    // Ghi đơn thuê đã có tên hai bên, giữ nguyên lịch sử thông báo.
    private fun saveOrder(
        order: RentalOrder,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val ref = db.collection(COLLECTION).document()

        val data = order.copy(
            id = ref.id,
            status = OrderStatus.PENDING.name,
            createdAt = System.currentTimeMillis()
        )

        // Ghi đơn và sự kiện đầu tiên trong cùng một lần ghi.
        val batch = db.batch()
        batch.set(ref, data)
        batch.update(ref, "noticeHistory.PENDING", com.google.firebase.firestore.FieldValue.serverTimestamp())
        batch.commit()
            .addOnSuccessListener {
                onSuccess(ref.id)
            }
            .addOnFailureListener {
                onError(
                    it.message ?: "Không thể tạo đơn thuê."
                )
            }
    }

    // Hàm theo dõi các đơn mà người dùng đi thuê
    fun listenRenterOrders(
        uid: String,
        onResult: (List<RentalOrder>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection(COLLECTION)
            .whereEqualTo("renterId", uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.message ?: "Lỗi tải đơn thuê."
                    )
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(
                            RentalOrder::class.java
                        )?.copy(id = document.id)
                    }
                    ?.sortedByDescending {
                        it.createdAt
                    }
                    .orEmpty()

                onResult(orders)
            }
    }

    // Hàm theo dõi các đơn mà người dùng cho thuê
    fun listenOwnerOrders(
        uid: String,
        onResult: (List<RentalOrder>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection(COLLECTION)
            .whereEqualTo("ownerId", uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.message ?: "Lỗi tải đơn cho thuê."
                    )
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(
                            RentalOrder::class.java
                        )?.copy(id = document.id)
                    }
                    ?.sortedByDescending {
                        it.createdAt
                    }
                    .orEmpty()

                onResult(orders)
            }
    }

    // Hàm theo dõi chi tiết một đơn thuê
    fun listenOrder(
        orderId: String,
        onResult: (RentalOrder?) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection(COLLECTION)
            .document(orderId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.message ?: "Không thể tải đơn thuê."
                    )
                    return@addSnapshotListener
                }

                val uid = FirebaseAuth.getInstance()
                    .currentUser?.uid.orEmpty()

                val order = snapshot
                    ?.toObject(RentalOrder::class.java)
                    ?.copy(id = snapshot.id)

                // Chỉ hiển thị đơn thuộc tài khoản hiện tại
                if (
                    uid.isBlank() ||
                    order == null ||
                    (order.ownerId != uid &&
                            order.renterId != uid)
                ) {
                    onResult(null)
                } else {
                    onResult(order)
                }
            }
    }

    // Hàm kiểm tra quyền chuyển trạng thái đơn thuê
    private fun canTransition(
        order: RentalOrder,
        uid: String,
        newStatus: OrderStatus
    ): Boolean {

        val isOwner = order.ownerId == uid
        val isRenter = order.renterId == uid

        return when (order.status) {

            OrderStatus.PENDING.name -> {
                (isOwner && newStatus in listOf(
                    OrderStatus.APPROVED,
                    OrderStatus.REJECTED
                )) ||
                        (isRenter &&
                                newStatus == OrderStatus.CANCELLED)
            }

            OrderStatus.APPROVED.name -> {
                isRenter && newStatus in listOf(
                    OrderStatus.PAYMENT_PENDING,
                    OrderStatus.CANCELLED
                )
            }

            OrderStatus.PAYMENT_PENDING.name -> {
                isOwner &&
                        newStatus == OrderStatus.UPCOMING
            }

            OrderStatus.UPCOMING.name -> {
                isOwner &&
                        newStatus == OrderStatus.RENTING
            }

            OrderStatus.RENTING.name -> {
                (isRenter &&
                        newStatus == OrderStatus.RETURNED) ||
                        ((isOwner || isRenter) &&
                                newStatus == OrderStatus.DISPUTED)
            }

            OrderStatus.RETURNED.name -> {
                (isOwner &&
                        newStatus == OrderStatus.COMPLETED) ||
                        ((isOwner || isRenter) &&
                                newStatus == OrderStatus.DISPUTED)
            }

            else -> false
        }
    }

    // Hàm cập nhật trạng thái bằng Firestore Transaction
    fun updateStatus(
        orderId: String,
        newStatus: OrderStatus,
        rejectReason: String = "",
        fullPayment: Boolean? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        val uid = FirebaseAuth.getInstance()
            .currentUser?.uid.orEmpty()

        if (uid.isBlank() || orderId.isBlank()) {
            onError("Vui lòng đăng nhập.")
            return
        }

        val ref = db.collection(COLLECTION)
            .document(orderId)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(ref)

            val order = snapshot.toObject(
                RentalOrder::class.java
            ) ?: throw IllegalStateException(
                "Đơn thuê không tồn tại."
            )

            // Kiểm tra quyền trước khi cập nhật
            if (!canTransition(order, uid, newStatus)) {
                throw IllegalStateException(
                    "Không thể chuyển trạng thái đơn thuê."
                )
            }

            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name
            )

            // Lưu lý do khi chủ đồ từ chối
            if (newStatus == OrderStatus.REJECTED) {
                updates["rejectReason"] = rejectReason.trim()
            }

            // Lưu hình thức thanh toán mô phỏng
            if (newStatus == OrderStatus.PAYMENT_PENDING) {
                updates["fullPayment"] =
                    fullPayment ?: order.fullPayment
            }

            // Giữ lại lịch sử cũ; đơn cũ chỉ có thể lưu trạng thái hiện biết.
            if (order.noticeHistory.isEmpty()) {
                updates["noticeHistory.${order.status}"] = com.google.firebase.Timestamp(java.util.Date(order.createdAt.coerceAtLeast(0L)))
            }
            updates["noticeHistory.${newStatus.name}"] = com.google.firebase.firestore.FieldValue.serverTimestamp()
            transaction.update(ref, updates)

            true

        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener {
            onError(
                it.message ?: "Không thể cập nhật đơn thuê."
            )
        }
    }
}