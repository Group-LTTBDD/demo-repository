package com.example.rentlink.feature.booking

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.rentlink.feature.search.Product
import com.example.rentlink.feature.search.rentalPrice
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

// Màu sắc chung của giao diện thuê đồ
val RentGreen = Color(0xFF247568)
val RentBackground = Color(0xFFF4F7F4)
val RentDark = Color(0xFF203D37)
val RentLight = Color(0xFFE1F0E9)

// Hàm định dạng tiền Việt Nam
fun money(value: Long) =
    NumberFormat.getIntegerInstance(
        Locale("vi", "VN")
    ).format(value) + " đ"

// Hàm lấy giá thuê sản phẩm mỗi ngày
fun daily(p: Product) =
    rentalPrice(p).toLong().coerceAtLeast(1)

// Hàm tính tiền cọc
// Nếu chưa có dữ liệu thật, tiền cọc bằng 8 ngày thuê
fun deposit(p: Product) =
    p.depositVnd ?: (daily(p) * 8)

// Số mili giây trong một ngày
const val DAY_MS = 86_400_000L

// Model lưu thông tin đơn thuê
data class RentalDraft(
    val product: Product,
    val start: Long,
    val end: Long,
    val id: String = UUID.randomUUID().toString(),
    val status: String = "AWAITING_PAYMENT",
    val fullPayment: Boolean = true
) {
    val amountToTransfer get() = if (fullPayment) total else deposit(product)

    // Tính số ngày thuê
    val days
        get() = ((end - start + DAY_MS - 1) / DAY_MS)
            .coerceAtLeast(1)

    // Tính tiền thuê
    val rent
        get() = days * daily(product)

    // Tính tổng tiền thuê và tiền cọc
    val total
        get() = rent + deposit(product)
}

// Class quản lý dữ liệu và trạng thái đặt thuê
class BookingViewModel : ViewModel() {

    // Sản phẩm đang được chọn
    var selected by mutableStateOf<Product?>(null)
        private set

    // Đơn thuê đang thực hiện
    var draft by mutableStateOf<RentalDraft?>(null)
        private set

    // Danh sách các đơn thuê đã tạo
    var orders by mutableStateOf<List<RentalDraft>>(emptyList())
        private set

    // Hàm chọn sản phẩm
    fun select(product: Product) {
        selected = product
        draft = null
    }

    // Hàm tạo đơn thuê
    fun submit(start: Long, end: Long): Boolean {

        val p = selected ?: return false

        // Kiểm tra thời gian thuê
        if (!validRental(p, start, end)) {
            return false
        }

        draft = RentalDraft(p, start, end)

        return true
    }

    // Hàm xác nhận thanh toán mô phỏng
    fun confirmPayment(fullPayment: Boolean = true): RentalDraft? {

        val current = draft ?: return null

        if (current.status != "AWAITING_PAYMENT") {
            return null
        }

        // Cập nhật trạng thái đơn thuê
        val updated = current.copy(
            status = "PAYMENT_PENDING",
            fullPayment = fullPayment
        )

        draft = updated

        // Lưu đơn mới và giữ lại các đơn trước đó
        orders = listOf(updated) +
                orders.filter { it.id != updated.id }

        return updated
    }

    // Hàm xóa dữ liệu tạm khi đăng xuất
    fun clearSession() {
        selected = null
        draft = null
        orders = emptyList()
    }
}

// Dữ liệu mẫu dùng cho Preview
val previewProduct = Product(
    1,
    "Fujifilm X-T5",
    500.0,
    4.9,
    "electronics",
    ""
)

// Hàm kiểm tra thời gian thuê hợp lệ
fun validRental(
    p: Product,
    start: Long,
    end: Long
): Boolean {

    return p.available != false &&
            start >= System.currentTimeMillis() &&
            end > start &&
            (p.availableFrom == null ||
                    start >= p.availableFrom) &&
            (p.availableUntil == null ||
                    end <= p.availableUntil)
}