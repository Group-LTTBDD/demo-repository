package com.example.rentlink

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.rentlink.data.repository.ProductRepository
import com.example.rentlink.local.AppDb
import com.example.rentlink.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Khởi tạo SQLite trước khi vẽ giao diện
        AppDb.init(applicationContext)
        watchNetwork()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green,
                    onPrimary = Color.White,
                    secondary = Green,
                    secondaryContainer = SoftGreen,   // viên thuốc ở thanh điều hướng dưới
                    onSecondaryContainer = Green,
                    background = Bg,
                    surface = Color.White
                )
            ) {
                // Chỉ dùng MỘT bộ điều hướng duy nhất của nhóm
                AppNavHost()
            }
        }
    }

    // Báo cho ProductRepository biết khi mạng quay lại để tải dữ liệu mới
    private fun watchNetwork() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                ProductRepository.onNetworkBack()
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching {
            cm.registerNetworkCallback(request, callback)
            networkCallback = callback
        }
    }

    override fun onDestroy() {
        networkCallback?.let { cb ->
            runCatching {
                getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(cb)
            }
        }
        super.onDestroy()
    }
}