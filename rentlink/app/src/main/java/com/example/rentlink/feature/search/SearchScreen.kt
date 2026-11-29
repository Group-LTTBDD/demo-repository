package com.example.rentlink.feature.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

import androidx.lifecycle.viewmodel.compose.viewModel

// Màu sắc chủ đạo của RentLink
private val Green = Color(0xFF24786B)
private val Background = Color(0xFFF4F7F4)
private val LightGreen = Color(0xFFE1F0E9)
private val DarkGreen = Color(0xFF203D37)

// Giao diện chính của màn hình tìm kiếm
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(vm: SearchViewModel = viewModel()) {

    // Trạng thái giao diện; dữ liệu được giữ trong ViewModel
    var showFilter by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    val categories = vm.categories
    // Chuyển sang màn hình bộ lọc riêng
    if (showFilter) {
        BackHandler {
            showFilter = false
        }
        SearchFilterScreen(
            currentFilter = vm.searchFilter.copy(category = vm.category),
            categories = categories,
            onBack = { showFilter = false },
            onApply = { newFilter ->
                // Cập nhật bộ lọc và quay về kết quả
                vm.searchFilter = newFilter
                vm.category = newFilter.category
                showFilter = false
            }
        )
        return
    }

    val results = vm.getResults()

    // Sử dụng thanh điều hướng chung của RentLink
    Scaffold(
        containerColor = Background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Phần tiêu đề
            item {

                Text(
                    text = "rentlink",
                    color = Green,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Kết quả tìm kiếm",
                    color = DarkGreen,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Thanh nhập từ khóa
            item {

                OutlinedTextField(
                    value = vm.keyword,
                    onValueChange = { vm.keyword = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Tìm đồ cho thuê...")
                    },
                    leadingIcon = {
                        Text("⌕", fontSize = 28.sp)
                    },
                    trailingIcon = {

                        if (vm.keyword.isNotEmpty()) {

                            TextButton(
                                onClick = { vm.keyword = "" }
                            ) {
                                Text("×", fontSize = 24.sp)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            // Danh mục sản phẩm
            item {

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    categories.forEach { value ->

                        FilterChip(
                            selected = vm.category == value,
                            onClick = { vm.category = value },
                            label = {
                                Text(categoryName(value))
                            },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor =
                                        LightGreen,
                                    selectedLabelColor = Green
                                )
                        )
                    }
                }
            }

            // Nút bộ lọc và sắp xếp
            item {

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedButton(
                        onClick = { showFilter = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Bộ lọc")
                    }

                    Box(Modifier.weight(1f)) {

                        OutlinedButton(
                            onClick = { showSort = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Sắp xếp")
                        }

                        DropdownMenu(
                            expanded = showSort,
                            onDismissRequest = {
                                showSort = false
                            }
                        ) {

                            listOf(
                                "Phù hợp nhất",
                                "Giá thấp đến cao",
                                "Giá cao đến thấp",
                                "Đánh giá cao nhất"
                            ).forEach { option ->

                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        vm.sortType = option
                                        showSort = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Hiển thị số lượng kết quả
            item {

                Text(
                    "${results.size} kết quả · ${vm.sortType}",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            // Hiển thị trạng thái tải dữ liệu
            if (vm.loading) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Green
                        )
                    }
                }

            } else if (vm.error.isNotEmpty()) {

                item {

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(vm.error, color = Color.Red)

                        Button(
                            onClick = { vm.loadProducts() }
                        ) {
                            Text("Thử lại")
                        }
                    }
                }

            } else if (results.isEmpty()) {

                item {

                    Text(
                        "Không tìm thấy sản phẩm phù hợp",
                        color = Color.Gray
                    )
                }

            } else {

                // Hiển thị sản phẩm lấy từ API
                items(
                    items = results,
                    key = { it.id }
                ) { product ->

                    ProductCard(product)
                }
            }
        }
    }

}

// Giao diện thẻ sản phẩm
@Composable
fun ProductCard(product: Product) {

    var favorite by remember {
        mutableStateOf(false)
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp, Color(0xFFD9E4DE)
        )
    ) {

        Column {

            Box {

                // Tải hình ảnh thật từ URL bằng Coil
                AsyncImage(
                    model = product.image,
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(Color(0xFFF0F2EF))
                )

                // Nút yêu thích sản phẩm
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clickable {
                            favorite = !favorite
                        },
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {

                    Text(
                        text = if (favorite) "♥" else "♡",
                        color = if (favorite)
                            Color.Red else DarkGreen,
                        fontSize = 25.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp)
            ) {

                Text(
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = formatPrice(
                        rentalPrice(product.price)
                    ),
                    color = Green,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Giá thuê minh họa",
                    color = Color.Gray,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "★ ${product.rating}",
                    color = Color(0xFFE2A400),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = categoryName(product.category),
                    color = Color.Gray,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(10.dp))

                Surface(
                    color = LightGreen,
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Text(
                        text = "Sản phẩm tham khảo",
                        color = Green,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }
        }
    }
}

