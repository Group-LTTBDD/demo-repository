package com.example.rentlink.feature.search

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import java.net.URL

// Model chứa dữ liệu sản phẩm lấy từ API
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val rating: Double,
    val category: String,
    val image: String
)

// Hàm lấy danh sách sản phẩm từ Internet
suspend fun getProducts(): List<Product> =
    withContext(Dispatchers.IO) {

        val url = URL(
            "https://dummyjson.com/products?limit=0"
        )

        val response = url.openConnection().apply {
            connectTimeout = 15000
            readTimeout = 15000
        }.getInputStream().bufferedReader().use {
            it.readText()
        }

        val json = JSONObject(response)
        val array = json.getJSONArray("products")

        val products = mutableListOf<Product>()

        // Chuyển dữ liệu JSON thành danh sách Product
        for (i in 0 until array.length()) {

            val item = array.getJSONObject(i)

            products.add(
                Product(
                    id = item.getInt("id"),
                    name = item.getString("title"),
                    price = item.getDouble("price"),
                    rating = item.getDouble("rating"),
                    category = item.getString("category"),
                    image = item.getString("thumbnail")
                )
            )
        }

        products
    }

// Hàm tạo giá thuê minh họa từ giá sản phẩm API
fun rentalPrice(price: Double): Int {
    return (price * 25000 * 0.02).toInt()
}

// Hàm định dạng giá tiền Việt Nam
fun formatPrice(price: Int): String {
    return "%,d".format(price)
        .replace(",", ".") + " đ/ngày"
}

// Hàm chuyển tên danh mục sang tiếng Việt
fun categoryName(category: String): String {

    return when (category) {
        "all" -> "Tất cả"
        "smartphones" -> "Điện thoại"
        "laptops" -> "Laptop"
        "tablets" -> "Máy tính bảng"
        "mobile-accessories" -> "Phụ kiện điện tử"
        "sports-accessories" -> "Thể thao"
        "furniture" -> "Nội thất"
        "mens-watches" -> "Đồng hồ nam"
        "womens-watches" -> "Đồng hồ nữ"
        "mens-shirts" -> "Áo nam"
        "womens-dresses" -> "Trang phục nữ"
        "motorcycle" -> "Xe máy"
        "vehicle" -> "Ô tô"
        "home-decoration" -> "Trang trí"
        else -> category.replace("-", " ")
    }
}

// ViewModel quản lý dữ liệu và trạng thái tìm kiếm
class SearchViewModel : ViewModel() {
    var products by mutableStateOf<List<Product>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf("")
        private set
    var keyword by mutableStateOf("")
    var category by mutableStateOf("all")
    var sortType by mutableStateOf("Phù hợp nhất")
    var searchFilter by mutableStateOf(SearchFilter())

    val categories get() = listOf("all") + products.map { it.category }.distinct()

    init { loadProducts() }

    // Tải dữ liệu từ API và cập nhật trạng thái giao diện
    fun loadProducts() {
        viewModelScope.launch {
            loading = true
            error = ""
            try { products = getProducts() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Không tải được dữ liệu. Kiểm tra Internet." }
            finally { loading = false }
        }
    }

    // Tìm kiếm, lọc và sắp xếp danh sách sản phẩm
    fun getResults(): List<Product> {
        // Tìm kiếm và lọc sản phẩm
        val filtered = products.filter { product ->

            val matchKeyword =
                product.name.contains(keyword, true) ||
                        categoryName(product.category)
                            .contains(keyword, true)

            val matchCategory =
                category == "all" ||
                        product.category == category

            // Kiểm tra sản phẩm có thỏa mãn bộ lọc không
            matchKeyword &&
                    matchCategory &&
                    rentalPrice(product.price) in
                    searchFilter.minPrice..searchFilter.maxPrice &&
                    product.rating >= searchFilter.rating
        }

        // Sắp xếp kết quả tìm kiếm
        return when (sortType) {

            "Giá thấp đến cao" ->
                filtered.sortedBy { it.price }

            "Giá cao đến thấp" ->
                filtered.sortedByDescending { it.price }

            "Đánh giá cao nhất" ->
                filtered.sortedByDescending { it.rating }

            else -> filtered
        }

    }
}
