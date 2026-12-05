package com.example.rentlink.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.rentlink.core.model.NavDestination
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
// Hàm hiển thị logo và chuông thông báo dùng chung
@Composable
fun MainTopBar(
    showNotification: Boolean = true,
    onNotificationClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(48.dp)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo ứng dụng
        Text(
            text = "rentlink",
            color = Color(0xFF24786B),
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        // Chỉ hiển thị chuông khi được cho phép
        if (showNotification) {
            IconButton(onClick = onNotificationClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Thông báo",
                    tint = Color(0xFF247568),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
// Hàm xem trước giao diện thanh trên
@Preview(showBackground = true)
@Composable
fun MainTopBarPreview() { MainTopBar() }