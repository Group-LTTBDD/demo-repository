package com.example.rentlink.feature.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeProduct(
    val id: Int,
    val name: String,
    val price: String,
    val category: String,
    val location: String,
    val distanceKm: Double,
    val rating: Double,
    val reviewCount: Int,
    val status: String = "Còn trống",
    val recommended: Boolean = true
)

data class HomeUiState(
    val userName: String = "Bạn",
    val selectedDistrict: String = "Tất cả khu vực",
    val searchQuery: String = "",
    val selectedCategory: String = "Tất cả",
    val products: List<HomeProduct> = emptyList(),
    val favoriteIds: Set<Int> = emptySet()
) {
    val filteredProducts: List<HomeProduct>
        get() = products.filter { product ->

            val matchesSearch =
                product.name.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                )

            val matchesCategory =
                selectedCategory == "Tất cả" ||
                        product.category == selectedCategory

            val matchesDistrict =
                selectedDistrict == "Tất cả khu vực" ||
                        product.location == selectedDistrict

            matchesSearch &&
                    matchesCategory &&
                    matchesDistrict
        }

    val recommendedProducts: List<HomeProduct>
        get() = filteredProducts.filter {
            it.recommended
        }

    val nearbyProducts: List<HomeProduct>
        get() = filteredProducts.sortedBy {
            it.distanceKm
        }

    val topRatedProducts: List<HomeProduct>
        get() = filteredProducts
            .filter { it.rating >= 4.8 }
            .sortedByDescending { it.rating }
}

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            products = sampleProducts()
        )
    )

    val uiState = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun selectCategory(category: String) {
        _uiState.update {
            it.copy(
                selectedCategory =
                    if (it.selectedCategory == category)
                        "Tất cả"
                    else
                        category
            )
        }
    }

    fun selectDistrict(district: String) {
        _uiState.update {
            it.copy(selectedDistrict = district)
        }
    }

    fun updateUserName(name: String) {
        _uiState.update {
            it.copy(userName = name)
        }
    }

    fun toggleFavorite(productId: Int) {
        _uiState.update { state ->

            val favorites = state.favoriteIds

            state.copy(
                favoriteIds =
                    if (productId in favorites)
                        favorites - productId
                    else
                        favorites + productId
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = "Tất cả",
                selectedDistrict = "Tất cả khu vực"
            )
        }
    }
}

internal fun sampleProducts(): List<HomeProduct> {
    return listOf(

        HomeProduct(
            id = 1,
            name = "Máy ảnh Sony A6400",
            price = "150.000đ/ngày",
            category = "Máy ảnh",
            location = "Quận 1",
            distanceKm = 1.2,
            rating = 4.9,
            reviewCount = 24
        ),

        HomeProduct(
            id = 2,
            name = "MacBook Air M2",
            price = "200.000đ/ngày",
            category = "Điện tử",
            location = "Quận 7",
            distanceKm = 2.5,
            rating = 4.8,
            reviewCount = 18
        ),

        HomeProduct(
            id = 3,
            name = "Máy ảnh Fujifilm X-T30",
            price = "180.000đ/ngày",
            category = "Máy ảnh",
            location = "Bình Thạnh",
            distanceKm = 3.2,
            rating = 4.9,
            reviewCount = 32
        ),

        HomeProduct(
            id = 4,
            name = "Lều cắm trại 4 người",
            price = "100.000đ/ngày",
            category = "Du lịch",
            location = "Quận 3",
            distanceKm = 1.8,
            rating = 4.7,
            reviewCount = 15
        ),

        HomeProduct(
            id = 5,
            name = "Máy chiếu mini",
            price = "120.000đ/ngày",
            category = "Điện tử",
            location = "Quận 1",
            distanceKm = 0.8,
            rating = 4.8,
            reviewCount = 21
        ),

        HomeProduct(
            id = 6,
            name = "Vợt cầu lông Yonex",
            price = "50.000đ/ngày",
            category = "Thể thao",
            location = "Quận 7",
            distanceKm = 4.0,
            rating = 4.6,
            reviewCount = 12
        ),

        HomeProduct(
            id = 7,
            name = "Máy tính Casio",
            price = "30.000đ/ngày",
            category = "Học tập",
            location = "Bình Thạnh",
            distanceKm = 2.1,
            rating = 4.8,
            reviewCount = 16
        ),

        HomeProduct(
            id = 8,
            name = "Bộ dụng cụ sửa chữa",
            price = "80.000đ/ngày",
            category = "Gia dụng",
            location = "Quận 3",
            distanceKm = 3.5,
            rating = 4.7,
            reviewCount = 10
        )
    )
}