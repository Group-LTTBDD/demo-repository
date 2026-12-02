package com.example.rentlink.feature.booking

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Locale

// Hàm hiển thị màn hình thanh toán đơn thuê
@Composable
fun PaymentScreen(
    draft: RentalDraft,
    onBack: () -> Unit,
    onPaid: () -> Unit
) {

    // Trạng thái xác nhận thanh toán
    var showConfirm by remember {
        mutableStateOf(false)
    }

    RentPage(
        title = "Thanh toán",
        onBack = onBack,

        // Nút chức năng cố định phía dưới
        footer = {
            when (draft.status) {

                "AWAITING_PAYMENT" -> {
                    RentButton("Xác nhận thanh toán") {
                        showConfirm = true
                    }
                }

                "PAYMENT_PENDING" -> {
                    RentButton(
                        label = "Quay lại",
                        onClick = onBack
                    )
                }
            }
        }
    ) {

        Text(
            text = "Kiểm tra thông tin đơn thuê của bạn.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        // Thông tin sản phẩm
        ProductSummary(draft.product)

        // Thông tin đơn thuê
        RentCard {

            RentHeading("Thông tin thuê")

            RentLine(
                "Mã đơn",
                draft.id.take(8).uppercase()
            )

            RentLine(
                "Nhận đồ",
                formatPaymentDate(draft.start)
            )

            RentLine(
                "Trả đồ",
                formatPaymentDate(draft.end)
            )

            RentLine(
                "Thời gian thuê",
                "${draft.days} ngày"
            )

            HorizontalDivider(
                color = Color(0xFFD9E4DE)
            )

            Text(
                text = "Chủ đồ: ${
                    draft.product.ownerName.ifBlank {
                        "Chưa cung cấp"
                    }
                }",
                fontSize = 13.sp,
                color = RentDark
            )
        }

        // Bảng chi phí thuê
        RentCosts(draft)

        when (draft.status) {

            "AWAITING_PAYMENT" -> {

                // Phương thức thanh toán
                RentCard {

                    RentHeading("Phương thức thanh toán")

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = RentLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {

                        Text(
                            text = "✓ Chuyển khoản cho chủ đồ",
                            modifier = Modifier.padding(12.dp),
                            color = RentGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HorizontalDivider()

                    RentHeading("Thông tin chuyển khoản")

                    RentLine(
                        "Người nhận",
                        draft.product.ownerName.ifBlank {
                            "Chưa cập nhật"
                        }
                    )

                    RentLine(
                        "Ngân hàng",
                        "Chưa cập nhật"
                    )

                    RentLine(
                        "Số tài khoản",
                        "Chưa cập nhật"
                    )

                    RentLine(
                        "Nội dung",
                        draft.id.take(8).uppercase()
                    )

                    HorizontalDivider()

                    RentLine(
                        "Số tiền",
                        money(draft.total)
                    )
                }

                // Thông tin tiền cọc
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = RentLight,
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        RentHeading("Thông tin tiền cọc")

                        Text(
                            text = "Tiền cọc ${
                                money(deposit(draft.product))
                            } được hoàn lại theo thỏa thuận.",
                            color = RentGreen,
                            fontSize = 13.sp
                        )
                    }
                }

                // Thông báo đây là chức năng mô phỏng
                Text(
                    text = "Đây là thanh toán mô phỏng. " +
                            "Không thực hiện chuyển tiền thật.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            "PAYMENT_PENDING" -> {

                // Hiển thị trạng thái chờ xác nhận
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = RentLight,
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "✓ Đã gửi xác nhận",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = RentGreen
                        )

                        Text(
                            text = "Đang chờ chủ đồ xác nhận.",
                            color = RentDark
                        )

                        Text(
                            text = "Trạng thái mô phỏng, " +
                                    "chưa có giao dịch tiền thật.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            else -> {

                Text(
                    text = "Đơn không ở trạng thái " +
                            "có thể thanh toán.",
                    color = Color.Gray
                )
            }
        }
    }

    // Hộp thoại xác nhận thanh toán mô phỏng
    if (showConfirm) {

        AlertDialog(
            onDismissRequest = {
                showConfirm = false
            },

            title = {
                Text("Xác nhận thanh toán")
            },

            text = {
                Text(
                    "Bạn có muốn xác nhận thanh toán " +
                            "mô phỏng cho đơn thuê này không?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        onPaid()
                    }
                ) {
                    Text(
                        "Xác nhận",
                        color = RentGreen
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

// Hàm định dạng ngày giờ thuê
private fun formatPaymentDate(value: Long): String {

    return SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale("vi", "VN")
    ).format(value)
}

// Hàm xem trước giao diện thanh toán
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun PaymentPreview() {

    MaterialTheme {

        PaymentScreen(
            draft = RentalDraft(
                product = previewProduct,
                start = System.currentTimeMillis() + DAY_MS,
                end = System.currentTimeMillis() + 3 * DAY_MS,
                id = "RENT0001",
                status = "AWAITING_PAYMENT"
            ),
            onBack = {},
            onPaid = {}
        )
    }
}