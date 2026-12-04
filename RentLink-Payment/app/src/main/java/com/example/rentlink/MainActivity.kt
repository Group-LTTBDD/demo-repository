package com.example.rentlink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.rentlink.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}