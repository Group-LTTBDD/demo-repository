package com.example.rentlink.feature.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.ProductImage as AsyncImage
import com.example.rentlink.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DetailGreen = Color(0xFF247568)
private val DetailBackground = Color(0xFFF4F7F4)
private val DetailDark = Color(0xFF203D37)

// Nhận diện tên mặc định của dữ liệu đơn thuê cũ.
private fun isMissingPartyName(name: String): Boolean =
    name.trim().lowercase(Locale.ROOT) in setOf("", "chủ đồ", "người thuê", "chưa cập nhật", "chưa cập nhật tên")

// Hàm kết nối chi tiết đơn thuê với ViewModel
@Composable
fun OrderDetailScreen(
    orderId: String,
    viewModel: OrdersViewModel,
    onBack: () -> Unit,
    onPayment: (String) -> Unit
) {

    // Theo dõi đơn thuê đang được mở
    DisposableEffect(orderId, viewModel) {

        viewModel.loadOrder(orderId)

        onDispose {
            viewModel.stopDetailListening()
        }
    }

    val storedOrder = viewModel.selectedOrder
    var ownName by remember(orderId, viewModel.uid) { mutableStateOf("") }
    var listingOwnerName by remember(orderId, storedOrder?.productId) { mutableStateOf("") }

    // Bổ sung tên còn thiếu trong đơn cũ mà không sửa lịch sử đơn trên Firebase.
    DisposableEffect(orderId, viewModel.uid, storedOrder?.productId, storedOrder?.ownerId) {
        var active = true
        val current = storedOrder
        val uid = viewModel.uid
        if (current != null && uid.isNotBlank() &&
            (uid == current.ownerId || uid == current.renterId)) {
            UserRepository.loadProfile(uid, onSuccess = { profile ->
                if (active) ownName = profile?.name.orEmpty().trim()
            }, onError = {})
            if (current.productId.isNotBlank()) {
                FirebaseFirestore.getInstance().collection("listings")
                    .document(current.productId).get().addOnSuccessListener { doc ->
                        if (active && doc.getString("ownerId") == current.ownerId) {
                            listingOwnerName = doc.getString("ownerName").orEmpty().trim()
                        }
                    }
            }
        }
        onDispose { active = false }
    }

    val order = storedOrder?.let { current ->
        current.copy(
            ownerName = if (isMissingPartyName(current.ownerName)) {
                (if (current.ownerId == viewModel.uid) ownName else listingOwnerName)
                    .takeUnless { isMissingPartyName(it) } ?: "Chưa cập nhật tên"
            } else current.ownerName,
            renterName = if (isMissingPartyName(current.renterName)) {
                ownName.takeIf { current.renterId == viewModel.uid && !isMissingPartyName(it) }
                    ?: "Chưa cập nhật tên"
            } else current.renterName
        )
    }

    if (order == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DetailBackground)
                .padding(16.dp)
        ) {

            IconButton(onClick = onBack) {

                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại"
                )
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                if (viewModel.detailLoading) {

                    CircularProgressIndicator(
                        color = DetailGreen
                    )

                } else {

                    Text(
                        viewModel.errorMessage.ifBlank {
                            "Không tìm thấy đơn thuê."
                        }
                    )
                }
            }
        }

    } else {

        OrderDetailContent(
            order = order,
            uid = viewModel.uid,
            processing = viewModel.processing,
            error = viewModel.errorMessage,
            onBack = onBack,

            onPayment = {
                onPayment(order.id)
            },

            onChangeStatus = { status, reason ->

                viewModel.changeStatus(
                    orderId = order.id,
                    status = status,
                    rejectReason = reason
                )
            }
        )
    }
}

// Hàm hiển thị giao diện chi tiết đơn thuê
@Composable
private fun OrderDetailContent(
    order: RentalOrder,
    uid: String,
    processing: Boolean,
    error: String,
    onBack: () -> Unit,
    onPayment: () -> Unit,
    onChangeStatus: (OrderStatus, String) -> Unit
) {

    // Xác định vai trò của tài khoản
    val isOwner = uid.isNotBlank() && order.ownerId == uid
    val isRenter = uid.isNotBlank() && order.renterId == uid

    // Trạng thái hộp thoại từ chối
    var showReject by remember(order.id) {
        mutableStateOf(false)
    }

    var rejectReason by remember(order.id) {
        mutableStateOf("")
    }

    // Trạng thái xác nhận thao tác
    var confirmStatus by remember(order.id) {
        mutableStateOf<OrderStatus?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại"
                )
            }

            Text(
                "Chi tiết đơn thuê",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = DetailDark
            )
        }

        // Trạng thái hiện tại
        DetailCard {

            Text(
                order.statusLabel(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DetailGreen
            )

            Text(
                "Mã đơn: ${order.id.take(12)}",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        // Thông tin sản phẩm
        DetailCard {

            Text(
                "Sản phẩm",
                fontWeight = FontWeight.Bold
            )

            AsyncImage(
                model = order.productImage,
                contentDescription = order.productName,
                contentScale = ContentScale.Fit,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            Text(
                order.productName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                order.location.ifBlank {
                    "Chưa cập nhật địa điểm"
                },
                color = Color.Gray
            )
        }

        // Thông tin hai bên thuê đồ
        DetailCard {

            Text(
                "Thông tin thuê",
                fontWeight = FontWeight.Bold
            )

            DetailLine(
                "Người thuê",
                order.renterName
            )

            DetailLine(
                "Chủ đồ",
                order.ownerName
            )

            DetailLine(
                "Ngày nhận",
                formatDetailDate(order.startDate)
            )

            DetailLine(
                "Ngày trả",
                formatDetailDate(order.endDate)
            )

            DetailLine(
                "Thời gian thuê",
                "${order.rentalDays()} ngày"
            )

            DetailLine(
                "Địa điểm giao nhận",
                order.meetingPoint.ifBlank {
                    order.location.ifBlank {
                        "Chưa cập nhật"
                    }
                }
            )

            if (order.message.isNotBlank()) {

                Text(
                    "Ghi chú: ${order.message}",
                    color = Color.Gray
                )
            }
        }

        // Thông tin chi phí
        DetailCard {

            Text(
                "Chi tiết chi phí",
                fontWeight = FontWeight.Bold
            )

            DetailLine(
                "Giá thuê/ngày",
                formatOrderMoney(order.dailyPrice)
            )

            DetailLine(
                "Tiền thuê",
                formatOrderMoney(order.rentalFee())
            )

            DetailLine(
                "Tiền cọc",
                formatOrderMoney(order.deposit)
            )

            HorizontalDivider()

            DetailLine(
                "Tổng tiền",
                formatOrderMoney(order.totalAmount())
            )

            if (
                order.status in listOf(
                    OrderStatus.PAYMENT_PENDING.name,
                    OrderStatus.UPCOMING.name,
                    OrderStatus.RENTING.name,
                    OrderStatus.RETURNED.name,
                    OrderStatus.COMPLETED.name
                )
            ) {

                DetailLine(
                    "Hình thức thanh toán",
                    if (order.fullPayment) {
                        "Toàn bộ"
                    } else {
                        "Tiền cọc"
                    }
                )

                DetailLine(
                    "Số tiền mô phỏng",
                    formatOrderMoney(
                        order.amountToTransfer()
                    )
                )
            }
        }

        // Hiển thị lý do từ chối
        if (
            order.status == OrderStatus.REJECTED.name &&
            order.rejectReason.isNotBlank()
        ) {

            DetailCard {

                Text(
                    "Lý do từ chối",
                    fontWeight = FontWeight.Bold
                )

                Text(order.rejectReason)
            }
        }

        // Các thao tác theo trạng thái đơn
        if (!processing) {

            when (order.status) {

                OrderStatus.PENDING.name -> {

                    if (isOwner) {

                        DetailButton("Đồng ý cho thuê") {

                            confirmStatus =
                                OrderStatus.APPROVED
                        }

                        OutlinedButton(
                            onClick = {
                                showReject = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Từ chối yêu cầu")
                        }
                    }

                    if (isRenter) {

                        Text(
                            "Đang chờ chủ đồ xác nhận.",
                            color = DetailGreen
                        )

                        DetailButton("Hủy yêu cầu") {

                            confirmStatus =
                                OrderStatus.CANCELLED
                        }
                    }
                }

                OrderStatus.APPROVED.name -> {

                    if (isRenter) {

                        DetailButton(
                            "Thanh toán",
                            onClick = onPayment
                        )

                        OutlinedButton(
                            onClick = {
                                confirmStatus =
                                    OrderStatus.CANCELLED
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Hủy đơn")
                        }
                    }
                }

                OrderStatus.PAYMENT_PENDING.name -> {

                    Text(
                        "Đang chờ xác nhận thanh toán mô phỏng.",
                        color = DetailGreen
                    )

                    if (isOwner) {

                        DetailButton(
                            "Xác nhận thanh toán mô phỏng"
                        ) {

                            confirmStatus =
                                OrderStatus.UPCOMING
                        }
                    }
                }

                OrderStatus.UPCOMING.name -> {

                    if (isOwner) {

                        DetailButton("Xác nhận đã giao đồ") {

                            confirmStatus =
                                OrderStatus.RENTING
                        }
                    }
                }

                OrderStatus.RENTING.name -> {

                    if (isRenter) {

                        DetailButton("Xác nhận đã trả đồ") {

                            confirmStatus =
                                OrderStatus.RETURNED
                        }
                    }

                    if (isOwner || isRenter) {

                        OutlinedButton(
                            onClick = {
                                confirmStatus =
                                    OrderStatus.DISPUTED
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Báo cáo vấn đề")
                        }
                    }
                }

                OrderStatus.RETURNED.name -> {

                    if (isOwner) {

                        DetailButton("Hoàn thành đơn thuê") {

                            confirmStatus =
                                OrderStatus.COMPLETED
                        }
                    }

                    if (isOwner || isRenter) {

                        OutlinedButton(
                            onClick = {
                                confirmStatus =
                                    OrderStatus.DISPUTED
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Báo cáo vấn đề")
                        }
                    }
                }

                OrderStatus.COMPLETED.name -> {

                    Text(
                        "Đơn thuê đã hoàn thành.",
                        color = DetailGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                else -> Unit
            }

        } else {

            CircularProgressIndicator(
                color = DetailGreen,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )
        }

        // Hiển thị lỗi xử lý
        if (error.isNotBlank()) {

            Text(
                error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    // Hộp thoại nhập lý do từ chối
    if (showReject) {

        AlertDialog(
            onDismissRequest = {
                showReject = false
            },

            title = {
                Text("Từ chối yêu cầu")
            },

            text = {

                OutlinedTextField(
                    value = rejectReason,

                    onValueChange = {
                        rejectReason = it
                    },

                    label = {
                        Text("Lý do từ chối")
                    },

                    modifier = Modifier.fillMaxWidth()
                )
            },

            confirmButton = {

                TextButton(
                    enabled = rejectReason.isNotBlank() &&
                            !processing,

                    onClick = {

                        showReject = false

                        onChangeStatus(
                            OrderStatus.REJECTED,
                            rejectReason.trim()
                        )
                    }
                ) {
                    Text("Xác nhận")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showReject = false
                    }
                ) {
                    Text("Quay lại")
                }
            }
        )
    }

    // Hộp thoại xác nhận trước khi đổi trạng thái
    confirmStatus?.let { status ->

        AlertDialog(
            onDismissRequest = {
                confirmStatus = null
            },

            title = {
                Text("Xác nhận thao tác")
            },

            text = {
                Text(
                    "Bạn có chắc chắn muốn cập nhật trạng thái đơn thuê?"
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !processing,

                    onClick = {

                        confirmStatus = null

                        onChangeStatus(status, "")
                    }
                ) {
                    Text("Xác nhận")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmStatus = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

// Hàm tạo thẻ nội dung chi tiết
@Composable
private fun DetailCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp),

            content = content
        )
    }
}

// Hàm hiển thị một dòng thông tin
@Composable
private fun DetailLine(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            label,
            modifier = Modifier.weight(1f),
            color = Color.Gray,
            fontSize = 13.sp
        )

        Text(
            value.ifBlank {
                "Chưa cập nhật"
            },
            modifier = Modifier.weight(1f),
            color = DetailDark,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

// Hàm tạo nút thao tác đơn thuê
@Composable
private fun DetailButton(
    title: String,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(10.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = DetailGreen
        )
    ) {
        Text(title)
    }
}

// Hàm định dạng ngày giờ thuê
private fun formatDetailDate(value: Long): String {

    return SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale("vi", "VN")
    ).format(Date(value))
}

// Hàm xem trước chi tiết đơn thuê
@Preview(
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun OrderDetailPreview() {

    MaterialTheme {

        OrderDetailContent(
            order = RentalOrder(
                id = "ORDER001",
                productName = "Fujifilm X-T5",
                renterId = "USER01",
                renterName = "Người thuê",
                ownerId = "USER02",
                ownerName = "Chủ đồ",
                location = "TP. Hồ Chí Minh",
                dailyPrice = 200_000L,
                deposit = 500_000L,
                startDate = System.currentTimeMillis(),
                endDate = System.currentTimeMillis() +
                        86_400_000L * 2,
                status = OrderStatus.PENDING.name
            ),

            uid = "USER02",
            processing = false,
            error = "",
            onBack = {},
            onPayment = {},
            onChangeStatus = { _, _ -> }
        )
    }
}