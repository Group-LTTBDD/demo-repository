package com.example.rentlink.feature.support

import androidx.compose.foundation.BorderStroke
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

data class RentalNotice(val id: String, val title: String, val body: String, val time: String, val today: Boolean = true, val unread: Boolean = true, val orderId: String? = null, val createdAt: Long = 0L)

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
    SupportPage("Thông báo", "Lịch sử thông báo đơn thuê của bạn.", onBack) {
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

// Nội dung câu hỏi thường gặp theo giao diện mẫu.
private val questions = listOf(
    "Vì sao đơn đang chờ duyệt?" to "Yêu cầu đã được gửi đến người cho thuê. Chủ đồ cần kiểm tra lịch trống và phản hồi. Bạn chưa cần thanh toán khi chưa được đồng ý.",
    "Tôi cần làm gì khi bị từ chối?" to "Xem lý do chủ đồ gửi kèm. Bạn có thể chọn thời gian khác hoặc tìm sản phẩm tương tự. Yêu cầu bị từ chối không phát sinh tiền thuê và tiền cọc.",
    "Tôi duyệt yêu cầu cho thuê ở đâu?" to "Mở Đơn thuê, chọn tab Cho thuê, rồi mở sản phẩm đang chờ duyệt. Kiểm tra người thuê và thời gian trước khi đồng ý hoặc từ chối.",
    "Khi nào tôi được hoàn tiền cọc?" to "Người cho thuê kiểm tra đồ và phụ kiện sau khi bạn trả. Tiền cọc được hoàn theo thỏa thuận giữa hai bên; RentLink không tự động xử lý tiền cọc.",
    "Có vấn đề khi giao hoặc trả đồ?" to "Giữ lại ảnh tình trạng đồ, biên lai và tin nhắn liên quan. Trao đổi với người cho thuê và lưu thông tin đơn để mô tả rõ vấn đề."
)

// Hiển thị thẻ trợ giúp theo mẫu, có viền nhẹ đối với thẻ trắng.
@Composable
private fun HelpCard(tinted: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (tinted) light else Color.White),
        border = if (tinted) null else BorderStroke(1.dp, Color(0xFFE5E9E5))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
    }
}

// Hiển thị màn hình trợ giúp và giữ nguyên các callback điều hướng.
@Composable
fun HelpScreen(onBack: () -> Unit, onOrders: () -> Unit, onProfile: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = dark, modifier = Modifier.size(20.dp))
            }
            Text("Trợ giúp", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = dark)
            Text("Giải đáp cho mỗi bước thuê và cho thuê.", fontSize = 13.sp, color = muted)
        }
        HelpCard(true) {
            Text("Tôi có thể giúp gì cho bạn?", color = green, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Các câu trả lời thường gặp khi thuê, cho thuê và theo dõi đơn trên RentLink.", color = green, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Text("Câu hỏi thường gặp", color = dark, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        questions.forEach { (question, answer) ->
            HelpCard {
                Text(question, color = dark, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(answer, color = muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        HelpCard(true) {
            Text("Cần kiểm tra một đơn cụ thể?", color = green, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Mở danh sách đơn thuê để xem sản phẩm, trạng thái và thông tin liên quan.", color = green, fontSize = 13.sp, lineHeight = 19.sp)
            Button(onClick = onOrders, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(9.dp), colors = ButtonDefaults.buttonColors(containerColor = green)) {
                Text("Mở danh sách đơn thuê", fontSize = 13.sp)
            }
        }
        OutlinedButton(onClick = onProfile, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, Color(0xFFE5E9E5)), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = green)) {
            Text("Quay lại hồ sơ", fontSize = 13.sp)
        }
        Spacer(Modifier.height(12.dp))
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

// Xem trước giao diện trợ giúp trong Android Studio.
@Preview(showBackground = true, widthDp = 360, heightDp = 1200)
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
