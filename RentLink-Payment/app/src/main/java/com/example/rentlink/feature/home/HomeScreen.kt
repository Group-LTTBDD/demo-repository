package com.example.rentlink.feature.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.rentlink.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.example.rentlink.feature.search.Product
import com.example.rentlink.feature.search.categoryName
import com.example.rentlink.feature.search.formatPrice
import com.example.rentlink.feature.search.rentalPrice
import com.example.rentlink.feature.search.matchesKeyword
import com.example.rentlink.feature.search.getSearchSuggestions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Tune
// Màu sắc chủ đạo của Home
private val Green = Color(0xFF24786B)
private val Background = Color(0xFFF4F7F4)
private val LightGreen = Color(0xFFE1F0E9)
private val DarkGreen = Color(0xFF203D37)

// Giao diện chính của trang chủ
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onSearch: (String) -> Unit = {},
    onCategory: (String) -> Unit = {},
    onFilter: () -> Unit = {},
    vm: HomeViewModel = viewModel(),
    onProductClick: (Product) -> Unit = {},
    onNotifications: () -> Unit = {}
) {

    // Từ khóa đang nhập
    var keyword by rememberSaveable {
        mutableStateOf("")
    }

    // Từ khóa đã xác nhận tìm kiếm
    var submittedKeyword by rememberSaveable {
        mutableStateOf("")
    }

    // Trạng thái hiển thị gợi ý
    var showSuggestions by rememberSaveable {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current
    // Đọc tên hồ sơ người dùng từ Firestore, dùng lời chào mặc định nếu chưa có.
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var profileName by remember(uid) { mutableStateOf("") }
    LaunchedEffect(uid) {
        if (uid != null) UserRepository.loadProfile(uid,
            onSuccess = { profileName = it?.name.orEmpty() },
            onError = { profileName = "" })
    }

    // Lấy danh sách gợi ý từ dữ liệu API
    val suggestions = remember(keyword, vm.products) {

        getSearchSuggestions(
            vm.products,
            keyword
        )
    }

    // Lấy kết quả sau khi xác nhận từ khóa
    val searchResults = remember(
        submittedKeyword,
        vm.products
    ) {

        vm.products.filter { product ->

            matchesKeyword(
                product,
                submittedKeyword
            )
        }
    }

    // Hàm xác nhận từ khóa và chuyển sang màn hình Khám phá
    fun submitSearch(value: String) {

        keyword = value.trim()

        // Không tìm kiếm nếu từ khóa trống
        if (keyword.isBlank()) return

        // Ẩn danh sách gợi ý
        showSuggestions = false

        // Ẩn bàn phím
        focusManager.clearFocus()

        // Chuyển sang Khám phá với từ khóa đã nhập
        onSearch(keyword)
    }

    // Hàm xóa tìm kiếm và trở về Home ban đầu
    fun clearSearch() {

        keyword = ""

        submittedKeyword = ""

        showSuggestions = false
    }

    Scaffold(
        containerColor = Background,
        // NavHost đã xử lý vùng an toàn của màn hình.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 18.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {
            // Logo và biểu tượng thông báo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("rentlink", color = Green, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    // Nút thông báo ở đầu trang chủ
                    IconButton(onClick = onNotifications) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Thông báo",
                            tint = Color(0xFF247568),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                }
            }

            // Lời chào và khu vực
            item {

                Column {

                    Text(
                        "Chào ${profileName.ifBlank { "bạn" }},\nbạn đang cần gì?",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Kết nối đồ hữu ích với những kế hoạch mới.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "⌖  TP. Hồ Chí Minh",
                        color = Green,
                        fontSize = 13.sp
                    )
                }
            }

            // Thanh tìm kiếm và danh sách gợi ý
            item {
                Column {
                    OutlinedTextField(
                        value = keyword,
                        onValueChange = {
                            keyword = it
                            showSuggestions = it.isNotBlank()
                            if (it.isBlank()) { clearSearch() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Bạn đang tìm gì?", fontSize = 13.sp) },
                        // Kính lúp chỉ dùng để trang trí
                        leadingIcon = { Text("⌕", fontSize = 26.sp, color = Green) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Nút xóa từ khóa
                                if (keyword.isNotEmpty()) { IconButton(onClick = { clearSearch() }) {
                                        Text("×", fontSize = 24.sp, color = Color.Gray) } }
                                // Nút mở màn hình bộ lọc
                                IconButton(onClick = onFilter) { Icon(imageVector = Icons.Outlined.Tune, contentDescription = "Bộ lọc", tint = Color(0xFF247568), modifier = Modifier.size(22.dp)) }
                            }
                        },
                        singleLine = true,
                        // Hiển thị nút Search trên bàn phím
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        // Xác nhận khi bấm Search
                        keyboardActions = KeyboardActions(onSearch = { submitSearch(keyword) }),

                        shape = RoundedCornerShape(12.dp),

                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                    )

                    // Hiển thị danh sách gợi ý
                    if (
                        showSuggestions &&
                        suggestions.isNotEmpty()
                    ) {
                        Spacer(Modifier.height(5.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFDCE5DF))
                        ) {
                            Column {
                                suggestions.forEachIndexed { index, suggestion ->
                                    Row(modifier = Modifier.fillMaxWidth().clickable { submitSearch(suggestion) }
                                            .padding(14.dp),

                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Text(
                                            "⌕",
                                            color = Color.Gray,
                                            fontSize = 21.sp
                                        )

                                        Spacer(
                                            Modifier.width(12.dp)
                                        )

                                        Text(

                                            suggestion.replaceFirstChar {
                                                it.uppercase()
                                            },

                                            modifier =
                                                Modifier.weight(1f),

                                            fontSize = 14.sp,

                                            color = DarkGreen
                                        )

                                        Text(
                                            "↖",
                                            color = Color.Gray
                                        )
                                    }

                                    if (
                                        index <
                                        suggestions.lastIndex
                                    ) {

                                        HorizontalDivider(
                                            color =
                                                Color(0xFFECEFEA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chỉ hiển thị banner và danh mục
            // khi chưa xác nhận tìm kiếm
            if (submittedKeyword.isBlank()) {

                // Banner giới thiệu ứng dụng
                item {

                    Surface(

                        color = LightGreen,

                        shape = RoundedCornerShape(14.dp),

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {

                            Text(
                                "Tìm đúng món bạn đang cần.",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = DarkGreen
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Mượn đồ, thuê đồ và chia sẻ tiện ích cùng cộng đồng.",
                                fontSize = 13.sp,
                                color = Green
                            )
                        }
                    }
                }

                // Danh mục sản phẩm
                item {

                    HomeSectionTitle(
                        "Khám phá theo danh mục"
                    )

                    Spacer(Modifier.height(8.dp))

                    FlowRow(

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        vm.categories.forEach { category ->

                            FilterChip(

                                selected = false,

                                onClick = {
                                    onCategory(category)
                                },

                                label = {

                                    Text(
                                        categoryName(category),
                                        fontSize = 11.sp
                                    )
                                },

                                colors = FilterChipDefaults
                                    .filterChipColors(
                                        containerColor =
                                            Color.White
                                    )
                            )
                        }
                    }
                }
            }

            // Trạng thái tải dữ liệu
            if (vm.loading) {

                item {

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = Green
                        )
                    }
                }

            } else if (vm.error.isNotEmpty()) {

                // Thông báo khi tải dữ liệu thất bại
                item {

                    Text(
                        vm.error,
                        color = Color.Red
                    )

                    Button(
                        onClick = {
                            vm.loadProducts()
                        }
                    ) {

                        Text("Thử lại")
                    }
                }

            } else if (submittedKeyword.isNotBlank()) {

                // Hiển thị kết quả tìm kiếm ngay tại Home
                item {

                    HomeSectionTitle(
                        "Kết quả tìm kiếm"
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(

                        "Tìm thấy ${searchResults.size} sản phẩm " +
                                "cho \"$submittedKeyword\"",

                        fontSize = 12.sp,

                        color = Color.Gray
                    )
                }

                // Thông báo nếu không có sản phẩm
                if (searchResults.isEmpty()) {

                    item {

                        Box(

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Column(

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    "⌕",
                                    fontSize = 45.sp,
                                    color = Green
                                )

                                Text(
                                    "Không tìm thấy sản phẩm",
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreen
                                )

                                Spacer(
                                    Modifier.height(8.dp)
                                )

                                Text(
                                    "Hãy thử từ khóa khác.",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                } else {

                    // Danh sách sản phẩm tìm được
                    items(searchResults) { product ->

                        HomeSmallCard(product, onClick = { onProductClick(product) })
                    }
                }

                // Nút trở về giao diện Home ban đầu
                item {

                    OutlinedButton(

                        onClick = {
                            clearSearch()
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            "Quay lại trang chủ",
                            color = Green
                        )
                    }
                }

            } else {

                // Sản phẩm gợi ý nổi bật
                item {

                    HomeSectionTitle(
                        "Gợi ý dành cho bạn"
                    )

                    Spacer(Modifier.height(10.dp))

                    vm.recommendedProducts
                        .firstOrNull()?.let {

                            HomeLargeCard(it, onClick = { onProductClick(it) })
                        }
                }

                // Sản phẩm khác từ API
                item {

                    HomeSectionTitle(
                        "Khám phá thêm"
                    )
                }

                items(vm.otherProducts.take(2)) {

                    HomeSmallCard(it, onClick = { onProductClick(it) })
                }

                // Sản phẩm có giá tốt
                item {

                    HomeSectionTitle(
                        "Sản phẩm có giá tốt"
                    )
                }

                items(vm.bestPriceProducts.take(2)) {

                    HomeSmallCard(it, onClick = { onProductClick(it) })
                }
            }

            // Ghi chú về nguồn dữ liệu
            item {

                Text(

                    "Dữ liệu sản phẩm tham khảo. " +
                            "Giá thuê và lịch trống sẽ được " +
                            "cập nhật từ hệ thống RentLink.",

                    color = Color.Gray,

                    fontSize = 11.sp
                )
            }
        }
    }
}

// Hàm hiển thị tiêu đề từng nhóm sản phẩm
@Composable
private fun HomeSectionTitle(title: String) {

    Text(
        title,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = DarkGreen
    )
}

// Hàm hiển thị thẻ sản phẩm lớn
@Composable
private fun HomeLargeCard(product: Product, onClick: () -> Unit = {}) {

    OutlinedCard(

        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),

        shape = RoundedCornerShape(15.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            Color(0xFFDCE5DF)
        )
    ) {

        Column {

            // Tải ảnh trực tiếp từ API
            AsyncImage(

                model = product.image,

                contentDescription = product.name,

                contentScale = ContentScale.Fit,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Color(0xFFECEFEA))
            )

            Column(
                modifier = Modifier.padding(13.dp)
            ) {

                HomeProductInfo(product)
            }
        }
    }
}

// Hàm hiển thị thẻ sản phẩm nhỏ dạng hàng ngang
@Composable
private fun HomeSmallCard(product: Product, onClick: () -> Unit = {}) {

    OutlinedCard(

        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),

        shape = RoundedCornerShape(13.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            Color(0xFFDCE5DF)
        )
    ) {

        Row(

            modifier = Modifier.padding(10.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            AsyncImage(

                model = product.image,

                contentDescription = product.name,

                contentScale = ContentScale.Fit,

                modifier = Modifier
                    .size(95.dp)
                    .background(
                        Color(0xFFECEFEA),
                        RoundedCornerShape(10.dp)
                    )
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                HomeProductInfo(product)
            }
        }
    }
}

// Hàm hiển thị thông tin chung của sản phẩm
@Composable
private fun HomeProductInfo(product: Product) {

    Text(

        product.name,

        color = DarkGreen,

        fontWeight = FontWeight.Bold,

        fontSize = 14.sp
    )

    Spacer(Modifier.height(5.dp))

    // Ưu tiên sử dụng giá thuê thực tế nếu có
    Text(

        formatPrice(rentalPrice(product)),

        color = Green,

        fontWeight = FontWeight.Bold,

        fontSize = 13.sp
    )

    Spacer(Modifier.height(5.dp))


    Text(

        categoryName(product.category),

        color = Color.Gray,

        fontSize = 11.sp
    )

    Spacer(Modifier.height(6.dp))

    Surface(

        color = LightGreen,

        shape = RoundedCornerShape(20.dp)
    ) {

        Text(

            "Tham khảo",

            color = Green,

            fontSize = 10.sp,

            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 4.dp
            )
        )
    }
}