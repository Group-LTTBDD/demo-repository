package com.example.rentlink.feature.search

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
// Màu sắc giao diện RentLink
private val Green = Color(0xFF24786B)
private val Background = Color(0xFFF4F7F4)
private val LightGreen = Color(0xFFE1F0E9)
private val DarkGreen = Color(0xFF203D37)

// Model lưu toàn bộ điều kiện lọc
data class SearchFilter(
    val minPrice: Int = 0,
    val maxPrice: Int = 5000000,
    val category: String = "all",
    val location: String = "TP. Hồ Chí Minh",
    val startDate: Long? = null,
    val endDate: Long? = null,
    val sortType: String = "Phù hợp nhất"
)

// Giao diện chính của màn hình bộ lọc
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class
)
@Composable
fun SearchFilterScreen(
    currentFilter: SearchFilter,
    categories: List<String>,
    onBack: () -> Unit,
    onApply: (SearchFilter) -> Unit,
    countResults: ((SearchFilter) -> Int)? = null
) {
    var filter by remember { mutableStateOf(currentFilter) }
    var minPrice by remember { mutableStateOf(currentFilter.minPrice.toString()) }
    var maxPrice by remember { mutableStateOf(currentFilter.maxPrice.toString()) }
    var locationExpanded by remember { mutableStateOf(false) }
    // Danh sách khu vực quen thuộc tại TP.HCM
    val locations = listOf(
        "TP. Hồ Chí Minh",
        "Quận 1",
        "Quận 3",
        "Quận 4",
        "Quận 5",
        "Quận 6",
        "Quận 7",
        "Quận 8",
        "Quận 10",
        "Quận 11",
        "Quận 12",
        "Bình Thạnh",
        "Gò Vấp",
        "Tân Bình",
        "Tân Phú",
        "Phú Nhuận",
        "Bình Tân",
        "Thủ Đức",
        "Bình Chánh",
        "Hóc Môn",
        "Củ Chi",
        "Nhà Bè",
        "Cần Giờ"
    )
    val sortOptions = listOf("Phù hợp nhất", "Giá thấp đến cao", "Giá cao đến thấp", "Gần bạn nhất")
    // Kiểm tra khoảng giá người dùng nhập
    val min = minPrice.toIntOrNull()
    val max = maxPrice.toIntOrNull()
    val validPrice = min != null && max != null && min >= 0 && max >= min
    // Kiểm tra thời gian nhận và trả
    val start = filter.startDate
    val end = filter.endDate
    val validDate = (start == null && end == null) || (start != null && end != null && end > start)
    val valid = validPrice && validDate
    val finalFilter = filter.copy(minPrice = min ?: 0, maxPrice = max ?: 5000000)
    val resultCount = if (valid) { countResults?.invoke(finalFilter) } else null
    BackHandler { onBack() }
    Scaffold(
        containerColor = Background,
        // Vùng an toàn đã được xử lý ở NavHost.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {},
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = { TextButton(onClick = onBack) { Text("←", fontSize = 25.sp, color = DarkGreen) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(Background).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Đặt lại toàn bộ điều kiện lọc
                OutlinedButton(
                    onClick = {
                        filter = SearchFilter()
                        minPrice = "0"
                        maxPrice = "5000000"
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Đặt lại", color = Green) }
                // Áp dụng điều kiện lọc
                Button(
                    enabled = valid,
                    onClick = { onApply(finalFilter) },
                    modifier = Modifier.weight(1.5f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text(
                        if (resultCount != null) "Áp dụng · $resultCount kết quả"
                        else "Áp dụng", fontSize = 12.sp
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tiêu đề màn hình
            Column {
                Text("Bộ lọc tìm kiếm", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
                Spacer(Modifier.height(6.dp))
                Text("Chọn tiêu chí phù hợp để tìm đồ dễ dàng hơn.", fontSize = 12.sp, color = Color.Gray)
            }
            // Nhập khoảng giá thuê trực tiếp
            FilterTitle("Mức thuê")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PriceInput(title = "Từ", value = minPrice, onChange = { minPrice = it }, modifier = Modifier.weight(1f))
                PriceInput(title = "Đến", value = maxPrice, onChange = { maxPrice = it }, modifier = Modifier.weight(1f))
            }
            if (!validPrice) { Text("Khoảng giá không hợp lệ", color = Color.Red, fontSize = 12.sp) }
            // Chọn khu vực TP.HCM
            FilterTitle("Khu vực")
            Box {
                OutlinedButton(
                    onClick = { locationExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    Text(filter.location, modifier = Modifier.weight(1f), color = DarkGreen)
                    Text("⌄", color = Green)
                }
                DropdownMenu(
                    expanded = locationExpanded,
                    onDismissRequest = { locationExpanded = false },
                    modifier = Modifier.heightIn(max = 320.dp)) {
                    locations.forEach { location ->
                        DropdownMenuItem(
                            text = { Text(location) },
                            onClick = {
                                filter = filter.copy(location = location)
                                locationExpanded = false
                            }
                        )
                    }
                }
            }
            // Chọn thời gian nhận và trả đồ
            FilterTitle("Thời gian thuê")
            DateTimeInput(
                title = "Ngày nhận",
                value = filter.startDate,
                minDate = System.currentTimeMillis(),
                onSelect = { date -> filter = filter.copy(startDate = date, endDate = filter.endDate?.takeIf { it > date }) }
            )
            DateTimeInput(
                title = "Ngày trả",
                value = filter.endDate,
                minDate = filter.startDate ?: System.currentTimeMillis(),
                onSelect = { date -> filter = filter.copy(endDate = date) }
            )
            if (!validDate) { Text("Chọn đầy đủ ngày nhận và ngày trả hợp lệ.", color = Color.Red, fontSize = 11.sp) }
            // Chọn danh mục sản phẩm
            FilterTitle("Danh mục")
            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { category ->
                    RentFilterChip(
                        label = categoryName(category),
                        selected = filter.category == category,
                        onClick = { filter = filter.copy(category = category)}
                    )
                }
            }

            // Khung lựa chọn cách sắp xếp
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFD9E4DE))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    FilterTitle("Sắp xếp kết quả")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        sortOptions.forEach { option ->
                            RentFilterChip(
                                label = option,
                                selected = filter.sortType == option,
                                enabled = option != "Gần bạn nhất",
                                onClick = { filter = filter.copy(sortType = option) }
                            )
                        }
                    }
                }
            }
            // Thông báo giới hạn của nguồn dữ liệu hiện tại
            Text("Khu vực và thời gian thuê chưa được dùng " + "để lọc kết quả vì API chưa có dữ liệu này.", color = Color.Gray, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
        }
    }
}

// Hàm hiển thị tiêu đề từng nhóm bộ lọc
@Composable
private fun FilterTitle(title: String) { Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkGreen) }

// Hàm tạo ô nhập giá thuê
@Composable
private fun PriceInput(
    title: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier) {
        Text(title, fontSize = 12.sp, color = DarkGreen)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { if (it.all { char -> char in '0'..'9' } && it.length <= 9) { onChange(it) } },
            modifier = Modifier.fillMaxWidth(),
            suffix = { Text("đ/ngày", fontSize = 12.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
        )
    }
}

// Hàm tạo nút lựa chọn điều kiện lọc
@Composable
private fun RentFilterChip(
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    FilterChip(
        selected = selected,
        enabled = enabled,
        onClick = onClick,
        label = { Text(label, fontSize = 11.sp) },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            selectedContainerColor = LightGreen,
            selectedLabelColor = Green
        )
    )
}

// Hàm mở lịch và đồng hồ chọn ngày giờ thuê
@Composable
private fun DateTimeInput(
    title: String,
    value: Long?,
    minDate: Long,
    onSelect: (Long) -> Unit
) {

    val context = LocalContext.current
    Column {
        Text(title, fontSize = 12.sp, color = DarkGreen)
        Spacer(Modifier.height(5.dp))
        OutlinedButton(
            onClick = {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = maxOf(value ?: minDate, minDate)
                val datePicker = DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        calendar.set(Calendar.YEAR, year)
                        calendar.set(Calendar.MONTH, month)
                        calendar.set(Calendar.DAY_OF_MONTH, day)
                        // Mở đồng hồ sau khi chọn ngày
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                calendar.set(Calendar.HOUR_OF_DAY, hour)
                                calendar.set(Calendar.MINUTE, minute)
                                calendar.set(Calendar.SECOND, 0)
                                calendar.set(Calendar.MILLISECOND, 0)
                                onSelect(calendar.timeInMillis)
                            },

                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true

                        ).show()
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                datePicker.datePicker.minDate = minDate
                datePicker.show()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
        ) {
            Text(
                text = if (value == null) { "Chọn ngày và giờ" }
                else { SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(Date(value)) },
                modifier = Modifier.weight(1f), color = DarkGreen, fontSize = 13.sp
            )
            // Icon lịch chọn ngày
            Icon(
                imageVector = Icons.Outlined.DateRange,
                contentDescription = "Chọn ngày",
                tint = Color(0xFF526D63),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}