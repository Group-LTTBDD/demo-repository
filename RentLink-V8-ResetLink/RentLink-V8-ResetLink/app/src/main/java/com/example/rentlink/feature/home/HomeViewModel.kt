package com.example.rentlink.feature.home

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentlink.data.model.Product
import com.example.rentlink.data.repository.ProductRepository
import com.example.rentlink.feature.search.rentalCategories
import com.example.rentlink.feature.search.rentalPrice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.drop

// ViewModel quản lý dữ liệu trang chủ
class HomeViewModel : ViewModel() {

    // Danh sách sản phẩm
    var products by mutableStateOf<List<Product>>(
        emptyList()
    )
        private set

    // Trạng thái tải dữ liệu
    var loading by mutableStateOf(true)
        private set

    // Thông báo lỗi
    var error by mutableStateOf("")
        private set

    // Tải dữ liệu khi khởi tạo
    init {
        loadProducts()
        // Khi mạng quay lại thì tải dữ liệu mới thay cho bản đã lưu
        viewModelScope.launch {
            snapshotFlow { ProductRepository.refreshTick }
                .drop(1)
                .collect { loadProducts() }
        }
    }

    // Hàm lấy dữ liệu từ Repository
    fun loadProducts() {

        viewModelScope.launch {

            loading = true
            error = ""

            try {

                products = ProductRepository.getProducts()
                    .filter { it.available != false }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = "Không thể tải dữ liệu"

            } finally {

                loading = false
            }
        }
    }

    // Danh mục dùng chung với Search
    val categories: List<String>
        get() = rentalCategories

    // Danh sách sản phẩm gợi ý theo thứ tự dữ liệu
    val recommendedProducts: List<Product>
        get() = products.take(3)

    // Danh sách sản phẩm có giá thuê thấp
    val bestPriceProducts: List<Product>
        get() = products.sortedBy {
            rentalPrice(it)
        }.take(3)

    // Danh sách sản phẩm khám phá thêm
    val otherProducts: List<Product>
        get() = products.sortedByDescending {
            it.id
        }.take(3)
}