package com.example.rentlink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.rentlink.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    // Khởi tạo ứng dụng và hệ thống điều hướng.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppNavHost() } }
    }
}
