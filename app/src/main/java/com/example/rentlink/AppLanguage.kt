package com.example.rentlink

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppLanguage {
    // Trạng thái reactive: thay đổi giá trị này là toàn bộ UI Compose tự cập nhật ngay
    var current by mutableStateOf("vi")
        private set

    val isEnglish: Boolean
        get() = current == "en"

    // Khởi tạo khi mở app (đọc ngôn ngữ đã lưu)
    fun init(context: Context) {
        val prefs = context.getSharedPreferences("rentlink_prefs", Context.MODE_PRIVATE)
        current = prefs.getString("app_lang", "vi") ?: "vi"
    }

    // Đổi ngôn ngữ và lưu xuống máy
    fun setLanguage(context: Context, langCode: String) {
        current = langCode
        context.getSharedPreferences("rentlink_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("app_lang", langCode)
            .apply()
    }

    // Hàm tiện ích chọn chuỗi Việt / Anh nhanh gọn
    fun tr(vi: String, en: String): String = if (isEnglish) en else vi
}