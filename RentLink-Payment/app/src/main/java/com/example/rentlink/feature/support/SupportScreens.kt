package com.example.rentlink.feature.support

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val bg = Color(0xFFF4F7F4)
private val green = Color(0xFF247568)
private val dark = Color(0xFF203D37)
private val muted = Color(0xFF687772)
private val light = Color(0xFFE1F0E9)

data class RentalNotice(val id: String, val title: String, val body: String, val time: String, val today: Boolean = true, val unread: Boolean = true, val orderId: String? = null)

@Composable
private fun SupportPage(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = dark) }
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = dark)
        Text(subtitle, fontSize = 13.sp, color = muted)
        content()
    }
}

@Composable
private fun SupportCard(tinted: Boolean = false, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = if (tinted) light else Color.White)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
    }
}

@Composable
fun NotificationScreen(notices: List<RentalNotice>, onBack: () -> Unit, onRead: (String) -> Unit, onOpenOrder: (String) -> Unit) {
    SupportPage("Thông báo", "Cập nhật mới về các hoạt động thuê của bạn.", onBack) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Hôm nay", fontWeight = FontWeight.Bold, color = dark, fontSize = 17.sp)
            Text("${notices.count { it.unread }} chưa đọc", color = green, fontSize = 12.sp, modifier = Modifier.background(light, RoundedCornerShape(8.dp)).padding(6.dp))
        }
        if (notices.none { it.today }) Text("Chưa có thông báo mới.", color = muted, fontSize = 13.sp)
        notices.filter { it.today }.forEach { NoticeCard(it, onRead, onOpenOrder) }
        Text("Trước đó", fontWeight = FontWeight.Bold, color = dark, fontSize = 17.sp)
        notices.filterNot { it.today }.forEach { NoticeCard(it, onRead, onOpenOrder) }
    }
}

@Composable
private fun NoticeCard(notice: RentalNotice, onRead: (String) -> Unit, onOpenOrder: (String) -> Unit) {
    SupportCard(notice.unread, Modifier.clickable { onRead(notice.id); notice.orderId?.let(onOpenOrder) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.Notifications, null, tint = green, modifier = Modifier.background(light, RoundedCornerShape(8.dp)).padding(7.dp).size(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(notice.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = dark)
                Text(notice.body, fontSize = 12.sp, color = muted)
                Text(notice.time, fontSize = 11.sp, color = muted)
            }
            if (notice.unread) Box(Modifier.padding(top = 6.dp).size(7.dp).background(green, RoundedCornerShape(50)))
        }
    }
}

private val questions = listOf(
    "Vì sao đơn đang chờ duyệt?" to "Yêu cầu đã được gửi đến người cho thuê. Chủ đồ cần kiểm tra lịch trống và phản hồi. Bạn có thể theo dõi trạng thái trong mục Đơn thuê.",
    "Tôi cần làm gì khi bị từ chối?" to "Xem lý do chủ đồ gửi kèm. Bạn có thể chọn thời gian khác hoặc tìm sản phẩm tương tự. Yêu cầu bị từ chối cần được xử lý theo trạng thái thanh toán của đơn.",
    "Tôi duyệt yêu cầu cho thuê ở đâu?" to "Mở Đơn thuê, chọn tab Cho thuê, rồi mở sản phẩm đang chờ duyệt. Kiểm tra người thuê và thời gian trước khi đồng ý hoặc từ chối.",
    "Khi nào tôi được hoàn tiền cọc?" to "Người cho thuê kiểm tra đồ và phụ kiện sau khi bạn trả. Tiền cọc được hoàn theo thỏa thuận giữa hai bên; RentLink không tự động xử lý tiền cọc.",
    "Có vấn đề khi giao hoặc trả đồ?" to "Giữ lại ảnh tình trạng đồ, biên lai và tin nhắn liên quan. Trao đổi với người cho thuê và lưu thông tin đơn để mô tả rõ vấn đề."
)

@Composable
fun HelpScreen(onBack: () -> Unit, onOrders: () -> Unit, onProfile: () -> Unit) {
    SupportPage("Trợ giúp", "Giải đáp cho mỗi bước thuê và cho thuê.", onBack) {
        SupportCard(true) {
            Text("Tôi có thể giúp gì cho bạn?", color = green, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Các câu trả lời thường gặp khi thuê, cho thuê và theo dõi đơn trên RentLink.", color = green, fontSize = 13.sp)
        }
        Text("Câu hỏi thường gặp", color = dark, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        questions.forEach { (question, answer) -> SupportCard {
            Text(question, color = dark, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(answer, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        } }
        SupportCard(true) {
            Text("Cần kiểm tra một đơn cụ thể?", color = green, fontWeight = FontWeight.Bold)
            Text("Mở danh sách đơn thuê để xem sản phẩm, trạng thái và thông tin liên quan.", color = green, fontSize = 12.sp)
            Button(onClick = onOrders, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp), colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("Mở danh sách đơn thuê") }
        }
        OutlinedButton(onClick = onProfile, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp)) { Text("Quay lại hồ sơ", color = green) }
    }
}

// Điểm kết nối tạm cho TV4 thay bằng màn hình Cài đặt chính thức.
@Composable
fun SettingsSupportEntry(onBack: () -> Unit, onHelp: () -> Unit, onNotifications: () -> Unit) {
    SupportPage("Cài đặt", "Thông tin tài khoản và tùy chọn của bạn.", onBack) {
        SettingsSupportRow("Thông báo", Icons.Outlined.Notifications, onNotifications)
        SettingsSupportRow("Trợ giúp", Icons.Outlined.HelpOutline, onHelp)
    }
}

@Preview(showBackground = true)
@Composable private fun HelpPreview() { MaterialTheme { HelpScreen({}, {}, {}) } }
@Preview(showBackground = true)
@Composable private fun NotificationPreview() { MaterialTheme { NotificationScreen(listOf(RentalNotice("1", "Đơn thuê được xác nhận", "Yêu cầu thuê của bạn đã được chủ đồ chấp nhận.", "5 phút trước")), {}, {}, {}) } }

@Composable
private fun SettingsSupportRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    SupportCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = green, modifier = Modifier.size(24.dp))
            Text(title, color = dark, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = muted)
        }
    }
}

@Preview(showBackground = true)
@Composable private fun SettingsSupportPreview() { MaterialTheme { SettingsSupportEntry({}, {}, {}) } }
