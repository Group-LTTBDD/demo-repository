package com.example.rentlink.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.rentlink.core.components.CategoryItem
import com.example.rentlink.core.components.ProductCard
import com.example.rentlink.core.components.SearchBar
import com.example.rentlink.core.components.SectionHeader
import com.example.rentlink.core.components.RentButton

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onSearchClick: (String) -> Unit = {},
    onProductClick: (Int) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onAiClick: () -> Unit = {},
    onSeeAllClick: (String) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    HomeContent(
        state = state,
        modifier = modifier,
        onSearchChange = viewModel::updateSearchQuery,
        onCategoryClick = viewModel::selectCategory,
        onDistrictChange = viewModel::selectDistrict,
        onFavoriteClick = viewModel::toggleFavorite,
        onResetFilters = viewModel::resetFilters,
        onSearchClick = onSearchClick,
        onProductClick = onProductClick,
        onNotificationClick = onNotificationClick,
        onAiClick = onAiClick,
        onSeeAllClick = onSeeAllClick
    )
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onResetFilters: () -> Unit,
    onSearchClick: (String) -> Unit,
    onProductClick: (Int) -> Unit,
    onNotificationClick: () -> Unit,
    onAiClick: () -> Unit,
    onSeeAllClick: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            ),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // HEADER

        item {
            HomeHeader(
                userName = state.userName,
                onNotificationClick = onNotificationClick
            )
        }

        // CHỌN KHU VỰC

        item {
            DistrictSelector(
                selectedDistrict = state.selectedDistrict,
                onDistrictChange = onDistrictChange
            )
        }

        // TÌM KIẾM

        item {
            SearchBar(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = "Bạn đang tìm gì?",
                onSearch = onSearchClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // BANNER AI

        item {
            AiBanner(
                onClick = onAiClick
            )
        }

        // DANH MỤC

        item {
            HomeCategories(
                selectedCategory = state.selectedCategory,
                onCategoryClick = onCategoryClick
            )
        }

        if (state.filteredProducts.isEmpty()) {

            item {
                EmptyProducts(
                    onResetFilters = onResetFilters
                )
            }

        } else {

            // SẢN PHẨM GỢI Ý

            if (state.recommendedProducts.isNotEmpty()) {
                item {
                    ProductSection(
                        title = "Gợi ý dành cho bạn",
                        products = state.recommendedProducts,
                        favoriteIds = state.favoriteIds,
                        onFavoriteClick = onFavoriteClick,
                        onProductClick = onProductClick,
                        onSeeAllClick = {
                            onSeeAllClick("recommended")
                        }
                    )
                }
            }

            // SẢN PHẨM GẦN BẠN

            if (state.nearbyProducts.isNotEmpty()) {
                item {
                    ProductSection(
                        title = "Gần bạn",
                        products = state.nearbyProducts,
                        favoriteIds = state.favoriteIds,
                        onFavoriteClick = onFavoriteClick,
                        onProductClick = onProductClick,
                        onSeeAllClick = {
                            onSeeAllClick("nearby")
                        }
                    )
                }
            }

            // SẢN PHẨM ĐÁNH GIÁ TỐT

            if (state.topRatedProducts.isNotEmpty()) {
                item {
                    ProductSection(
                        title = "Đánh giá tốt",
                        products = state.topRatedProducts,
                        favoriteIds = state.favoriteIds,
                        onFavoriteClick = onFavoriteClick,
                        onProductClick = onProductClick,
                        onSeeAllClick = {
                            onSeeAllClick("top_rated")
                        }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }
}

// HEADER

@Composable
private fun HomeHeader(
    userName: String,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Xin chào, $userName!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Bạn muốn thuê gì?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        IconButton(
            onClick = onNotificationClick,
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Thông báo",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// CHỌN QUẬN

@Composable
private fun DistrictSelector(
    selectedDistrict: String,
    onDistrictChange: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val districts = listOf(
        "Tất cả khu vực",
        "Quận 1",
        "Quận 3",
        "Quận 7",
        "Bình Thạnh"
    )

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    expanded = true
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Khu vực",
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = selectedDistrict,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Chọn khu vực",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            districts.forEach { district ->

                DropdownMenuItem(
                    text = {
                        Text(district)
                    },
                    onClick = {
                        onDistrictChange(district)
                        expanded = false
                    }
                )
            }
        }
    }
}

// BANNER AI

@Composable
private fun AiBanner(
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                MaterialTheme.colorScheme.primary
            )
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Gợi ý thông minh AI",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Khám phá những món đồ phù hợp với nhu cầu của bạn.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
                    .copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Khám phá ngay →",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(Modifier.width(12.dp))

        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "Gợi ý AI",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(54.dp)
        )
    }
}

// DANH MỤC

private data class HomeCategory(
    val name: String,
    val icon: ImageVector
)

@Composable
private fun HomeCategories(
    selectedCategory: String,
    onCategoryClick: (String) -> Unit
) {
    val categories = listOf(
        HomeCategory(
            "Tất cả",
            Icons.Default.Apps
        ),
        HomeCategory(
            "Máy ảnh",
            Icons.Default.CameraAlt
        ),
        HomeCategory(
            "Điện tử",
            Icons.Default.Computer
        ),
        HomeCategory(
            "Thể thao",
            Icons.Default.FitnessCenter
        ),
        HomeCategory(
            "Học tập",
            Icons.Default.MenuBook
        ),
        HomeCategory(
            "Du lịch",
            Icons.Default.Backpack
        ),
        HomeCategory(
            "Gia dụng",
            Icons.Default.Home
        )
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "Danh mục"
        )

        categories.chunked(4).forEach { rowCategories ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowCategories.forEach { category ->

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CategoryItem(
                            name = category.name,
                            icon = category.icon,
                            selected =
                                selectedCategory == category.name,
                            onClick = {
                                onCategoryClick(category.name)
                            },
                            itemWidth = 76.dp,
                            boxSize = 56.dp
                        )
                    }
                }

                repeat(4 - rowCategories.size) {
                    Spacer(
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// DANH SÁCH SẢN PHẨM

@Composable
private fun ProductSection(
    title: String,
    products: List<HomeProduct>,
    favoriteIds: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onProductClick: (Int) -> Unit,
    onSeeAllClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = title,
            actionText = "Xem tất cả",
            onAction = onSeeAllClick
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = products,
                key = { it.id }
            ) { product ->

                ProductCard(
                    name = product.name,
                    price = product.price,
                    location = product.location,
                    rating = product.rating,
                    reviewCount = product.reviewCount,
                    distance = "${product.distanceKm} km",
                    status = product.status,
                    isFavorite = product.id in favoriteIds,
                    onFavoriteClick = {
                        onFavoriteClick(product.id)
                    },
                    onClick = {
                        onProductClick(product.id)
                    },
                    imageHeight = 140.dp,
                    modifier = Modifier.width(172.dp),
                    imageContent = {
                        Icon(
                            imageVector = productIcon(
                                product.category
                            ),
                            contentDescription = product.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                )
            }
        }
    }
}

private fun productIcon(
    category: String
): ImageVector {
    return when (category) {
        "Máy ảnh" -> Icons.Default.CameraAlt
        "Điện tử" -> Icons.Default.Computer
        "Thể thao" -> Icons.Default.FitnessCenter
        "Học tập" -> Icons.Default.MenuBook
        "Du lịch" -> Icons.Default.Backpack
        "Gia dụng" -> Icons.Default.Home
        else -> Icons.Default.Image
    }
}

// KHÔNG TÌM THẤY SẢN PHẨM

@Composable
private fun EmptyProducts(
    onResetFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Không tìm thấy sản phẩm",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Hãy thử từ khóa hoặc danh mục khác.",
            style = MaterialTheme.typography.bodyMedium
        )

        RentButton(
            text = "Xóa bộ lọc",
            outlined = true,
            onClick = onResetFilters
        )
    }
}

// PREVIEW

@Preview(
    name = "RentLink Home",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
fun HomeScreenPreview() {

    var state by remember {
        mutableStateOf(
            HomeUiState(
                products = sampleProducts()
            )
        )
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF26796A),
            onPrimary = Color.White,
            secondaryContainer = Color(0xFFE4F1EA),
            onSecondaryContainer = Color(0xFF26796A),
            background = Color(0xFFF4F8F5),
            onBackground = Color(0xFF1F3A33),
            surface = Color.White,
            onSurface = Color(0xFF1F3A33),
            surfaceVariant = Color(0xFFE4F1EA),
            onSurfaceVariant = Color(0xFF52645B),
            outlineVariant = Color(0xFFD3E0D9)
        )
    ) {
        HomeContent(
            state = state,

            onSearchChange = {
                state = state.copy(searchQuery = it)
            },

            onCategoryClick = { category ->
                state = state.copy(
                    selectedCategory =
                        if (state.selectedCategory == category)
                            "Tất cả"
                        else
                            category
                )
            },

            onDistrictChange = {
                state = state.copy(
                    selectedDistrict = it
                )
            },

            onFavoriteClick = { id ->

                val favorites = state.favoriteIds

                state = state.copy(
                    favoriteIds =
                        if (id in favorites)
                            favorites - id
                        else
                            favorites + id
                )
            },

            onResetFilters = {
                state = state.copy(
                    searchQuery = "",
                    selectedCategory = "Tất cả",
                    selectedDistrict = "Tất cả khu vực"
                )
            },

            onSearchClick = {},
            onProductClick = {},
            onNotificationClick = {},
            onAiClick = {},
            onSeeAllClick = {}
        )
    }
}