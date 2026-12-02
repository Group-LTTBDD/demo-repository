package com.example.rentlink.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Cơ sở dữ liệu SQLite trên máy (file rentlink.db). Cả app dùng chung MỘT đối tượng.
// 4 bảng: search_history (lịch sử tìm kiếm), listing_drafts (bản nháp bài đăng),
// product_cache (bản sao sản phẩm gần nhất để xem khi mất mạng),
// favorites (sản phẩm yêu thích của từng tài khoản).
class AppDb private constructor(context: Context) :
    SQLiteOpenHelper(context, "rentlink.db", null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE search_history (
                user_id TEXT NOT NULL,
                keyword TEXT NOT NULL COLLATE NOCASE,
                searched_at INTEGER NOT NULL,
                PRIMARY KEY (user_id, keyword)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE listing_drafts (
                user_id TEXT PRIMARY KEY,
                json TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE product_cache (
                row_id INTEGER PRIMARY KEY AUTOINCREMENT,
                json TEXT NOT NULL,
                saved_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        createFavorites(db)
    }

    private fun createFavorites(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorites (
                user_id TEXT NOT NULL,
                product_key TEXT NOT NULL,
                product_id INTEGER NOT NULL,
                document_id TEXT NOT NULL,
                name TEXT NOT NULL,
                price REAL NOT NULL,
                price_per_day INTEGER,
                rating REAL NOT NULL,
                category TEXT NOT NULL,
                image TEXT NOT NULL,
                description TEXT NOT NULL,
                location TEXT NOT NULL,
                district TEXT NOT NULL,
                owner_id TEXT NOT NULL,
                owner_name TEXT NOT NULL,
                available INTEGER,
                deposit_vnd INTEGER,
                available_from INTEGER,
                available_until INTEGER,
                created_at INTEGER NOT NULL,
                PRIMARY KEY (user_id, product_key)
            )
            """.trimIndent()
        )
    }

    // Nâng cấp từng bước để KHÔNG mất dữ liệu cũ:
    // - từ bản < 2 (bản thử nghiệm): xoá và tạo lại tất cả
    // - từ bản 2 lên 3: chỉ thêm bảng favorites
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            listOf("search_history", "listing_drafts", "product_cache", "favorites").forEach {
                db.execSQL("DROP TABLE IF EXISTS $it")
            }
            onCreate(db)
            return
        }
        if (oldVersion < 3) createFavorites(db)
    }

    companion object {
        private const val DB_VERSION = 3

        @Volatile
        private var instance: AppDb? = null

        // Gọi 1 lần trong MainActivity.onCreate
        fun init(context: Context) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) instance = AppDb(context.applicationContext)
                }
            }
        }

        fun get(context: Context): AppDb {
            init(context)
            return instance!!
        }

        // Dành cho nơi không có Context (ví dụ ProductRepository)
        fun getOrNull(): AppDb? = instance
    }
}
