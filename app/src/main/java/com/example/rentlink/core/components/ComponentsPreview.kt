
package com.example.rentlink.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(
    name = "RentLink Components",
    showBackground = true,
    widthDp = 393,
    heightDp = 2400
)
@Composable
fun ComponentsPreview() {

    val previewColors = lightColorScheme(
        primary = Color(0xFF26796A),
        onPrimary = Color.White,
        secondaryContainer = Color(0xFFE4F1EA),
        onSecondaryContainer = Color(0xFF26796A),
        background = Color(0xFFF4F8F5),
        onBackground = Color(0xFF1F3A33),
        surface = Color.White,
        onSurface = Color(0xFF1F3A33),
        surfaceVariant = Color(0xFFE4F1EA),
        outlineVariant = Color(0xFFD3E0D9)
    )

    MaterialTheme(
        colorScheme = previewColors
    ) {
        ComponentsPreviewContent()
    }
}

@Composable
private fun ComponentsPreviewContent() {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var search by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf("Máy ảnh")
    }

    var selectedFilter by remember {
        mutableStateOf("Tất cả")
    }

    var isFavorite by remember {
        mutableStateOf(false)
    }

    val categories = listOf(
        "Máy ảnh" to Icons.Default.CameraAlt,
        "Điện tử" to Icons.Default.Computer,
        "Thể thao" to Icons.Default.FitnessCenter,
        "Học tập" to Icons.Default.MenuBook
    )

    val filters = listOf(
        "Tất cả",
        "Có sẵn",
        "Đang thuê"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. TOP BAR

        RentLinkTopBar(
            title = "RentLink",
            subtitle = "Reusable Components",
            onBack = {},
            actionIcon = Icons.Default.Notifications,
            actionDescription = "Thông báo",
            onAction = {},
            largeTitle = true,
            containerColor = Color.Transparent
        )

        HorizontalDivider()

        // 2. BUTTONS

        SectionHeader(
            title = "01. Buttons"
        )

        RentButton(
            text = "Thuê ngay",
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        RentButton(
            text = "Hủy bỏ",
            onClick = {},
            outlined = true,
            modifier = Modifier.fillMaxWidth()
        )

        RentButton(
            text = "Đăng sản phẩm",
            icon = Icons.Default.Add,
            onClick = {},
            cornerRadius = 30.dp,
            modifier = Modifier.fillMaxWidth()
        )

        RentButton(
            text = "Không khả dụng",
            enabled = false,
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // 3. TEXT FIELD

        SectionHeader(
            title = "02. Text Fields"
        )

        RentTextField(
            label = "Email",
            value = email,
            onValueChange = {
                email = it
            },
            placeholder = "Nhập email",
            leadingIcon = Icons.Default.Email,
            modifier = Modifier.fillMaxWidth()
        )

        RentTextField(
            label = "Mật khẩu",
            value = password,
            onValueChange = {
                password = it
            },
            placeholder = "Nhập mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            modifier = Modifier.fillMaxWidth()
        )

        RentTextField(
            label = "Thông báo lỗi",
            value = "Email không hợp lệ",
            onValueChange = {},
            isError = true,
            errorMessage = "Vui lòng kiểm tra lại email",
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // 4. INFO CARD

        SectionHeader(
            title = "03. Info Card"
        )

        InfoCard(
            title = "Lưu ý khi thuê sản phẩm",
            body = "Vui lòng kiểm tra tình trạng sản phẩm trước khi nhận.",
            icon = Icons.Default.Info,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // 5. SEARCH BAR

        SectionHeader(
            title = "04. Search Bar"
        )

        SearchBar(
            value = search,
            onValueChange = {
                search = it
            },
            placeholder = "Bạn đang tìm gì?",
            onFilterClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        SearchBar(
            value = "",
            onValueChange = {},
            placeholder = "Tìm kiếm sản phẩm...",
            cornerRadius = 30.dp,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // 6. CATEGORY ITEM

        SectionHeader(
            title = "05. Category Item",
            actionText = "Xem tất cả",
            actionIcon = Icons.Default.ChevronRight,
            onAction = {}
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->

                CategoryItem(
                    name = category.first,
                    icon = category.second,

                    selected =
                        selectedCategory == category.first,

                    onClick = {
                        selectedCategory = category.first
                    }
                )
            }
        }

        HorizontalDivider()

        // 7. FILTER CHIP

        SectionHeader(
            title = "06. Filter Chip"
        )

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->

                RentLinkFilterChip(
                    text = filter,

                    selected =
                        selectedFilter == filter,

                    onClick = {
                        selectedFilter = filter
                    }
                )
            }
        }

        HorizontalDivider()

        // 8. STATUS BADGE

        SectionHeader(
            title = "07. Status Badge"
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge("Có sẵn")

            StatusBadge("Chờ xác nhận")
        }

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge("Đang thuê")

            StatusBadge("Đã hủy")
        }

        StatusBadge(
            status = "Trạng thái tùy chỉnh",
            containerColor = Color(0xFFF3E8FF),
            contentColor = Color(0xFF8041B5)
        )

        HorizontalDivider()

        // 9. PRODUCT CARD - VERTICAL

        SectionHeader(
            title = "08. Product Card",
            actionText = "Xem tất cả",
            onAction = {}
        )

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            ProductCard(
                name = "Sony A6400",
                price = "150.000đ/ngày",
                location = "Quận 1",
                status = "Có sẵn",
                imageHeight = 120.dp,
                isFavorite = isFavorite,

                onFavoriteClick = {
                    isFavorite = !isFavorite
                },

                onClick = {},
                modifier = Modifier.weight(1f)
            )

            ProductCard(
                name = "MacBook Air",
                price = "200.000đ/ngày",
                location = "Quận 7",
                status = "Đang thuê",
                imageHeight = 120.dp,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }

        // 10. PRODUCT CARD - HORIZONTAL

        ProductCard(
            name = "Máy ảnh Fujifilm X-T30",
            price = "180.000đ/ngày",
            location = "TP. Hồ Chí Minh",
            status = "Có sẵn",
            horizontal = true,
            imageWidth = 110.dp,
            imageHeight = 110.dp,
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        // 11. COMPACT PRODUCT CARD

        SectionHeader(
            title = "09. Compact Product Card"
        )

        ProductCard(
            name = "Máy ảnh Canon",
            price = "120.000đ/ngày",
            imageHeight = 100.dp,
            cornerRadius = 8.dp,
            showLocation = false,
            onClick = {},
            modifier = Modifier.width(160.dp)
        )
    }
}
