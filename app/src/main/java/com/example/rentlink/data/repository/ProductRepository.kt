package com.example.rentlink.data.repository

import com.example.rentlink.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

// Repository quản lý dữ liệu sản phẩm cho thuê
object ProductRepository {

    // Các danh mục sản phẩm được phép hiển thị
    private val allowedCategories = setOf(

        // Điện tử
        "smartphones",
        "laptops",
        "tablets",
        "mobile-accessories",
        "cameras",

        // Thể thao
        "sports-accessories",

        // Trang phục
        "mens-shirts",
        "womens-dresses",
        "tops",
        "mens-shoes",
        "womens-shoes",

        // Phụ kiện
        "mens-watches",
        "womens-watches",
        "womens-bags",
        "womens-jewellery",
        "sunglasses",

        // Đồ gia dụng và trang trí
        "home-decoration",
        "kitchen-accessories",
        "furniture",

        // Văn phòng phẩm
        "office-supplies",
        "stationery",

        // Các sản phẩm thuộc nhóm Khác
        "motorcycle",
        "vehicle",
        "musical-instruments",
        "camping"
    )

    // Danh sách từ khóa sản phẩm cần loại bỏ
    private val excludedKeywords = listOf(

        // Nội thất cồng kềnh
        "sofa",
        "bed",
        "mattress",
        "wardrobe",
        "cabinet",
        "bookshelf",
        "dresser",
        "dining table",

        // Đồ vệ sinh cá nhân
        "toothbrush",
        "toothpaste",
        "shampoo",
        "soap",
        "sponge",
        "tissue",
        "towel",

        // Đồ tiêu hao
        "disposable",
        "detergent",
        "cleaning liquid",
        "paper towel",
        "napkin",
        "plastic bag",

        // Phụ kiện điện thoại nhỏ
        "phone case",
        "mobile cover",
        "screen protector",
        "charging cable",
        "usb cable",

        // Đồ dùng nhà bếp thông thường
        "spoon",
        "fork",
        "knife",
        "cutting board",
        "bottle",
        "plate",
        "peeler",
        "grater"
    )

    // Hàm kiểm tra sản phẩm có được phép hiển thị không
    private fun isRentalProduct(product: Product): Boolean {

        // Kiểm tra danh mục sản phẩm
        val validCategory =
            product.category.lowercase() in allowedCategories

        // Kiểm tra tên sản phẩm cần loại bỏ
        val invalidName = excludedKeywords.any { keyword ->

            product.name.contains(
                keyword,
                ignoreCase = true
            )
        }

        // Chỉ giữ sản phẩm thuộc danh mục phù hợp
        // và không nằm trong danh sách loại bỏ
        return validCategory && !invalidName
    }

    // Hàm lấy danh sách sản phẩm từ API
    private suspend fun fetchFromNetwork(): List<Product> =
        withContext(Dispatchers.IO) {

            // Nguồn dữ liệu thử nghiệm
            val url = URL(
                "https://dummyjson.com/products?limit=0"
            )

            val response = url.openConnection().apply {

                connectTimeout = 15000
                readTimeout = 15000

            }.getInputStream().bufferedReader().use {

                it.readText()
            }

            // Đọc dữ liệu JSON
            val json = JSONObject(response)
            val array = json.getJSONArray("products")

            val products = mutableListOf<Product>()

            // Chuyển dữ liệu JSON thành đối tượng Product
            for (i in 0 until array.length()) {

                val item = array.getJSONObject(i)

                val product = Product(

                    id = item.getInt("id"),

                    name = item.getString("title"),

                    price = item.getDouble("price"),

                    rating = item.getDouble("rating"),

                    category = item.getString("category"),

                    image = item.getString("thumbnail"),
                    description = item.optString("description")
                )

                // Chỉ thêm sản phẩm phù hợp
                if (isRentalProduct(product)) {

                    products.add(product)
                }
            }

            products
        }

    // null = đang dùng dữ liệu mới từ mạng.
    // Có giá trị = mất mạng, đang hiển thị bản sao đã lưu (SQLite) vào thời điểm đó.
    var offlineSavedAt by mutableStateOf<Long?>(null)
        private set

    // Tăng lên khi mạng quay lại để Home/Search tự tải dữ liệu mới
    var refreshTick by mutableIntStateOf(0)
        private set

    fun onNetworkBack() {
        if (offlineSavedAt != null) refreshTick++
    }

    // Lấy sản phẩm: ưu tiên mạng và lưu bản sao; lỗi mạng thì dùng bản sao gần nhất
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        try {
            val products = fetchFromNetwork()
            if (products.isNotEmpty()) {
                runCatching { ProductCacheRepository.save(products) }
            }
            offlineSavedAt = null
            products
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = runCatching { ProductCacheRepository.load() }.getOrNull()
            if (cached != null) {
                offlineSavedAt = cached.savedAt
                cached.products
            } else {
                throw e
            }
        }
    }
}