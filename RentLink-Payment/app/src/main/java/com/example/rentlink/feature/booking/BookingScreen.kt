package com.example.rentlink.feature.booking

import android.app.TimePickerDialog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.feature.search.Product
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Hàm đưa thời gian về đầu ngày
private fun dayOnly(ms: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

// Hàm kết hợp ngày và giờ thuê
private fun combineDateTime(
    day: Long,
    hour: Int,
    minute: Int
): Long {
    return Calendar.getInstance().apply {
        timeInMillis = dayOnly(day)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }.timeInMillis
}

// Hàm định dạng ngày và giờ
private fun formatBookingDate(value: Long): String {
    return SimpleDateFormat(
        "dd/MM/yyyy - HH:mm",
        Locale("vi", "VN")
    ).format(value)
}

// Hàm hiển thị màn hình chọn thời gian thuê
@Composable
fun BookingScreen(
    product: Product,
    onBack: () -> Unit,
    onSubmit: (Long, Long) -> Unit
) {

    // Ngày nhận và ngày trả mặc định
    var startDay by rememberSaveable {
        mutableLongStateOf(
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis.let { dayOnly(it) }
        )
    }

    var endDay by rememberSaveable {
        mutableLongStateOf(startDay)
    }

    // Giờ nhận đồ
    var startHour by rememberSaveable {
        mutableIntStateOf(9)
    }

    var startMinute by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Giờ trả đồ
    var endHour by rememberSaveable {
        mutableIntStateOf(17)
    }

    var endMinute by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Trạng thái chọn khoảng ngày thuê
    var choosingEnd by rememberSaveable {
        mutableStateOf(false)
    }

    var rangeChosen by rememberSaveable {
        mutableStateOf(false)
    }

    val start = combineDateTime(
        startDay,
        startHour,
        startMinute
    )

    val end = combineDateTime(
        endDay,
        endHour,
        endMinute
    )

    // Kiểm tra thời gian thuê hợp lệ
    val valid = rangeChosen &&
            validRental(product, start, end)

    // Tạo thông tin đơn thuê để tính chi phí
    val draft = if (valid) {
        RentalDraft(
            product = product,
            start = start,
            end = end,
            id = "preview"
        )
    } else {
        null
    }

    RentPage(
        title = "Chọn thời gian thuê",
        onBack = onBack,

        footer = {
            RentButton(
                label = if (draft != null) {
                    "Tiếp tục · ${money(draft.total)}"
                } else {
                    "Tiếp tục"
                },

                enabled = valid,

                onClick = {
                    if (valid) {
                        onSubmit(start, end)
                    }
                }
            )
        }
    ) {

        Text(
            text = "Chọn ngày nhận và trả đồ.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        // Thông tin sản phẩm đang thuê
        ProductSummary(product)

        // Lịch chọn khoảng thời gian thuê
        RentCard {

            Text(
                text = if (choosingEnd) {
                    "Chọn ngày trả đồ"
                } else {
                    "Chọn ngày nhận đồ"
                },
                color = RentGreen,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )

            RentalCalendar(
                start = startDay,
                end = endDay,
                product = product
            ) { day ->

                // Lần đầu chọn ngày nhận
                if (!choosingEnd || day < startDay) {

                    startDay = day
                    endDay = day
                    choosingEnd = true
                    rangeChosen = false

                } else {

                    // Lần tiếp theo chọn ngày trả
                    endDay = day
                    choosingEnd = false
                    rangeChosen = true
                }
            }
        }

        // Ô chọn thời gian nhận đồ
        BookingTimeField(
            label = "Nhận đồ - thời gian",
            dateTime = start,
            hour = startHour,
            minute = startMinute
        ) { hour, minute ->

            startHour = hour
            startMinute = minute
        }

        // Ô chọn thời gian trả đồ
        BookingTimeField(
            label = "Trả đồ - thời gian",
            dateTime = end,
            hour = endHour,
            minute = endMinute
        ) { hour, minute ->

            endHour = hour
            endMinute = minute
        }

        // Hiển thị chi phí khi thời gian hợp lệ
        if (draft != null) {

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

                    Text(
                        text = "${draft.days} ngày thuê",
                        color = RentGreen,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Mỗi 24 giờ được tính là một ngày. " +
                                "Thời gian lẻ được làm tròn lên.",
                        color = RentGreen,
                        fontSize = 12.sp
                    )
                }
            }

            // Bảng chi phí thuê và tiền cọc
            RentCosts(draft)

        } else {

            Text(
                text = if (!rangeChosen) {
                    "Vui lòng chọn ngày nhận và ngày trả."
                } else {
                    "Thời gian thuê không hợp lệ."
                },

                color = if (!rangeChosen) {
                    Color.Gray
                } else {
                    MaterialTheme.colorScheme.error
                },

                fontSize = 12.sp
            )
        }

        // Ghi chú khi chưa có dữ liệu lịch thực tế
        if (product.availableFrom == null ||
            product.availableUntil == null
        ) {

            Text(
                text = "Lịch khả dụng chưa được đồng bộ " +
                        "với dữ liệu của chủ đồ.",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

// Hàm hiển thị ô ngày giờ và mở bảng chọn giờ
@Composable
private fun BookingTimeField(
    label: String,
    dateTime: Long,
    hour: Int,
    minute: Int,
    onChange: (Int, Int) -> Unit
) {

    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = RentDark
        )

        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {

                    // Mở bảng chọn giờ của Android
                    TimePickerDialog(
                        context,
                        { _, selectedHour, selectedMinute ->

                            onChange(
                                selectedHour,
                                selectedMinute
                            )
                        },
                        hour,
                        minute,
                        true
                    ).show()
                },

            shape = RoundedCornerShape(8.dp),

            colors = CardDefaults.outlinedCardColors(
                containerColor = Color.White
            ),

            border = BorderStroke(
                1.dp,
                Color(0xFFD9E4DE)
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = formatBookingDate(dateTime),
                    fontSize = 13.sp,
                    color = RentDark
                )

                Text(
                    text = "◷",
                    fontSize = 20.sp,
                    color = RentGreen
                )
            }
        }
    }
}

// Hàm hiển thị lịch chọn ngày thuê
@Composable
private fun RentalCalendar(
    start: Long,
    end: Long,
    product: Product,
    onDay: (Long) -> Unit
) {

    // Số tháng di chuyển so với tháng hiện tại
    var offset by rememberSaveable {
        mutableIntStateOf(0)
    }

    val today = dayOnly(System.currentTimeMillis())

    val month = Calendar.getInstance().apply {

        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, offset)

        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    // Xác định vị trí ngày đầu tiên trong tuần
    val first =
        (month.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val count =
        month.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Thanh chuyển tháng
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        TextButton(
            enabled = offset > 0,
            onClick = { offset-- }
        ) {
            Text("‹", fontSize = 22.sp)
        }

        Text(
            text = "Tháng ${month.get(Calendar.MONTH) + 1}, " +
                    "${month.get(Calendar.YEAR)}",

            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = RentDark
        )

        TextButton(
            onClick = { offset++ }
        ) {
            Text("›", fontSize = 22.sp)
        }
    }

    // Hiển thị thứ trong tuần
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        listOf(
            "T2", "T3", "T4",
            "T5", "T6", "T7", "CN"
        ).forEach { title ->

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }
    }

    Spacer(Modifier.height(4.dp))

    // Hiển thị từng tuần trong tháng
    repeat((first + count + 6) / 7) { week ->

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            repeat(7) { col ->

                val number =
                    week * 7 + col - first + 1

                val exists = number in 1..count

                val day = (month.clone() as Calendar)
                    .apply {
                        set(Calendar.DAY_OF_MONTH, number)
                    }.timeInMillis

                val availableFrom = product.availableFrom
                val availableUntil = product.availableUntil

                // Kiểm tra ngày có thể chọn
                val enabled = exists &&
                        day >= today &&
                        product.available != false &&
                        (availableFrom == null ||
                                day >= dayOnly(availableFrom)) &&
                        (availableUntil == null ||
                                day <= dayOnly(availableUntil))

                val selected =
                    exists && day in start..end

                val endpoint =
                    exists && (day == start || day == end)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .padding(2.dp)
                        .background(
                            color = when {
                                endpoint -> RentGreen
                                selected -> RentLight
                                else -> Color.Transparent
                            },
                            shape = RoundedCornerShape(7.dp)
                        )
                        .clickable(
                            enabled = enabled
                        ) {
                            onDay(day)
                        },

                    contentAlignment = Alignment.Center
                ) {

                    if (exists) {

                        Text(
                            text = "$number",

                            color = when {
                                endpoint -> Color.White
                                !enabled -> Color.LightGray
                                else -> RentDark
                            },

                            fontSize = 12.sp,

                            fontWeight = if (endpoint) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }
            }
        }
    }

    // Chú thích màu sắc trên lịch
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            Modifier
                .size(9.dp)
                .background(
                    RentGreen,
                    RoundedCornerShape(3.dp)
                )
        )

        Text(
            text = "Ngày nhận / trả",
            fontSize = 10.sp,
            color = RentGreen
        )

        Box(
            Modifier
                .size(9.dp)
                .background(
                    RentLight,
                    RoundedCornerShape(3.dp)
                )
        )

        Text(
            text = "Khoảng ngày thuê",
            fontSize = 10.sp,
            color = RentGreen
        )
    }
}

// Hàm xem trước giao diện chọn thời gian thuê
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BookingPreview() {

    MaterialTheme {

        BookingScreen(
            product = previewProduct,
            onBack = {},
            onSubmit = { _, _ -> }
        )
    }
}