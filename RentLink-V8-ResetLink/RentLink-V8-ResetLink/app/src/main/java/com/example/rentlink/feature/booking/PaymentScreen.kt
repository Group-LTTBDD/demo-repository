package com.example.rentlink.feature.booking

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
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
    onPaid: (Boolean) -> Unit
) {

    // Lưu hình thức thanh toán được chọn
    var full by rememberSaveable(draft.id) {
        mutableStateOf(draft.fullPayment)
    }

    // Trạng thái hộp thoại xác nhận
    var showConfirm by rememberSaveable(draft.id) {
        mutableStateOf(false)
    }

    // Tính tiền cọc và số tiền cần thanh toán
    val coc = deposit(draft.product)
    val amount = if (full) draft.total else coc

    // Công cụ sao chép nội dung chuyển khoản
    val clipboard = LocalClipboardManager.current

    // Tạo nội dung chuyển khoản theo ID đơn thuê
    val code = "COC " + draft.id.take(8).uppercase()

    RentPage(
        "Thanh toán",
        onBack,
        footer = {

            // Chỉ cho phép xác nhận khi đơn đang chờ thanh toán
            if (draft.status == "AWAITING_PAYMENT") {

                RentLine(
                    "Cần chuyển ngay",
                    money(amount)
                )

                RentButton("Đã chuyển khoản") {
                    showConfirm = true
                }

                Text(
                    "Chỉ xác nhận mô phỏng, không chuyển tiền thật.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

            } else {
                RentButton("Quay lại", onClick = onBack)
            }
        }
    ) {

        // Hiển thị thông tin sản phẩm
        ProductSummary(draft.product)

        // Thông tin đơn thuê
        RentCard {

            RentHeading("Thông tin thuê")

            RentLine(
                "Chủ đồ",
                draft.product.ownerName.ifBlank {
                    "Chưa cập nhật"
                }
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

            Text(
                "Nhận trực tiếp: " +
                        draft.product.location.ifBlank {
                            "Chưa cập nhật"
                        },
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        if (draft.status == "AWAITING_PAYMENT") {

            // Lựa chọn hình thức thanh toán
            RentCard {

                RentHeading("Hình thức thanh toán")

                PaymentOption(
                    selected = !full,
                    title = "Cọc online + Thuê tiền mặt",
                    detail = "Chuyển ${money(coc)} tiền cọc. " +
                            "Trả ${money(draft.rent)} khi nhận đồ."
                ) {
                    full = false
                }

                PaymentOption(
                    selected = full,
                    title = "Thanh toán online toàn bộ",
                    detail = "Chuyển ${money(draft.total)} " +
                            "gồm tiền thuê và tiền cọc."
                ) {
                    full = true
                }
            }

            // Hiển thị chi tiết số tiền
            RentCard {

                RentHeading("Chi tiết thanh toán")

                RentLine(
                    "Tiền thuê · ${draft.days} ngày",
                    money(draft.rent)
                )

                RentLine(
                    "Tiền cọc hoàn lại",
                    money(coc)
                )

                Surface(
                    color = RentLight,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(Modifier.padding(12.dp)) {

                        Text(
                            "Cần chuyển khoản ngay",
                            color = RentGreen,
                            fontSize = 12.sp
                        )

                        Text(
                            money(amount),
                            color = RentGreen,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(if (full) { "Đã bao gồm tiền thuê và tiền cọc." } else { "Tiền thuê ${money(draft.rent)} trả khi nhận đồ." }, fontSize = 12.sp, color = Color.Gray)
            }
            // Thông tin chuyển khoản mô phỏng
            RentCard {
                RentHeading("Chuyển khoản cho Admin")
                Text("Thông tin tài khoản chưa được cấu hình.", fontSize = 12.sp, color = Color.Gray)
                TransferField("Ngân hàng", "Chưa cập nhật", null)
                TransferField("Số tài khoản", "Chưa cập nhật", null)
                TransferField("Tên tài khoản", "Chưa cập nhật", null)
                // Sao chép nội dung chuyển khoản
                TransferField("Nội dung chuyển khoản", code) { clipboard.setText(AnnotatedString(code)) }
                Text("Không thực hiện giao dịch thật khi chưa có tài khoản chính thức.", fontSize = 12.sp, color = Color.Gray)
                Surface(color = RentLight, shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Admin giữ ${money(coc)} tiền cọc", color = RentGreen, fontWeight = FontWeight.SemiBold)
                        Text("Tiền cọc được hoàn theo thỏa thuận sau khi trả đồ.", fontSize = 12.sp, color = RentDark)
                    }
                }
            }

        } else {
            // Hiển thị trạng thái sau khi xác nhận mô phỏng
            RentCard {
                RentHeading("Đang chờ xác nhận thanh toán")
                RentLine("Số tiền đã xác nhận (mô phỏng)", money(draft.amountToTransfer))
            }
        }
    }
    // Hộp thoại xác nhận thanh toán mô phỏng
    if (showConfirm && draft.status == "AWAITING_PAYMENT") {
        AlertDialog(onDismissRequest = { showConfirm = false },
            title = { Text("Xác nhận chuyển khoản") },
            text = { Text("Xác nhận mô phỏng ${money(amount)} cho đơn thuê này?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        // Truyền hình thức thanh toán về NavHost
                        onPaid(full)
                    }) { Text("Xác nhận") }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Hủy") } }
        )
    }
}

// Hàm hiển thị một lựa chọn thanh toán
@Composable
private fun PaymentOption(selected: Boolean, title: String, detail: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) { RentLight } else { Color.White },
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, if (selected) { RentGreen } else { Color(0xFFD9E4DE) })) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = RentGreen))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                // Tên hình thức thanh toán
                Text(title, fontWeight = FontWeight.SemiBold, color = RentDark, fontSize = 14.sp)
                // Mô tả hình thức thanh toán
                Text(detail, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

// Hàm hiển thị thông tin chuyển khoản và nút sao chép
@Composable
private fun TransferField(label: String, value: String, copy: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Medium, color = RentDark)
        }
        TextButton(onClick = { copy?.invoke() }, enabled = copy != null) { Text("Copy", color = if (copy != null) { RentGreen } else { Color.Gray }) }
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
@Preview(showBackground = true, showSystemUi = true, widthDp = 393, heightDp = 852)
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