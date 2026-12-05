package com.example.rentlink.feature.search

import androidx.compose.foundation.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.input.key.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rentlink.ProductImage as AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.platform.LocalContext
import com.example.rentlink.AppLanguage
import com.example.rentlink.local.SearchHistoryRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// Màu sắc chủ đạo của RentLink
private val Green = Color(0xFF24786B)
private val Background = Color(0xFFF4F7F4)
private val LightGreen = Color(0xFFE1F0E9)
private val DarkGreen = Color(0xFF203D37)
private val BorderColor = Color(0xFFD9E4DE)

// Hàm dịch nhanh tên danh mục và kiểu sắp xếp sang tiếng Anh khi cần
private fun trCategory(value: String): String {
    if (!AppLanguage.isEnglish) return categoryName(value)
    return when (value.lowercase()) {
        "all" -> "All"
        "camera", "máy ảnh" -> "Cameras"
        "camping", "cắm trại" -> "Camping"
        "electronics", "điện tử" -> "Electronics"
        "tools", "dụng cụ" -> "Tools"
        "fashion", "thời trang" -> "Fashion"
        "sports", "thể thao" -> "Sports"
        else -> categoryName(value)
    }
}

private fun trSortLabel(sortType: String): String {
    if (!AppLanguage.isEnglish) return sortType
    return when (sortType) {
        "Phù hợp nhất" -> "Most relevant"
        "Giá thấp đến cao" -> "Price: Low to high"
        "Giá cao đến thấp" -> "Price: High to low"
        else -> sortType
    }
}

// Giao diện chính của màn hình tìm kiếm
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    vm: SearchViewModel = viewModel(),
    onOpenFilter: (() -> Unit)? = null,
    onProductClick: (Product) -> Unit = {}
) {
    var showFilter by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var draft by rememberSaveable(vm.keyword) { mutableStateOf(vm.keyword) }
    var showSuggestions by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val context = LocalContext.current
    val historyRepo = remember { SearchHistoryRepository(context) }
    val historyUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "guest" }
    val historyScope = rememberCoroutineScope()
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) { history = historyRepo.recent(historyUid) }
    val suggestions = remember(draft, vm.products) { getSearchSuggestions(vm.products, draft) }

    fun submitSearch(value: String) {
        draft = value.trim()
        vm.keyword = draft
        showSuggestions = false
        focusManager.clearFocus()
        if (draft.isNotBlank()) {
            historyScope.launch {
                historyRepo.add(historyUid, draft)
                history = historyRepo.recent(historyUid)
            }
        }
    }

    val categories = vm.categories
    if (showFilter) {
        SearchFilterScreen(
            currentFilter = vm.searchFilter.copy(
                category = vm.category,
                sortType = vm.sortType
            ),
            categories = categories,
            onBack = { showFilter = false },
            onApply = { newFilter ->
                vm.searchFilter = newFilter
                vm.category = newFilter.category
                vm.sortType = newFilter.sortType
                showFilter = false
            },
            countResults = { filter -> vm.getResults(filter).size }
        )
        return
    }

    val results = vm.getResults()
    val filterCount = listOf(
        vm.category != "all",
        vm.searchFilter.minPrice != SearchFilter().minPrice ||
                vm.searchFilter.maxPrice != SearchFilter().maxPrice
    ).count { it }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thanh tìm kiếm và gợi ý
            item {
                Column {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            showSuggestions = it.isNotBlank()
                            if (it.isBlank()) vm.keyword = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent { event ->
                                if (event.key == Key.Enter && event.type == KeyEventType.KeyDown) {
                                    submitSearch(draft)
                                    true
                                } else false
                            },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitSearch(draft) }),
                        placeholder = {
                            Text(
                                AppLanguage.tr("Bạn đang tìm gì?", "What are you looking for?"),
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = { Text("⌕", fontSize = 26.sp, color = Green) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (draft.isNotEmpty()) {
                                    Text(
                                        "×",
                                        fontSize = 23.sp,
                                        color = Green,
                                        modifier = Modifier
                                            .clickable { submitSearch("") }
                                            .padding(8.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = AppLanguage.tr("Bộ lọc", "Filters"),
                                    tint = Green,
                                    modifier = Modifier
                                        .clickable {
                                            if (onOpenFilter != null) onOpenFilter()
                                            else showFilter = true
                                        }
                                        .padding(12.dp)
                                        .size(22.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Green,
                            unfocusedBorderColor = BorderColor
                        )
                    )

                    // Lịch sử tìm kiếm gần đây
                    if (draft.isBlank() && history.isNotEmpty()) {
                        Spacer(Modifier.height(5.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        AppLanguage.tr("Tìm kiếm gần đây", "Recent searches"),
                                        modifier = Modifier.weight(1f),
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkGreen,
                                        fontSize = 13.sp
                                    )
                                    TextButton(onClick = {
                                        historyScope.launch {
                                            historyRepo.clear(historyUid)
                                            history = emptyList()
                                        }
                                    }) {
                                        Text(
                                            AppLanguage.tr("Xóa tất cả", "Clear all"),
                                            color = Green,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                history.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { submitSearch(item) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("↺", color = Color.Gray)
                                        Spacer(Modifier.width(12.dp))
                                        Text(item, modifier = Modifier.weight(1f), color = DarkGreen)
                                        Text(
                                            "×",
                                            color = Color.Gray,
                                            fontSize = 18.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    historyScope.launch {
                                                        historyRepo.remove(historyUid, item)
                                                        history = historyRepo.recent(historyUid)
                                                    }
                                                }
                                                .padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showSuggestions && suggestions.isNotEmpty()) {
                        Spacer(Modifier.height(5.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Column {
                                suggestions.forEachIndexed { index, suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { submitSearch(suggestion) }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("⌕", color = Color.Gray)
                                        Spacer(Modifier.width(12.dp))
                                        Text(suggestion, modifier = Modifier.weight(1f), color = DarkGreen)
                                        Text("↖", color = Color.Gray)
                                    }
                                    if (index < suggestions.lastIndex) HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }

            // Danh mục tự động xuống hàng
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    categories.forEach { value ->
                        FilterChip(
                            selected = vm.category == value,
                            onClick = { vm.category = value },
                            label = {
                                Text(
                                    trCategory(value),
                                    fontSize = 11.sp
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                selectedContainerColor = LightGreen,
                                selectedLabelColor = Green
                            )
                        )
                    }
                }
            }

            // Nút bộ lọc và sắp xếp
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onOpenFilter != null) onOpenFilter() else showFilter = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = AppLanguage.tr("Bộ lọc", "Filters"),
                            tint = Green,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        val filterLabel = AppLanguage.tr("Bộ lọc", "Filters")
                        Text(
                            if (filterCount > 0) "$filterLabel · $filterCount" else filterLabel,
                            color = Green,
                            fontSize = 13.sp
                        )
                    }

                    Box(Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showSort = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text(
                                AppLanguage.tr("↕ Sắp xếp", "↕ Sort"),
                                color = Green,
                                fontSize = 13.sp
                            )
                        }
                        DropdownMenu(expanded = showSort, onDismissRequest = { showSort = false }) {
                            listOf(
                                "Phù hợp nhất",
                                "Giá thấp đến cao",
                                "Giá cao đến thấp"
                            ).forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(trSortLabel(option)) },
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

            // Hiển thị các điều kiện lọc đang áp dụng
            if (filterCount > 0) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (vm.category != "all") {
                            ActiveFilterChip(
                                trCategory(vm.category),
                                onRemove = { vm.clearCategoryFilter() }
                            )
                        }
                        if (
                            vm.searchFilter.minPrice != SearchFilter().minPrice ||
                            vm.searchFilter.maxPrice != SearchFilter().maxPrice
                        ) {
                            ActiveFilterChip(
                                "${formatPrice(vm.searchFilter.minPrice)} - ${formatPrice(vm.searchFilter.maxPrice)}",
                                onRemove = { vm.clearPriceFilter() }
                            )
                        }
                    }
                }
            }

            // Hiển thị số lượng kết quả
            item {
                val countText = AppLanguage.tr(
                    "${results.size} kết quả · ${trSortLabel(vm.sortType)}",
                    "${results.size} results · ${trSortLabel(vm.sortType)}"
                )
                Text(
                    countText,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            // Hiển thị trạng thái đang tải
            if (vm.loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Green)
                    }
                }
            } else if (vm.error.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(vm.error, color = Color.Red)
                        Button(onClick = { vm.loadProducts() }) {
                            Text(AppLanguage.tr("Thử lại", "Retry"))
                        }
                    }
                }
            } else if (results.isEmpty()) {
                item {
                    Text(
                        AppLanguage.tr("Không tìm thấy sản phẩm phù hợp", "No matching products found"),
                        color = Color.Gray
                    )
                }
            } else {
                itemsIndexed(
                    items = results,
                    key = { _, product -> product.id }
                ) { index, product ->
                    if (index < 2) {
                        ProductCard(product, onClick = { onProductClick(product) })
                    } else {
                        SmallProductCard(product, onClick = { onProductClick(product) })
                    }
                }

                // Ghi chú cuối danh sách
                item {
                    Text(
                        AppLanguage.tr(
                            "Giá thuê mang tính tham khảo. Lịch trống và khu vực sẽ được cập nhật từ hệ thống RentLink.",
                            "Rental prices are for reference. Availability and locations are updated from RentLink."
                        ),
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(label: String, onRemove: () -> Unit) {
    Surface(color = LightGreen, shape = RoundedCornerShape(20.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp)
        ) {
            Text(label, color = Green, fontSize = 11.sp)
            TextButton(onClick = onRemove, contentPadding = PaddingValues(4.dp)) {
                Text("×", color = Green, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit = {}) {
    var favorite by remember(product.id) { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.image,
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFFECEFEA))
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clickable { favorite = !favorite },
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    Text(
                        if (favorite) "♥" else "♡",
                        color = if (favorite) Color.Red else Green,
                        fontSize = 22.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                SearchProductInfo(product)
            }
        }
    }
}

@Composable
private fun SmallProductCard(product: Product, onClick: () -> Unit = {}) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(105.dp)
                    .background(Color(0xFFECEFEA), RoundedCornerShape(10.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                SearchProductInfo(product)
            }
        }
    }
}

@Composable
private fun SearchProductInfo(product: Product) {
    Text(
        product.name,
        color = DarkGreen,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    )

    Spacer(Modifier.height(5.dp))

    Text(
        formatPrice(rentalPrice(product)),
        color = Green,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    )

    Spacer(Modifier.height(5.dp))

    Text(
        trCategory(product.category),
        color = Color.Gray,
        fontSize = 11.sp
    )

    Spacer(Modifier.height(6.dp))

    Surface(
        color = LightGreen,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            AppLanguage.tr("Tham khảo", "Reference"),
            color = Green,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SearchBottomBar() {
    val labels = listOf(
        AppLanguage.tr("Trang chủ", "Home"),
        AppLanguage.tr("Khám phá", "Explore"),
        AppLanguage.tr("Đăng đồ", "Post"),
        AppLanguage.tr("Đơn thuê", "Orders"),
        AppLanguage.tr("Cá nhân", "Profile")
    )

    val symbols = listOf("⌂", "⌕", "⊕", "▦", "♙")

    NavigationBar(containerColor = Color.White) {
        labels.forEachIndexed { index, label ->
            NavigationBarItem(
                selected = index == 1,
                onClick = {},
                icon = { Text(symbols[index], fontSize = 24.sp) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = LightGreen,
                    selectedIconColor = Green,
                    selectedTextColor = Green
                )
            )
        }
    }
}