package com.example.rentlink.feature.search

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Màu sắc giao diện bộ lọc
private val FilterGreen = Color(0xFF24786B)
private val FilterBackground = Color(0xFFF4F7F4)
private val FilterLightGreen = Color(0xFFE1F0E9)
private val FilterDark = Color(0xFF203D37)

// Model lưu các điều kiện lọc
data class SearchFilter(
    val minPrice: Int = 0,
    val maxPrice: Int = 5000000,
    val rating: Double = 0.0,
    val category: String = "all",
    val location: String = "Tất cả",
    val startDate: Long? = null,
    val endDate: Long? = null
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
    onApply: (SearchFilter) -> Unit
) {

    // Trạng thái các điều kiện lọc
    var filter by remember {
        mutableStateOf(currentFilter)
    }

    var showStartDate by remember {
        mutableStateOf(false)
    }

    var showEndDate by remember {
        mutableStateOf(false)
    }

    var locationExpanded by remember {
        mutableStateOf(false)
    }

    // Danh sách khu vực minh họa
    val locations = listOf(
        "Tất cả",
        "TP. Hồ Chí Minh",
        "Hà Nội",
        "Đà Nẵng",
        "Cần Thơ",
        "Bình Dương"
    )

    Scaffold(
        containerColor = FilterBackground,

        // Thanh tiêu đề
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Bộ lọc tìm kiếm",
                        fontWeight = FontWeight.Bold,
                        color = FilterDark
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(
                            "‹",
                            fontSize = 32.sp,
                            color = FilterGreen
                        )
                    }
                },
                colors = TopAppBarDefaults
                    .topAppBarColors(
                        containerColor = Color.White
                    )
            )
        },

        // Thanh nút đặt lại và áp dụng
        bottomBar = {

            Surface(
                color = Color.White,
                shadowElevation = 5.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            filter = SearchFilter()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Đặt lại")
                    }

                    Button(
                        onClick = {
                            onApply(filter)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FilterGreen
                        )
                    ) {
                        Text("Áp dụng")
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // Bộ lọc khoảng giá thuê
            FilterSection("Khoảng giá thuê") {

                Text(
                    "Chọn mức giá phù hợp với bạn",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    PriceBox(
                        title = "Từ",
                        price = filter.minPrice,
                        modifier = Modifier.weight(1f)
                    )

                    PriceBox(
                        title = "Đến",
                        price = filter.maxPrice,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                RangeSlider(
                    value = filter.minPrice.toFloat()..
                            filter.maxPrice.toFloat(),

                    onValueChange = { range ->
                        filter = filter.copy(
                            minPrice = range.start.toInt(),
                            maxPrice =
                                range.endInclusive.toInt()
                        )
                    },

                    valueRange = 0f..5000000f,
                    steps = 49,

                    colors = SliderDefaults.colors(
                        thumbColor = FilterGreen,
                        activeTrackColor = FilterGreen
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text("0 đ", fontSize = 12.sp)
                    Text("5.000.000 đ", fontSize = 12.sp)
                }
            }

            // Bộ lọc khu vực
            FilterSection("Khu vực") {

                Box {

                    OutlinedButton(
                        onClick = {
                            locationExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Text(
                            filter.location,
                            modifier = Modifier.weight(1f)
                        )

                        Text("⌄")
                    }

                    DropdownMenu(
                        expanded = locationExpanded,
                        onDismissRequest = {
                            locationExpanded = false
                        }
                    ) {

                        locations.forEach { location ->

                            DropdownMenuItem(
                                text = { Text(location) },
                                onClick = {
                                    filter = filter.copy(
                                        location = location
                                    )

                                    locationExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    "Chưa có dữ liệu khu vực từ API",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Bộ lọc thời gian thuê
            FilterSection("Thời gian thuê") {

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    DateBox(
                        title = "Ngày nhận",
                        date = filter.startDate,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showStartDate = true
                        }
                    )

                    DateBox(
                        title = "Ngày trả",
                        date = filter.endDate,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showEndDate = true
                        }
                    )
                }

                Text(
                    "Chưa có dữ liệu lịch thuê từ API",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Bộ lọc đánh giá
            FilterSection("Đánh giá tối thiểu") {

                FlowRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    listOf(
                        0.0, 3.0, 4.0, 4.5, 5.0
                    ).forEach { value ->

                        FilterChip(
                            selected = filter.rating == value,

                            onClick = {
                                filter = filter.copy(
                                    rating = value
                                )
                            },

                            label = {
                                Text(
                                    if (value == 0.0)
                                        "Tất cả"
                                    else "★ $value"
                                )
                            },

                            colors = FilterChipDefaults
                                .filterChipColors(
                                    selectedContainerColor =
                                        FilterLightGreen,
                                    selectedLabelColor =
                                        FilterGreen
                                )
                        )
                    }
                }
            }

            // Bộ lọc danh mục lấy từ API
            FilterSection("Danh mục sản phẩm") {

                FlowRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    categories.forEach { category ->

                        FilterChip(
                            selected =
                                filter.category == category,

                            onClick = {
                                filter = filter.copy(
                                    category = category
                                )
                            },

                            label = {
                                Text(
                                    categoryName(category),
                                    fontSize = 12.sp
                                )
                            },

                            colors = FilterChipDefaults
                                .filterChipColors(
                                    selectedContainerColor =
                                        FilterLightGreen,
                                    selectedLabelColor =
                                        FilterGreen
                                )
                        )
                    }
                }
            }
        }
    }

    // Mở lịch chọn ngày nhận
    if (showStartDate) {

        RentalDatePicker(
            initialDate = filter.startDate,

            onDismiss = {
                showStartDate = false
            },

            onSelect = { date ->

                filter = filter.copy(
                    startDate = date,

                    // Xóa ngày trả nếu không hợp lệ
                    endDate = filter.endDate?.takeIf {
                        it >= date
                    }
                )

                showStartDate = false
            }
        )
    }

    // Mở lịch chọn ngày trả
    if (showEndDate) {

        RentalDatePicker(
            initialDate = filter.endDate,
            minDate = filter.startDate,

            onDismiss = {
                showEndDate = false
            },

            onSelect = { date ->
                filter = filter.copy(endDate = date)
                showEndDate = false
            }
        )
    }
}

// Tạo khung chứa từng nhóm bộ lọc
@Composable
private fun FilterSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            Color(0xFFD9E4DE)
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = FilterDark
            )

            content()
        }
    }
}

// Hiển thị giá trị khoảng giá
@Composable
private fun PriceBox(
    title: String,
    price: Int,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier) {

        Text(
            title,
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(6.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = FilterBackground,

            border = BorderStroke(
                1.dp,
                Color(0xFFD9E4DE)
            )
        ) {

            Text(
                text = "%,d".format(
                    Locale.US, price
                ).replace(",", ".") + " đ",

                color = FilterGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

// Hiển thị ô chọn ngày thuê
@Composable
private fun DateBox(
    title: String,
    date: Long?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Column(modifier = modifier) {

        Text(
            title,
            fontSize = 13.sp,
            color = Color.Gray
        )

        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {

            Text(
                text = if (date == null)
                    "Chọn ngày"
                else
                    SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                    ).apply {
                        timeZone = TimeZone
                            .getTimeZone("UTC")
                    }.format(Date(date)),

                fontSize = 12.sp
            )
        }
    }
}

// Hộp thoại lịch chọn ngày
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RentalDatePicker(
    initialDate: Long?,
    minDate: Long? = null,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit
) {

    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate,

        selectableDates = object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {

                return minDate == null ||
                        utcTimeMillis >= minDate
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,

        confirmButton = {

            TextButton(
                enabled =
                    state.selectedDateMillis != null,

                onClick = {
                    state.selectedDateMillis?.let {
                        onSelect(it)
                    }
                }
            ) {
                Text("Xác nhận")
            }
        },

        dismissButton = {

            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    ) {
        DatePicker(state = state)
    }
}