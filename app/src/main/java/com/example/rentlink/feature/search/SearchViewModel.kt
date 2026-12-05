package com.example.rentlink.feature.search

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentlink.data.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.drop
import java.text.Normalizer
import java.util.Locale

// Giữ tương thích với các màn hình đang sử dụng Product
typealias Product =
        com.example.rentlink.data.model.Product

// Danh mục dùng chung của RentLink
val rentalCategories = listOf(
    "all",
    "electronics",
    "sports",
    "clothing",
    "accessories",
    "office",
    "household",
    "other"
)

// Hàm lấy sản phẩm thông qua Repository
suspend fun getProducts(): List<Product> {
    return ProductRepository.getProducts()
}

// Hàm tính giá thuê minh họa từ API
fun rentalPrice(price: Double): Int {
    return (price * 25000 * 0.02).toInt()
}

// Hàm ưu tiên sử dụng giá thuê thực tế
fun rentalPrice(product: Product): Int {
    return product.pricePerDay
        ?: rentalPrice(product.price)
}

// Hàm định dạng giá tiền Việt Nam
fun formatPrice(price: Int): String {
    return "%,d".format(Locale.US, price)
        .replace(",", ".") + " đ/ngày"
}

// Hàm phân nhóm danh mục sản phẩm
fun categoryGroup(category: String): String {

    return when (category) {

        "electronics",
        "smartphones",
        "laptops",
        "tablets",
        "cameras",
        "mobile-accessories" -> "electronics"

        "sports",
        "sports-accessories" -> "sports"

        "clothing",
        "mens-shirts",
        "womens-dresses",
        "tops",
        "mens-shoes",
        "womens-shoes" -> "clothing"

        "accessories",
        "mens-watches",
        "womens-watches",
        "womens-bags",
        "womens-jewellery",
        "sunglasses" -> "accessories"

        "office",
        "office-supplies",
        "stationery" -> "office"

        "household",
        "furniture",
        "home-decoration",
        "kitchen-accessories" -> "household"

        else -> "other"
    }
}

// Hàm chuyển danh mục sang tiếng Việt
fun categoryName(category: String): String {

    return when (category) {

        "all" -> "Tất cả"
        "electronics" -> "Điện tử"
        "sports" -> "Thể thao"
        "clothing" -> "Trang phục"
        "accessories" -> "Phụ kiện"
        "office" -> "Văn phòng phẩm"
        "household" -> "Đồ gia dụng"
        "other" -> "Khác"

        else -> categoryName(categoryGroup(category))
    }
}

// Hàm chuẩn hóa chữ tiếng Việt thành không dấu
fun normalizeText(text: String): String {

    return Normalizer.normalize(
        text.lowercase(Locale.ROOT),
        Normalizer.Form.NFD
    )
        .replace("\\p{M}+".toRegex(), "")
        .replace("đ", "d")
        .replace("[^a-z0-9]+".toRegex(), " ")
        .trim()
}

// Từ điển hỗ trợ tìm kiếm tiếng Việt và tiếng Anh
private val searchDictionary = mapOf(

    // Thiết bị điện tử
    "dien thoai" to listOf(
        "phone", "smartphone", "iphone", "smartphones"
    ),

    "may tinh" to listOf(
        "laptop", "macbook", "computer"
    ),

    "may tinh bang" to listOf(
        "tablet", "ipad", "tablets"
    ),

    "may anh" to listOf(
        "camera"
    ),

    "tai nghe" to listOf(
        "headphone", "earphone", "earbuds", "airpods"
    ),

    "loa" to listOf(
        "speaker"
    ),

    "may chieu" to listOf(
        "projector"
    ),

    "sac du phong" to listOf(
        "power bank"
    ),

    "dong ho thong minh" to listOf(
        "smartwatch", "smart watch", "apple watch"
    ),

    // Đồ thể thao
    "vot" to listOf(
        "racket", "racquet"
    ),

    "cau long" to listOf(
        "badminton", "shuttlecock"
    ),

    "bong da" to listOf(
        "football", "soccer"
    ),

    "bong ro" to listOf(
        "basketball"
    ),

    "bong chuyen" to listOf(
        "volleyball"
    ),

    "bong" to listOf(
        "ball", "football", "basketball", "volleyball"
    ),

    "ta" to listOf(
        "dumbbell", "barbell", "kettlebell"
    ),

    "tham yoga" to listOf(
        "yoga mat"
    ),

    // Trang phục
    "ao" to listOf(
        "shirt", "blouse", "top", "jacket"
    ),

    "ao so mi" to listOf(
        "shirt", "mens shirts"
    ),

    "ao thun" to listOf(
        "t shirt", "tee"
    ),

    "ao khoac" to listOf(
        "jacket", "coat"
    ),

    "vay" to listOf(
        "dress", "skirt", "gown"
    ),

    "dam" to listOf(
        "dress", "gown"
    ),

    "giay" to listOf(
        "shoe", "shoes", "sneaker", "heels"
    ),

    "dep" to listOf(
        "sandal", "slipper"
    ),

    // Phụ kiện
    "dong ho" to listOf(
        "watch", "watches"
    ),

    "tui xach" to listOf(
        "bag", "handbag", "purse"
    ),

    "balo" to listOf(
        "backpack"
    ),

    "kinh" to listOf(
        "glasses", "sunglasses"
    ),

    "kinh mat" to listOf(
        "sunglasses"
    ),

    "trang suc" to listOf(
        "jewellery", "jewelry",
        "necklace", "earring", "bracelet", "ring"
    ),

    "day chuyen" to listOf(
        "necklace"
    ),

    "nhan" to listOf(
        "ring"
    ),

    // Văn phòng phẩm
    "may in" to listOf(
        "printer"
    ),

    "may tinh cam tay" to listOf(
        "calculator"
    ),

    "may scan" to listOf(
        "scanner"
    ),

    // Đồ gia dụng và trang trí
    "chau cay" to listOf(
        "plant", "plant pot", "potted plant", "flower pot"
    ),

    "cay canh" to listOf(
        "plant", "potted plant"
    ),

    "binh hoa" to listOf(
        "vase"
    ),

    "den" to listOf(
        "lamp", "light"
    ),

    "ghe" to listOf(
        "chair", "stool"
    ),

    "guong" to listOf(
        "mirror"
    ),

    "quat" to listOf(
        "fan"
    ),

    "may hut bui" to listOf(
        "vacuum"
    ),

    "may xay" to listOf(
        "blender", "mixer"
    ),

    "noi com dien" to listOf(
        "rice cooker"
    ),

    // Các sản phẩm thuộc nhóm Khác
    "xe may" to listOf(
        "motorcycle", "motorbike", "scooter"
    ),

    "o to" to listOf(
        "vehicle", "car", "sedan", "suv"
    ),

    "xe hoi" to listOf(
        "vehicle", "car"
    ),

    "xe dap" to listOf(
        "bicycle", "cycling"
    ),

    "leu" to listOf(
        "tent"
    ),

    "cam trai" to listOf(
        "camping", "tent", "lantern"
    ),

    "nhac cu" to listOf(
        "guitar", "piano", "drum", "violin"
    ),

    "dan" to listOf(
        "guitar", "piano", "violin"
    )
)

// Hàm kiểm tra từ hoặc cụm từ trong nội dung
private fun containsPhrase(
    text: String,
    phrase: String
): Boolean {

    return " $text ".contains(" $phrase ")
}

// Hàm kiểm tra sản phẩm có khớp từ khóa tìm kiếm
fun matchesKeyword(
    product: Product,
    keyword: String
): Boolean {

    // Chuẩn hóa từ khóa người dùng nhập
    val query = normalizeText(keyword)

    // Không nhập từ khóa thì hiển thị tất cả
    if (query.isBlank()) {
        return true
    }

    // Tạo nội dung tìm kiếm từ thông tin sản phẩm
    val searchableText = normalizeText(
        listOf(
            product.name,
            product.category,
            categoryName(product.category),
            product.location,
            product.district
        ).joinToString(" ")
    )

    // Tìm trực tiếp theo tên hoặc danh mục
    if (searchableText.contains(query)) {
        return true
    }

    // Tìm từ tiếng Anh tương ứng với tiếng Việt
    val translations = searchDictionary[query]
        ?: emptyList()

    return translations.any { translation ->

        containsPhrase(
            searchableText,
            normalizeText(translation)
        )
    }
}
// Hàm tạo danh sách từ khóa gợi ý từ sản phẩm API
fun getSearchSuggestions(
    products: List<Product>,
    keyword: String
): List<String> {

    val query = normalizeText(keyword)

    if (query.isBlank()) {
        return emptyList()
    }

    val suggestions = mutableListOf<String>()

    // Gợi ý từ khóa tiếng Việt
    searchDictionary.keys.forEach { word ->

        if (word.startsWith(query)) {

            val exists = products.any { product ->
                matchesKeyword(product, word)
            }

            if (exists) {
                suggestions.add(word)
            }
        }
    }

    // Gợi ý theo tên sản phẩm thực tế
    products.forEach { product ->

        if (normalizeText(product.name).contains(query)) {
            suggestions.add(product.name)
        }
    }

    // Loại bỏ từ khóa trùng và giới hạn 6 gợi ý
    return suggestions
        .distinctBy { normalizeText(it) }
        .take(6)
}


// ViewModel quản lý tìm kiếm và bộ lọc
class SearchViewModel : ViewModel() {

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

    // Từ khóa tìm kiếm
    var keyword by mutableStateOf("")

    // Danh mục đang chọn
    var category by mutableStateOf("all")

    // Kiểu sắp xếp
    var sortType by mutableStateOf("Phù hợp nhất")

    // Điều kiện bộ lọc
    var searchFilter by mutableStateOf(SearchFilter())

    // Danh mục dùng chung
    val categories get() = rentalCategories

    // Tải dữ liệu khi khởi tạo ViewModel
    init {
        loadProducts()
        // Khi mạng quay lại thì tải dữ liệu mới thay cho bản đã lưu
        viewModelScope.launch {
            snapshotFlow { ProductRepository.refreshTick }
                .drop(1)
                .collect { loadProducts() }
        }
    }

    // Hàm tải dữ liệu từ Repository
    fun loadProducts() {

        viewModelScope.launch {

            loading = true
            error = ""

            try {

                products = ProductRepository.getProducts()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = "Không tải được dữ liệu"

            } finally {

                loading = false
            }
        }
    }

    // Hàm tìm kiếm, lọc và sắp xếp sản phẩm
    fun getResults(
        filter: SearchFilter = searchFilter.copy(
            category = category,
            sortType = sortType
        )
    ): List<Product> {

        val filtered = products.filter { product ->

            // Tìm kiếm tiếng Việt và tiếng Anh
            val matchKeyword =
                matchesKeyword(product, keyword)

            // Kiểm tra danh mục
            val matchCategory =
                filter.category == "all" ||
                        categoryGroup(product.category) ==
                        filter.category

            // Kiểm tra khoảng giá thuê
            val matchPrice =
                rentalPrice(product) in
                        filter.minPrice..filter.maxPrice


            // Loại bỏ sản phẩm không còn cho thuê
            val matchAvailable =
                product.available != false

            matchKeyword &&
                    matchCategory &&
                    matchPrice &&
                    matchAvailable
        }

        // Sắp xếp danh sách sau khi lọc
        return when (filter.sortType) {

            "Giá thấp đến cao" ->
                filtered.sortedBy {
                    rentalPrice(it)
                }

            "Giá cao đến thấp" ->
                filtered.sortedByDescending {
                    rentalPrice(it)
                }


            else -> filtered
        }
    }

    // Hàm xóa điều kiện lọc giá
    fun clearPriceFilter() {

        searchFilter = searchFilter.copy(
            minPrice = SearchFilter().minPrice,
            maxPrice = SearchFilter().maxPrice
        )
    }


    // Hàm xóa điều kiện lọc danh mục
    fun clearCategoryFilter() {

        category = "all"

        searchFilter = searchFilter.copy(
            category = "all"
        )
    }

    // Hàm đặt lại toàn bộ điều kiện lọc
    fun resetFilters() {

        category = "all"

        sortType = "Phù hợp nhất"

        searchFilter = SearchFilter()
    }
}