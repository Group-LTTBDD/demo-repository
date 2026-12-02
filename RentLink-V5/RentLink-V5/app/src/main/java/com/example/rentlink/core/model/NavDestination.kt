package com.example.rentlink.core.model

import android.net.Uri

// Khai báo đường dẫn dùng chung cho các màn hình.
object NavDestination {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT = "forgot"
    const val OTP = "otp/{phone}/{flow}"
    const val NEW_PASSWORD = "newpass"
    const val HOME = "home"
    const val SEARCH = "search"
    const val POST = "post"
    const val ORDERS = "orders"
    const val PROFILE = "profile"
    val mainRoutes = listOf(HOME, SEARCH, POST, ORDERS, PROFILE)

    // Tạo đường dẫn OTP và mã hóa số điện thoại để truyền an toàn qua route.
    fun otp(phone: String, flow: String) = "otp/${Uri.encode(phone)}/${Uri.encode(flow)}"
}
