package com.example.rentlink.data.repository

import com.example.rentlink.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

// Repository quản lý dữ liệu sản phẩm cho thuê
object ProductRepository {

    // Hàm chuyển danh mục bài đăng sang mã bộ lọc hiện có.
    private fun category(value: String): String = when (value) {
        "Thiết bị điện tử", "Điện tử", "electronics" -> "electronics"
        "Thể thao", "sports" -> "sports"
        "Trang phục", "clothing" -> "clothing"
        "Phụ kiện", "accessories" -> "accessories"
        "Văn phòng phẩm", "office" -> "office"
        "Đồ gia dụng", "household" -> "household"
        else -> "other"
    }

    // Hàm đọc ngày cho thuê; ngày kết thúc bao gồm cả ngày đó.
    private fun date(value: String?, end: Boolean = false): Long? {
        if (value.isNullOrBlank()) return null
        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply { isLenient = false }
        val parsed = runCatching { fmt.parse(value) }.getOrNull() ?: return null
        return Calendar.getInstance().apply {
            time = parsed
            if (end) { add(Calendar.DAY_OF_MONTH, 1); add(Calendar.MILLISECOND, -1) }
        }.timeInMillis
    }

    // Hàm ánh xạ bài đăng Firestore sang model dùng chung Home/Search.
    private fun decode(d: DocumentSnapshot): Product? {
        val owner = d.getString("ownerId").orEmpty()
        val name = d.getString("name").orEmpty()
        val price = d.getLong("dailyPrice") ?: return null
        if (owner.isBlank() || name.isBlank() || price !in 1L..Int.MAX_VALUE.toLong()) return null
        val until = date(d.getString("availableUntil"), true)
        return Product(
            id = d.id.hashCode(), name = name, price = price.toDouble(),
            rating = 0.0, category = category(d.getString("category").orEmpty()),
            image = d.getString("imageUrl").orEmpty(), pricePerDay = price.toInt(),
            location = d.getString("area").orEmpty(), district = d.getString("area").orEmpty(),
            ownerId = owner, ownerName = d.getString("ownerName").orEmpty().ifBlank { "Chủ đồ" },
            available = d.getBoolean("available") != false && (until == null || until >= System.currentTimeMillis()),
            documentId = d.id, description = d.getString("description").orEmpty(),
            depositVnd = d.getLong("deposit"), availableFrom = date(d.getString("availableFrom")), availableUntil = until
        )
    }

    // Hàm đọc dữ liệu thật từ máy chủ Firebase, không lấy cache Firestore cũ.
    private suspend fun fetchFromNetwork(): List<Product> = suspendCancellableCoroutine { c ->
        FirebaseFirestore.getInstance().collection("listings").get(Source.SERVER)
            .addOnSuccessListener { result ->
                if (c.isActive) c.resume(result.documents.mapNotNull { runCatching { decode(it) }.getOrNull() })
            }.addOnFailureListener { if (c.isActive) c.resumeWithException(it) }
    }

    // Hàm yêu cầu Home/Search tải lại sau khi đăng hoặc sửa bài.
    fun refreshListings() { refreshTick++ }

    // null = đang dùng dữ liệu mới từ mạng.
    // Có giá trị = mất mạng, đang hiển thị bản sao đã lưu (SQLite) vào thời điểm đó.
    var offlineSavedAt by mutableStateOf<Long?>(null)
        private set

    // Tăng lên khi mạng quay lại để Home/Search tự tải dữ liệu mới
    var refreshTick by mutableIntStateOf(0)
        private set

    private var listingListener: ListenerRegistration? = null
    private var listeningUid: String? = null

    // Theo dõi bài đăng khi đăng nhập; gỡ listener khi đổi tài khoản.
    init {
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            val uid = auth.currentUser?.uid
            if (uid != listeningUid) {
                listingListener?.remove()
                listingListener = null
                listeningUid = uid
                if (uid != null) {
                    listingListener = FirebaseFirestore.getInstance()
                        .collection("listings")
                        .addSnapshotListener { snapshot, error ->
                            if (listeningUid == uid) {
                                if (error != null) {
                                    Log.e("ProductRepository", "Lỗi đồng bộ bài đăng", error)
                                } else if (snapshot != null) {
                                    refreshListings()
                                }
                            }
                        }
                }
            }
        }
    }

    // Hàm yêu cầu tải lại khi mạng kết nối trở lại.
    fun onNetworkBack() {
        if (offlineSavedAt != null) refreshTick++
    }

    // Lấy sản phẩm: ưu tiên mạng và lưu bản sao; lỗi mạng thì dùng bản sao gần nhất
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        try {
            val products = fetchFromNetwork()
            runCatching { ProductCacheRepository.save(products) }
            offlineSavedAt = null
            products
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = runCatching { ProductCacheRepository.load() }.getOrNull()
            if (cached != null) {
                offlineSavedAt = cached.savedAt
                cached.products.filter { it.documentId.isNotBlank() && it.ownerId.isNotBlank() }
            } else {
                throw e
            }
        }
    }
}