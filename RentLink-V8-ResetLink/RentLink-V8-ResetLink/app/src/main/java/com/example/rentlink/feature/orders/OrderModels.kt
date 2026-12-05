package com.example.rentlink.feature.orders

import java.text.NumberFormat
import java.util.Locale

// Các trạng thái của đơn thuê
enum class OrderStatus {
    PENDING,
    APPROVED,
    PAYMENT_PENDING,
    UPCOMING,
    RENTING,
    RETURNED,
    COMPLETED,
    REJECTED,
    CANCELLED,
    DISPUTED
}

// Model lưu thông tin đơn thuê trên Firebase
data class RentalOrder(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val location: String = "",

    val renterId: String = "",
    val renterName: String = "",

    val ownerId: String = "",
    val ownerName: String = "",

    val startDate: Long = 0L,
    val endDate: Long = 0L,

    val dailyPrice: Long = 0L,
    val deposit: Long = 0L,

    val meetingPoint: String = "",
    val message: String = "",

    val status: String = OrderStatus.PENDING.name,
    val rejectReason: String = "",

    val fullPayment: Boolean = true,

    val createdAt: Long = 0L,
    // Lịch sử trạng thái và thời điểm phát sinh trên Firestore
    val noticeHistory: Map<String, com.google.firebase.Timestamp> = emptyMap()
) {

    // Hàm tính số ngày thuê
    fun rentalDays(): Long {
        val dayMs = 86_400_000L

        return ((endDate - startDate + dayMs - 1) / dayMs)
            .coerceAtLeast(1L)
    }

    // Hàm tính tổng tiền thuê
    fun rentalFee(): Long {
        return rentalDays() * dailyPrice
    }

    // Hàm tính tổng tiền thuê và tiền cọc
    fun totalAmount(): Long {
        return rentalFee() + deposit
    }

    // Hàm tính số tiền cần thanh toán
    fun amountToTransfer(): Long {
        return if (fullPayment) {
            totalAmount()
        } else {
            deposit
        }
    }

    // Hàm chuyển trạng thái sang tiếng Việt
    fun statusLabel(): String {
        return when (status) {
            OrderStatus.PENDING.name ->
                "Chờ xác nhận"

            OrderStatus.APPROVED.name ->
                "Chờ thanh toán"

            OrderStatus.PAYMENT_PENDING.name ->
                "Chờ xác nhận thanh toán"

            OrderStatus.UPCOMING.name ->
                "Sắp nhận đồ"

            OrderStatus.RENTING.name ->
                "Đang thuê"

            OrderStatus.RETURNED.name ->
                "Đã trả đồ"

            OrderStatus.COMPLETED.name ->
                "Hoàn thành"

            OrderStatus.REJECTED.name ->
                "Đã từ chối"

            OrderStatus.CANCELLED.name ->
                "Đã hủy"

            OrderStatus.DISPUTED.name ->
                "Đang xử lý tranh chấp"

            else -> status
        }
    }
}

// Hàm định dạng tiền Việt Nam
fun formatOrderMoney(value: Long): String {
    return NumberFormat.getIntegerInstance(
        Locale("vi", "VN")
    ).format(value) + " đ"
}