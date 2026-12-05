package com.example.rentlink.feature.post

import android.app.DatePickerDialog
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

private const val MAX_PHOTOS = 10

private val EditBackground = Color(0xFFF6F8F5)
private val EditPrimary = Color(0xFF26786A)
private val EditTextPrimary = Color(0xFF203B36)
private val EditTextSecondary = Color(0xFF63756D)
private val EditBorder = Color(0xFFDDE6E0)
private val EditSoftGreen = Color(0xFFE4F1EB)

data class EditableRentalListing(
    val photos: List<Uri> = emptyList(),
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
    val activeForRent: Boolean = true,
    val confirmed: Boolean = true
)

@Composable
fun EditRentalListingScreen(
    value: EditableRentalListing,
    onValueChange: (EditableRentalListing) -> Unit,
    onAddPhotos: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: (Uri) -> Unit,
    onSetCoverPhoto: (Int) -> Unit,
    onSave: (EditableRentalListing) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false,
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
            value.confirmed

    val canSubmit = valid && !saving

    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = EditTextPrimary
        )
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(EditBackground)
                .safeDrawingPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Chỉnh sửa bài đăng",
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = { if (canSubmit) onSave(value) },
                        enabled = canSubmit,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EditPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = EditPrimary.copy(alpha = 0.4f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            text = if (saving) "Đang lưu…" else "Lưu",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "Cập nhật thông tin đồ cho thuê của bạn.",
                    color = EditTextSecondary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Image(
                    painter = rememberPhotoPainter(uri = value.photos.firstOrNull()),
                    contentDescription = value.name.ifBlank { "Ảnh sản phẩm" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(18.dp))
                )

                if (value.photos.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ảnh đã chọn (${value.photos.size}/$MAX_PHOTOS) · Chạm ảnh để đặt làm ảnh bìa",
                            color = EditTextSecondary,
                            fontSize = 12.sp
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(value.photos, key = { _, uri -> uri.toString() }) { index, uri ->
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (index == 0) 2.dp else 1.dp,
                                            color = if (index == 0) EditPrimary else EditBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSetCoverPhoto(index) }
                                ) {
                                    Image(
                                        painter = rememberPhotoPainter(uri = uri),
                                        contentDescription = "Ảnh ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (index == 0) {
                                        Text(
                                            text = "Bìa",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp)
                                                .background(EditPrimary, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.6f))
                                            .clickable { onRemovePhoto(uri) }
                                    ) {
                                        Text("×", color = Color.White, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddPhotos,
                        enabled = value.photos.size < MAX_PHOTOS,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EditBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = EditPrimary
                        )
                    ) {
                        Text("＋ Thư viện")
                    }

                    OutlinedButton(
                        onClick = onTakePhoto,
                        enabled = value.photos.size < MAX_PHOTOS,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EditBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = EditPrimary
                        )
                    ) {
                        Text("Chụp ảnh")
                    }
                }

                Text(
                    text = "Chụp rõ toàn bộ đồ, tình trạng thực tế và phụ kiện. " +
                            "Ảnh đầu là ảnh bìa.",
                    color = EditTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                EditListingField("Tên đồ *", value.name) {
                    onValueChange(value.copy(name = it))
                }

                EditCategoryField(
                    value = value.category,
                    onChange = {
                        onValueChange(value.copy(category = it))
                    }
                )

                EditListingField(
                    label = "Mô tả *",
                    value = value.description,
                    minLines = 4
                ) {
                    onValueChange(value.copy(description = it))
                }

                EditListingField("Tình trạng *", value.condition) {
                    onValueChange(value.copy(condition = it))
                }

                EditListingField(
                    label = "Phụ kiện đi kèm *",
                    value = value.accessories,
                    minLines = 3
                ) {
                    onValueChange(value.copy(accessories = it))
                }

                EditListingField(
                    label = "Giá thuê mỗi ngày *",
                    value = value.dailyPrice,
                    keyboardType = KeyboardType.Number,
                    suffix = "₫/ngày"
                ) { input ->
                    onValueChange(
                        value.copy(dailyPrice = input.filter(Char::isDigit))
                    )
                }

                EditListingField(
                    label = "Tiền cọc hoàn lại *",
                    value = value.deposit,
                    keyboardType = KeyboardType.Number,
                    suffix = "₫"
                ) { input ->
                    onValueChange(
                        value.copy(deposit = input.filter(Char::isDigit))
                    )
                }

                EditListingField("Khu vực giao nhận *", value.area) {
                    onValueChange(value.copy(area = it))
                }

                EditListingField("Điểm hẹn", value.meetingPoint) {
                    onValueChange(value.copy(meetingPoint = it))
                }

                EditListingField(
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

                EditDateField("Từ ngày", value.availableFrom) {
                    onValueChange(value.copy(availableFrom = it))
                }

                EditDateField("Đến ngày", value.availableUntil) {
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

                EditListingField("Giờ nhận/trả", value.pickupHours) {
                    onValueChange(value.copy(pickupHours = it))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(EditSoftGreen)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Lưu ý khi chỉnh sửa",
                        color = EditPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Thay đổi áp dụng cho yêu cầu thuê mới. " +
                                "Các đơn đã xác nhận giữ nguyên thỏa thuận.",
                        color = EditPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }

                EditConfirmationRow(
                    checked = value.confirmed,
                    text = "Tôi xác nhận thông tin đúng thực tế " +
                            "và có quyền cho thuê món đồ này.",
                    onCheckedChange = {
                        onValueChange(value.copy(confirmed = it))
                    }
                )
            }
        }
    }
}

@Composable
private fun EditListingField(
    label: String,
    value: String,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    suffix: String? = null,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        EditFieldLabel(label)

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
                { Text(text, color = EditTextSecondary, fontSize = 12.sp) }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = EditPrimary,
                unfocusedBorderColor = EditBorder,
                cursorColor = EditPrimary
            )
        )
    }
}

@Composable
private fun EditCategoryField(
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
        EditFieldLabel("Danh mục *")

        Box {
            EditSelectionButton(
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
private fun EditDateField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        EditFieldLabel(label)

        EditSelectionButton(
            value = value,
            onClick = {
                val calendar = Calendar.getInstance()
                parseDate(value)?.let { calendar.time = it }

                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        onChange(
                            String.format(
                                Locale.US,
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
private fun EditSelectionButton(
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
        border = BorderStroke(1.dp, EditBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = EditTextPrimary
        )
    ) {
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
        Text("▾", color = EditTextSecondary)
    }
}

@Composable
private fun EditConfirmationRow(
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
                checkedColor = EditPrimary,
                uncheckedColor = EditTextSecondary
            )
        )

        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(top = 10.dp),
            color = EditTextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun EditFieldLabel(text: String) {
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
        SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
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
    var listing by remember { mutableStateOf(EditableRentalListing()) }
    EditRentalListingScreen(
        value = listing,
        onValueChange = { listing = it },
        onAddPhotos = {},
        onTakePhoto = {},
        onRemovePhoto = {},
        onSetCoverPhoto = {},
        onSave = {}
    )
}