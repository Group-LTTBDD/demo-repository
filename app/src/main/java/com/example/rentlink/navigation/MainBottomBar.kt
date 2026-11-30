package com.example.rentlink.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.rentlink.core.model.NavDestination

// Hiển thị năm mục điều hướng và giữ trạng thái khi đổi tab.
@Composable
fun MainBottomBar(nav: NavHostController) {
    val entry by nav.currentBackStackEntryAsState()
    val labels = listOf("Trang chủ", "Khám phá", "Đăng đồ", "Đơn thuê", "Cá nhân")
    val icons = listOf(Icons.Default.Home, Icons.Default.Search, Icons.Default.AddCircle,
        Icons.Default.ReceiptLong, Icons.Default.Person)
    NavigationBar {
        NavDestination.mainRoutes.forEachIndexed { index, route ->
            NavigationBarItem(
                selected = entry?.destination?.route == route,
                onClick = {
                    if (entry?.destination?.route != route) {
                        nav.navigate(route) {
                            // Trang chủ là gốc của khu vực chính, không quay về xác thực.
                            popUpTo(NavDestination.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(icons[index], contentDescription = labels[index]) },
                label = { Text(labels[index]) }
            )
        }
    }
}
