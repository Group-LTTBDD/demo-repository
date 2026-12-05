package com.example.rentlink.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Lịch sử tìm kiếm theo từng tài khoản. Chỉ giữ MAX_KEEP từ khoá gần nhất.
class SearchHistoryRepository(context: Context) {
    private val helper = AppDb.get(context)

    suspend fun recent(uid: String, limit: Int = 5): List<String> = withContext(Dispatchers.IO) {
        val list = mutableListOf<String>()
        helper.readableDatabase.query(
            "search_history", arrayOf("keyword"),
            "user_id = ?", arrayOf(uid),
            null, null, "searched_at DESC", limit.toString()
        ).use { c ->
            while (c.moveToNext()) list += c.getString(0)
        }
        list
    }

    // Tìm lại từ đã có thì đưa lên đầu (không phân biệt hoa/thường)
    suspend fun add(uid: String, keyword: String) = withContext(Dispatchers.IO) {
        val k = keyword.trim()
        if (k.isNotEmpty()) {
            val db = helper.writableDatabase
            val v = ContentValues().apply {
                put("user_id", uid)
                put("keyword", k)
                put("searched_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("search_history", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            db.execSQL(
                "DELETE FROM search_history WHERE user_id = ? AND keyword NOT IN " +
                    "(SELECT keyword FROM search_history WHERE user_id = ? " +
                    "ORDER BY searched_at DESC LIMIT ?)",
                arrayOf<Any>(uid, uid, MAX_KEEP)
            )
        }
    }

    suspend fun remove(uid: String, keyword: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete(
            "search_history", "user_id = ? AND keyword = ?", arrayOf(uid, keyword)
        )
        Unit
    }

    suspend fun clear(uid: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("search_history", "user_id = ?", arrayOf(uid))
        Unit
    }

    private companion object {
        const val MAX_KEEP = 20
    }
}
