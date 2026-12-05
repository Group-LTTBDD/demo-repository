package com.example.rentlink.data.repository

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.rentlink.data.model.Product
import com.example.rentlink.local.AppDb
import org.json.JSONObject

data class CachedProducts(val products: List<Product>, val savedAt: Long)

// Lưu bản sao danh sách sản phẩm gần nhất vào SQLite để xem khi mất mạng.
// Hàm ở đây chạy đồng bộ: nơi gọi phải ở luồng nền (ProductRepository đã dùng Dispatchers.IO).
object ProductCacheRepository {

    fun save(products: List<Product>) {
        val helper = AppDb.getOrNull() ?: return
        val db = helper.writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            db.delete("product_cache", null, null)          // chỉ giữ bản mới nhất
            val v = ContentValues()
            for (p in products) {
                v.clear()
                v.put("json", toJson(p))
                v.put("saved_at", now)
                db.insertWithOnConflict("product_cache", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun load(): CachedProducts? {
        val helper = AppDb.getOrNull() ?: return null
        val products = mutableListOf<Product>()
        var savedAt = 0L
        helper.readableDatabase.query(
            "product_cache", arrayOf("json", "saved_at"),
            null, null, null, null, "row_id ASC"
        ).use { c ->
            while (c.moveToNext()) {
                runCatching { fromJson(JSONObject(c.getString(0))) }
                    .getOrNull()?.let { products += it }
                savedAt = c.getLong(1)
            }
        }
        return if (products.isEmpty()) null else CachedProducts(products, savedAt)
    }

    private fun toJson(p: Product): String = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("price", p.price)
        put("rating", p.rating)
        put("category", p.category)
        put("image", p.image)
        put("pricePerDay", p.pricePerDay ?: JSONObject.NULL)
        put("location", p.location)
        put("district", p.district)
        put("ownerId", p.ownerId)
        put("ownerName", p.ownerName)
        put("available", p.available ?: JSONObject.NULL)
        put("documentId", p.documentId)
        put("description", p.description)
        put("depositVnd", p.depositVnd ?: JSONObject.NULL)
        put("availableFrom", p.availableFrom ?: JSONObject.NULL)
        put("availableUntil", p.availableUntil ?: JSONObject.NULL)
    }.toString()

    private fun fromJson(o: JSONObject): Product = Product(
        id = o.getInt("id"),
        name = o.getString("name"),
        price = o.getDouble("price"),
        rating = o.getDouble("rating"),
        category = o.getString("category"),
        image = o.getString("image"),
        pricePerDay = if (o.isNull("pricePerDay")) null else o.getInt("pricePerDay"),
        location = o.optString("location"),
        district = o.optString("district"),
        ownerId = o.optString("ownerId"),
        ownerName = o.optString("ownerName"),
        available = if (o.isNull("available")) null else o.getBoolean("available"),
        documentId = o.optString("documentId"),
        description = o.optString("description"),
        depositVnd = if (o.isNull("depositVnd")) null else o.getLong("depositVnd"),
        availableFrom = if (o.isNull("availableFrom")) null else o.getLong("availableFrom"),
        availableUntil = if (o.isNull("availableUntil")) null else o.getLong("availableUntil")
    )
}
