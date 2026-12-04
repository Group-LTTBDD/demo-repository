package com.example.rentlink.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.rentlink.core.model.NavDestination

// Hàm hiển thị và xử lý thanh điều hướng phía dưới
@Composable
fun MainBottomBar(nav: NavHostController) {

    val entry by nav.currentBackStackEntryAsState()

    val labels = listOf(
        "Trang chủ",
        "Khám phá",
        "Đăng đồ",
        "Đơn thuê",
        "Cá nhân"
    )
// Danh sách icon dạng viền
    val icons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.Explore,
        Icons.Outlined.AddCircleOutline,
        Icons.Outlined.DateRange,
        Icons.Outlined.PersonOutline
    )

    NavigationBar {

        NavDestination.mainRoutes.forEachIndexed { index, route ->

            NavigationBarItem(

                selected = entry?.destination?.route == route,

                onClick = {

                    if (entry?.destination?.route != route) {

                        // Xử lý riêng khi nhấn Trang chủ
                        if (route == NavDestination.HOME) {

                            // Quay trực tiếp về Home
                            val returned = nav.popBackStack(
                                NavDestination.HOME,
                                inclusive = false
                            )

                            // Nếu Home không tồn tại thì mở lại
                            if (!returned) {
                                nav.navigate(NavDestination.HOME) {
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            }

                        } else {

                            // Giữ trạng thái của các tab còn lại
                            nav.navigate(route) {

                                popUpTo(NavDestination.HOME) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                },

                icon = {
                    Icon(
                        icons[index],
                        contentDescription = labels[index]
                    )
                },

                label = {
                    Text(labels[index])
                }
            )
        }
    }
}