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

@Composable
fun PaymentScreen(draft: RentalDraft, onBack: () -> Unit, onPaid: (Boolean) -> Unit) {
    var full by rememberSaveable(draft.id) { mutableStateOf(draft.fullPayment) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    val cọc = deposit(draft.product)
    val amount = if (full) draft.total else cọc
    val clipboard = LocalClipboardManager.current
    val code = "COC " + draft.id.take(8).uppercase()
    RentPage("Thanh toán", onBack, footer = {
        if (draft.status == "AWAITING_PAYMENT") {
            RentLine("Cần chuyển ngay", money(amount))
            RentButton("Đã chuyển khoản") { showConfirm = true }
            Text("Chỉ xác nhận mô phỏng, không chuyển tiền thật.", fontSize = 11.sp, color = Color.Gray)
        } else RentButton("Quay lại", onClick = onBack)
    }) {
        ProductSummary(draft.product)
        RentCard {
            RentHeading("Thông tin thuê")
            RentLine("Chủ đồ", draft.product.ownerName.ifBlank { "Chưa cập nhật" })
            RentLine("Nhận đồ", formatPaymentDate(draft.start))
            RentLine("Trả đồ", formatPaymentDate(draft.end))
            RentLine("Thời gian thuê", "${draft.days} ngày")
            Text("Nhận trực tiếp: " + draft.product.location.ifBlank { "Chưa cập nhật" }, fontSize = 12.sp, color = Color.Gray)
        }
        if (draft.status == "AWAITING_PAYMENT") {
            RentCard {
                RentHeading("Hình thức thanh toán")
                PaymentOption(!full, "Cọc online + Thuê tiền mặt", "Chuyển ${money(cọc)} tiền cọc. Trả ${money(draft.rent)} khi nhận đồ.") { full = false }
                PaymentOption(full, "Thanh toán online toàn bộ", "Chuyển ${money(draft.total)} gồm tiền thuê và tiền cọc.") { full = true }
            }
            RentCard {
                RentHeading("Chi tiết thanh toán")
                RentLine("Tiền thuê · ${draft.days} ngày", money(draft.rent))
                RentLine("Tiền cọc hoàn lại", money(cọc))
                Surface(color = RentLight, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Cần chuyển khoản ngay", color = RentGreen, fontSize = 12.sp)
                        Text(money(amount), color = RentGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(if (full) "Đã bao gồm tiền thuê và tiền cọc." else "Tiền thuê ${money(draft.rent)} trả khi nhận đồ.", fontSize = 12.sp, color = Color.Gray)
            }
            RentCard {
                RentHeading("Chuyển khoản cho Admin")
                Text("Thông tin tài khoản chưa được cấu hình.", fontSize = 12.sp, color = Color.Gray)
                TransferField("Ngân hàng", "Chưa cập nhật", null)
                TransferField("Số tài khoản", "Chưa cập nhật", null)
                TransferField("Tên tài khoản", "Chưa cập nhật", null)
                TransferField("Nội dung chuyển khoản", code) { clipboard.setText(AnnotatedString(code)) }
                Text("Không thực hiện giao dịch thật khi chưa có tài khoản chính thức.", fontSize = 12.sp, color = Color.Gray)
                Surface(color = RentLight, shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Admin giữ ${money(cọc)} tiền cọc", color = RentGreen, fontWeight = FontWeight.SemiBold)
                        Text("Tiền cọc được hoàn theo thỏa thuận sau khi trả đồ.", fontSize = 12.sp, color = RentDark)
                    }
                }
            }
        } else {
            RentCard {
                RentHeading("Đang chờ xác nhận thanh toán")
                RentLine("Số tiền đã xác nhận (mô phỏng)", money(draft.amountToTransfer))
            }
        }
    }
    if (showConfirm) AlertDialog(onDismissRequest = { showConfirm = false }, title = { Text("Xác nhận chuyển khoản") }, text = { Text("Xác nhận mô phỏng ${money(amount)} cho đơn thuê này?") }, confirmButton = { TextButton(onClick = { showConfirm = false; onPaid(full) }) { Text("Xác nhận") } }, dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Hủy") } })
}

@Composable
private fun PaymentOption(selected: Boolean, title: String, detail: String, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), color = if (selected) RentLight else Color.White, shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, if (selected) RentGreen else Color(0xFFD9E4DE))) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = RentGreen))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = RentDark, fontSize = 14.sp)
                Text(detail, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun TransferField(label: String, value: String, copy: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Medium, color = RentDark)
        }
        TextButton(onClick = { copy?.invoke() }, enabled = copy != null) { Text("Copy", color = if (copy != null) RentGreen else Color.Gray) }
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