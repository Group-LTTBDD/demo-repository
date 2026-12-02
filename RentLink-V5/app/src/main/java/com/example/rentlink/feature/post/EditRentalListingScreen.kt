package com.example.rentlink.feature.post


import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Background = Color(0xFFF6F8F5)
private val Primary = Color(0xFF26786A)
private val TextPrimary = Color(0xFF203B36)
private val TextSecondary = Color(0xFF63756D)
private val Border = Color(0xFFDDE6E0)
private val SoftGreen = Color(0xFFE4F1EB)

data class RentalListing(
    val name: String = "Máy chiếu Epson EB-E01",
    val category: String = "Thiết bị điện tử",
    val description: String =
        "Máy chiếu gọn nhẹ, phù hợp học nhóm và thuyết trình. " +
                "Có cổng HDMI, hình ảnh rõ trong phòng tối. " +
                "Mình hướng dẫn kết nối khi giao máy.",
    val condition: String = "Rất tốt · đã thử máy ngày 14/10/2026",
    val tested: Boolean = true,
    val accessories: String =
        "Dây nguồn, cáp HDMI 2 m, điều khiển, túi đựng.",
    val dailyPrice: String = "150000",
    val deposit: String = "1000000",
    val area: String = "Quận 3, TP.HCM",
    val meetingPoint: String =
        "Cổng Trường Đại học Mở, 97 Võ Văn Tần",
    val deliveryMethod: String =
        "Gặp trực tiếp · không giao tận nơi",
    val availableFrom: String = "20/10/2026",
    val availableUntil: String = "31/10/2026",
    val pickupHours: String = "09:00–18:00 · hẹn trước",
    val confirmed: Boolean = true
) {
    companion object {
        // Bài đăng trống cho tab "Đăng đồ": ngày mặc định hôm nay -> +7 ngày.
        fun blank(): RentalListing {
            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
            val today = Calendar.getInstance()
            val nextWeek = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 7) }
            return RentalListing(
                name = "",
                category = "Thiết bị điện tử",
                description = "",
                condition = "",
                tested = true,
                accessories = "",
                dailyPrice = "",
                deposit = "",
                area = "",
                meetingPoint = "",
                deliveryMethod = "",
                availableFrom = fmt.format(today.time),
                availableUntil = fmt.format(nextWeek.time),
                pickupHours = "",
                confirmed = false
            )
        }
    }
}

@Composable
fun EditRentalListingScreen(
    value: RentalListing,
    onValueChange: (RentalListing) -> Unit,
    cover: Painter,
    onManagePhotos: () -> Unit,
    onSave: (RentalListing) -> Unit,
    modifier: Modifier = Modifier,
    onMore: () -> Unit = {},
    saving: Boolean = false,
    title: String = "Chỉnh sửa bài đăng",
    subtitle: String = "Cập nhật thông tin đồ cho thuê của bạn.",
    saveLabel: String = "Lưu thay đổi",
    fontFamily: FontFamily = FontFamily.SansSerif
) {
    val price = value.dailyPrice.toLongOrNull()
    val deposit = value.deposit.toLongOrNull()

    val valid = value.name.isNotBlank() &&
            value.category.isNotBlank() &&
            value.description.isNotBlank() &&
            value.condition.isNotBlank() &&
            value.accessories.isNotBlank() &&
            value.area.isNotBlank() &&
            value.deliveryMethod.isNotBlank() &&
            price != null && price > 0 &&
            deposit != null && deposit >= 0 &&
            validDateRange(value.availableFrom, value.availableUntil) &&
            value.tested &&
            value.confirmed

    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = TextPrimary
        )
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Background)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "rentlink",
                        color = Primary,
                        fontSize = 22.sp
                    )

                    Text(
                        text = "⋯",
                        color = Primary,
                        fontSize = 24.sp,
                        modifier = Modifier.clickable(onClick = onMore)
                    )
                }

                Text(
                    text = title,
                    fontSize = 26.sp,
                    lineHeight = 39.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = subtitle,
                    color = TextSecondary
                )
            }

            Image(
                painter = cover,
                contentDescription = "Ảnh bìa bài đăng",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            OutlinedButton(
                onClick = onManagePhotos,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Primary
                )
            ) {
                Text("Thêm ảnh & sắp xếp")
            }

            Text(
                text = "Chụp rõ toàn bộ đồ, tình trạng thực tế và phụ kiện. " +
                        "Ảnh đầu là ảnh bìa.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            ListingField("Tên đồ *", value.name) {
                onValueChange(value.copy(name = it))
            }

            CategoryField(
                value = value.category,
                onChange = {
                    onValueChange(value.copy(category = it))
                }
            )

            ListingField(
                label = "Mô tả *",
                value = value.description,
                minLines = 4
            ) {
                onValueChange(value.copy(description = it))
            }

            ListingField("Tình trạng *", value.condition) {
                onValueChange(value.copy(condition = it))
            }


            ListingField(
                label = "Phụ kiện đi kèm *",
                value = value.accessories,
                minLines = 3
            ) {
                onValueChange(value.copy(accessories = it))
            }

            ListingField(
                label = "Giá thuê mỗi ngày *",
                value = value.dailyPrice,
                keyboardType = KeyboardType.Number,
                suffix = "₫/ngày"
            ) { input ->
                onValueChange(
                    value.copy(dailyPrice = input.filter(Char::isDigit))
                )
            }

            ListingField(
                label = "Tiền cọc hoàn lại *",
                value = value.deposit,
                keyboardType = KeyboardType.Number,
                suffix = "₫"
            ) { input ->
                onValueChange(
                    value.copy(deposit = input.filter(Char::isDigit))
                )
            }

            ListingField("Khu vực giao nhận *", value.area) {
                onValueChange(value.copy(area = it))
            }

            ListingField("Điểm hẹn", value.meetingPoint) {
                onValueChange(value.copy(meetingPoint = it))
            }

            ListingField(
                "Phương thức giao nhận *",
                value.deliveryMethod
            ) {
                onValueChange(value.copy(deliveryMethod = it))
            }

            Text(
                text = "Lịch có thể thuê *",
                fontSize = 18.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.SemiBold
            )

            DateField("Từ ngày", value.availableFrom) {
                onValueChange(value.copy(availableFrom = it))
            }

            DateField("Đến ngày", value.availableUntil) {
                onValueChange(value.copy(availableUntil = it))
            }

            if (!validDateRange(
                    value.availableFrom,
                    value.availableUntil
                )
            ) {
                Text(
                    text = "Ngày kết thúc phải từ ngày bắt đầu trở đi.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            ListingField("Giờ nhận/trả", value.pickupHours) {
                onValueChange(value.copy(pickupHours = it))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SoftGreen)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Lưu ý khi chỉnh sửa",
                    color = Primary,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Thay đổi áp dụng cho yêu cầu thuê mới. " +
                            "Các đơn đã xác nhận giữ nguyên thỏa thuận.",
                    color = Primary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }

            ConfirmationRow(
                checked = value.confirmed,
                text = "Tôi xác nhận thông tin đúng thực tế " +
                        "và có quyền cho thuê món đồ này.",
                onCheckedChange = {
                    onValueChange(value.copy(confirmed = it))
                }
            )

            Button(
                onClick = { onSave(value) },
                enabled = valid && !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                )
            ) {
                Text(if (saving) "Đang lưu…" else saveLabel)
            }
        }
    }
}

@Composable
private fun ListingField(
    label: String,
    value: String,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    suffix: String? = null,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        FieldLabel(label)

        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = minLines,
            singleLine = minLines == 1,
            textStyle = LocalTextStyle.current,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),
            shape = RoundedCornerShape(10.dp),
            suffix = suffix?.let { text ->
                { Text(text, color = TextSecondary, fontSize = 12.sp) }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Primary,
                unfocusedBorderColor = Border,
                cursorColor = Primary
            )
        )
    }
}

@Composable
private fun CategoryField(
    value: String,
    onChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val categories = listOf(
        "Thiết bị điện tử",
        "Thể thao",
        "Trang phục",
        "Phụ kiện",
        "Văn phòng phẩm",
        "Đồ gia dụng",
        "Khác"
    )

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        FieldLabel("Danh mục *")

        Box {
            SelectionButton(
                value = value,
                onClick = { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            onChange(category)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DateField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        FieldLabel(label)

        SelectionButton(
            value = value,
            onClick = {
                val calendar = Calendar.getInstance()
                parseDate(value)?.let { calendar.time = it }

                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        onChange(
                            String.format(
                                Locale.ROOT,
                                "%02d/%02d/%04d",
                                day, month + 1, year
                            )
                        )
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        )
    }
}

@Composable
private fun SelectionButton(
    value: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        border = BorderStroke(1.dp, Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = TextPrimary
        )
    ) {
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
        Text("▾", color = TextSecondary)
    }
}

@Composable
private fun ConfirmationRow(
    checked: Boolean,
    text: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Primary,
                uncheckedColor = TextSecondary
            )
        )

        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(top = 10.dp),
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    )
}

private fun parseDate(value: String): Date? {
    if (!value.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) return null

    return runCatching {
        SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply {
            isLenient = false
        }.parse(value)
    }.getOrNull()
}

private fun validDateRange(from: String, until: String): Boolean {
    val start = parseDate(from) ?: return false
    val end = parseDate(until) ?: return false
    return !end.before(start)
}

@Preview(showBackground = true)
@Composable
private fun EditRentalListingScreenPreview() {
    var listing by remember { mutableStateOf(RentalListing()) }
    EditRentalListingScreen(
        value = listing,
        onValueChange = { listing = it },
        cover = ColorPainter(Color(0xFFBFD8D2)),
        onManagePhotos = {},
        onSave = {}
    )
}
