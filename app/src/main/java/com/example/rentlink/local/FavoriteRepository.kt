package com.example.rentlink.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.rentlink.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Sản phẩm yêu thích của từng tài khoản, lưu trong SQLite (bảng favorites).
// Lưu cả bản sao thông tin sản phẩm nên mở danh sách yêu thích được cả khi mất mạng.
class FavoriteRepository(context: Context) {
    private val helper = AppDb.get(context)

    // Khoá sản phẩm: ưu tiên id Firestore, không có thì dùng id số của API
    private fun key(p: Product) = p.documentId.ifBlank { p.id.toString() }

    suspend fun isFavorite(uid: String, p: Product): Boolean = withContext(Dispatchers.IO) {
        helper.readableDatabase.query(
            "favorites", arrayOf("product_key"),
            "user_id = ? AND product_key = ?", arrayOf(uid, key(p)),
            null, null, null
        ).use { it.moveToFirst() }
    }

    // Đang thích thì bỏ thích, chưa thích thì thêm. Trả về trạng thái mới (true = đang thích).
    suspend fun toggle(uid: String, p: Product): Boolean = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val removed = db.delete("favorites", "user_id = ? AND product_key = ?", arrayOf(uid, key(p)))
        if (removed > 0) {
            false
        } else {
            val v = ContentValues().apply {
                put("user_id", uid)
                put("product_key", key(p))
                put("product_id", p.id)
                put("document_id", p.documentId)
                put("name", p.name)
                put("price", p.price)
                if (p.pricePerDay != null) put("price_per_day", p.pricePerDay) else putNull("price_per_day")
                put("rating", p.rating)
                put("category", p.category)
                put("image", p.image)
                put("description", p.description)
                put("location", p.location)
                put("district", p.district)
                put("owner_id", p.ownerId)
                put("owner_name", p.ownerName)
                if (p.available != null) put("available", if (p.available) 1 else 0) else putNull("available")
                if (p.depositVnd != null) put("deposit_vnd", p.depositVnd) else putNull("deposit_vnd")
                if (p.availableFrom != null) put("available_from", p.availableFrom) else putNull("available_from")
                if (p.availableUntil != null) put("available_until", p.availableUntil) else putNull("available_until")
                put("created_at", System.currentTimeMillis())
            }
            db.insert("favorites", null, v)
            true
        }
    }

    suspend fun remove(uid: String, p: Product) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("favorites", "user_id = ? AND product_key = ?", arrayOf(uid, key(p)))
        Unit
    }

    suspend fun count(uid: String): Int = withContext(Dispatchers.IO) {
        helper.readableDatabase.query(
            "favorites", arrayOf("product_key"), "user_id = ?", arrayOf(uid), null, null, null
        ).use { it.count }
    }

    // Mới thích nằm trên cùng
    suspend fun getAll(uid: String): List<Product> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Product>()
        helper.readableDatabase.query(
            "favorites", null, "user_id = ?", arrayOf(uid), null, null, "created_at DESC"
        ).use { c ->
            while (c.moveToNext()) list += c.toProduct()
        }
        list
    }

    private fun Cursor.str(name: String): String = getString(getColumnIndexOrThrow(name))

    private fun Cursor.nullableLong(name: String): Long? {
        val i = getColumnIndexOrThrow(name)
        return if (isNull(i)) null else getLong(i)
    }

    private fun Cursor.toProduct(): Product = Product(
        id = getInt(getColumnIndexOrThrow("product_id")),
        name = str("name"),
        price = getDouble(getColumnIndexOrThrow("price")),
        rating = getDouble(getColumnIndexOrThrow("rating")),
        category = str("category"),
        image = str("image"),
        pricePerDay = nullableLong("price_per_day")?.toInt(),
        location = str("location"),
        district = str("district"),
        ownerId = str("owner_id"),
        ownerName = str("owner_name"),
        available = nullableLong("available")?.let { it != 0L },
        documentId = str("document_id"),
        description = str("description"),
        depositVnd = nullableLong("deposit_vnd"),
        availableFrom = nullableLong("available_from"),
        availableUntil = nullableLong("available_until")
    )
}
