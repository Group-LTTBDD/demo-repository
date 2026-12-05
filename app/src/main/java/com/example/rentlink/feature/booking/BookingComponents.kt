package com.example.rentlink.feature.booking

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.rentlink.ProductImage as AsyncImage
import com.example.rentlink.feature.search.Product
import com.example.rentlink.feature.search.rentalPrice

// Bố cục chung cho các trang thuê; NavHost đã chừa vùng an toàn.
// Hàm bố cục chung cho các màn hình đặt thuê
@Composable
fun RentPage(
    title: String,
    onBack: () -> Unit,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RentBackground)
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp),

        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // Nút quay lại với khoảng cách gọn hơn
        Box(
            modifier = Modifier
                .size(40.dp)
                .clickable(onClick = onBack),

            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "←",
                fontSize = 23.sp,
                color = RentDark
            )
        }
        // Tiêu đề màn hình
        Text(
            text = title,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = RentDark
        )
        // Nội dung có thể cuộn
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
        // Nút chức năng cố định phía dưới
        footer?.invoke()
        Spacer(Modifier.height(8.dp))
    }
}
@Composable fun RentCard(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFD9E4DE))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}
@Composable fun RentButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(9.dp), colors = ButtonDefaults.buttonColors(containerColor = RentGreen)) { Text(label) }
}
@Composable fun RentHeading(text: String) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RentDark) }
@Composable fun RentLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, Modifier.weight(1f), color = Color.DarkGray); Text(value, color = RentDark, fontWeight = FontWeight.Medium) } }
@Composable fun ProductSummary(p: Product) { RentCard { Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { AsyncImage(p.image.ifBlank { "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=800" }, p.name, Modifier.size(76.dp).background(RentLight, RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit); Column { RentHeading(p.name); Text(money(daily(p)) + "/ngày", color = RentGreen) } } } }
@Composable fun RentCosts(d: RentalDraft) { RentCard { RentHeading("Chi phí thuê"); RentLine("Đơn giá", money(daily(d.product)) + "/ngày"); RentLine("Thời gian", "${d.days} ngày"); RentLine("Tiền thuê", money(d.rent)); RentLine("Cọc hoàn lại", money(deposit(d.product))); HorizontalDivider(); RentLine("Tổng thanh toán", money(d.total)) } }
