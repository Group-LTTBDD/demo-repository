package com.example.rentlink.navigation

import android.widget.Toast
import com.example.rentlink.feature.support.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rentlink.*
import com.example.rentlink.core.model.NavDestination
import com.example.rentlink.feature.search.*
import com.example.rentlink.feature.booking.*
import com.example.rentlink.feature.home.HomeScreen
import com.example.rentlink.feature.post.PostListingScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

// Bộ điều hướng duy nhất của app: gộp phần đăng nhập/đăng ký (Firebase) và các tab chính.
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    // Dùng chung trạng thái tìm kiếm giữa Home và Khám phá.
    val vm: SearchViewModel = viewModel()
    val bookingVm: BookingViewModel = viewModel()
    val openProduct: (Product) -> Unit = { bookingVm.select(it); nav.navigate("tv2_detail") }
    var searchVersion by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val entry by nav.currentBackStackEntryAsState()

    // Luôn hiển thị giới thiệu khi mở luồng ứng dụng.
    val start = NavDestination.WELCOME
    // Xoá toàn bộ lịch sử màn hình rồi sang màn đích
    fun resetTo(route: String) {
        vm.resetFilters()
        vm.keyword = ""
        searchVersion++
        nav.navigate(route) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            // Chỉ hiện thanh dưới ở khu vực chính
            if (entry?.destination?.route in NavDestination.mainRoutes) MainBottomBar(nav)
        }
    ) { padding ->
        NavHost(nav, startDestination = start, modifier = Modifier.padding(padding)) {

            composable(NavDestination.WELCOME) {
                WelcomeScreen(
                    onStart = { nav.navigate(NavDestination.REGISTER) },
                    onLogin = { nav.navigate(NavDestination.LOGIN) }
                )
            }

            composable(NavDestination.LOGIN) {
                LoginScreen(
                    onBack = { nav.popBackStack() },
                    onForgot = { nav.navigate(NavDestination.FORGOT) },
                    onRegister = { nav.navigate(NavDestination.REGISTER) },
                    onSuccess = { resetTo(NavDestination.HOME) }
                )
            }

            composable(NavDestination.REGISTER) {
                RegisterScreen(
                    onBack = { nav.popBackStack() },
                    onCreate = { phone -> nav.navigate(NavDestination.otp(phone, "register")) }
                )
            }

            composable(NavDestination.FORGOT) {
                ForgotPasswordScreen(
                    onBack = { nav.popBackStack() },
                    onSend = { phone -> nav.navigate(NavDestination.otp(phone, "reset")) }
                )
            }

            composable(NavDestination.OTP) { e ->
                val phone = e.arguments?.getString("phone") ?: ""
                val flow = e.arguments?.getString("flow") ?: "register"
                OtpScreen(
                    phone = phone,
                    onVerified = {
                        if (flow == "reset") {
                            nav.navigate(NavDestination.NEW_PASSWORD)
                        } else {
                            val user = FirebaseAuth.getInstance().currentUser
                            if (user == null) {
                                Toast.makeText(context, "Phiên xác thực hết hạn, thử lại", Toast.LENGTH_LONG).show()
                            } else {
                                val cred = EmailAuthProvider.getCredential(SignupDraft.email, SignupDraft.password)
                                user.linkWithCredential(cred).addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        // Lưu hồ sơ vào Firestore rồi mới vào Trang chủ
                                        val profile = UserProfile(SignupDraft.name, SignupDraft.email, phone)
                                        UserRepository.saveProfile(user.uid, profile) { ok ->
                                            SignupDraft.password = ""
                                            if (!ok) {
                                                Toast.makeText(context, "Chưa lưu được hồ sơ, kiểm tra mạng", Toast.LENGTH_LONG).show()
                                            }
                                            resetTo(NavDestination.HOME)
                                        }
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Không tạo được tài khoản: ${task.exception?.localizedMessage}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    onChangePhone = { nav.popBackStack() }
                )
            }

            composable(NavDestination.NEW_PASSWORD) {
                NewPasswordScreen(onDone = { resetTo(NavDestination.WELCOME) })
            }

            // ----- Các tab chính -----
            composable(NavDestination.HOME) {
                // Hàm chuyển sang Khám phá với từ khóa hoặc danh mục mới.
                fun openSearch(keyword: String, category: String) {
                    vm.resetFilters()
                    vm.keyword = keyword
                    vm.category = category
                    searchVersion++
                    nav.navigate(NavDestination.SEARCH) {
                        popUpTo(NavDestination.HOME) { saveState = true }
                        launchSingleTop = true
                    }
                }
                HomeScreen(
                    onSearch = { openSearch(it, "all") },
                    onCategory = { openSearch("", it) },
                    onFilter = { nav.navigate("search_filter") },
                    onProductClick = openProduct,
                    onNotifications = { nav.navigate("tv2_notifications") }
                )
            }
            composable(NavDestination.SEARCH) {
                key(searchVersion) { SearchScreen(vm = vm, onOpenFilter = { nav.navigate("search_filter") }, onProductClick = openProduct) }
            }
            composable("search_filter") {
                SearchFilterScreen(
                    currentFilter = vm.searchFilter.copy(category = vm.category, sortType = vm.sortType),
                    categories = vm.categories,
                    onBack = { nav.popBackStack() },
                    onApply = { filter ->
                        vm.searchFilter = filter
                        vm.category = filter.category
                        vm.sortType = filter.sortType
                        nav.popBackStack()
                        if (nav.currentDestination?.route != NavDestination.SEARCH) {
                            nav.navigate(NavDestination.SEARCH) { launchSingleTop = true }
                        }
                    },
                    countResults = { vm.getResults(it).size }
                )
            }
            composable(NavDestination.POST) {
                PostListingScreen(onPosted = {
                    nav.navigate(NavDestination.HOME) {
                        popUpTo(NavDestination.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
            }
            composable("tv2_detail") { bookingVm.selected?.let { ProductDetailScreen(it, { nav.popBackStack() }, { nav.navigate("tv2_booking") }) } }
            composable("tv2_booking") { bookingVm.selected?.let { BookingScreen(it, { nav.popBackStack() }) { start, end -> if (bookingVm.submit(start, end)) nav.navigate("tv2_payment") } } }
            // Kết nối màn hình thanh toán với trang Đơn thuê
            composable("tv2_payment") {
                bookingVm.draft?.let { draft ->
                    PaymentScreen(draft = draft, onBack = {nav.popBackStack()},
                        onPaid = { fullPayment ->
                            // Xác nhận và lưu đơn thuê tạm thời
                            if (bookingVm.confirmPayment(fullPayment) != null) {
                                // Chuyển sang Đơn thuê và giữ lại Home
                                nav.navigate(NavDestination.ORDERS) {
                                    popUpTo(NavDestination.HOME) {
                                        inclusive = false
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            }
                        }
                    )
                }
            }
            composable(NavDestination.ORDERS) {
                val order = bookingVm.draft?.takeIf { it.status == "PAYMENT_PENDING" }
                if (order == null) PendingScreen("Đơn thuê") else RentPage("Đơn của tôi", { nav.navigate(NavDestination.HOME) }) {
                    ProductSummary(order.product)
                    RentCosts(order)
                    Text("Đã gửi xác nhận chuyển khoản")
                }
            }
            composable("tv2_notifications") {
                val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                val prefs = context.getSharedPreferences("rentlink_notice_read", android.content.Context.MODE_PRIVATE)
                var readIds by remember(uid) { mutableStateOf(prefs.getStringSet(uid, emptySet())?.toSet().orEmpty()) }
                val notices = bookingVm.orders.map { order ->
                    RentalNotice(order.id, "Đã gửi xác nhận chuyển khoản", "Đơn thuê ${order.product.name} đang chờ xác nhận thanh toán.", "Trong phiên hiện tại", orderId = order.id, unread = order.id !in readIds)
                } + RentalNotice("welcome", "Chào mừng bạn đến với RentLink", "Khám phá những món đồ hữu ích quanh bạn và bắt đầu kế hoạch mới.", "Trước đó", today = false, unread = "welcome" !in readIds)
                NotificationScreen(notices, { nav.popBackStack() }, { id ->
                    readIds = readIds + id
                    prefs.edit().putStringSet(uid, readIds).apply()
                }, { _ -> nav.navigate(NavDestination.ORDERS) { launchSingleTop = true } })
            }
            composable("tv2_settings_entry") {
                SettingsSupportEntry({ nav.popBackStack() }, { nav.navigate("tv2_help") }, { nav.navigate("tv2_notifications") })
            }
            composable("tv2_help") {
                HelpScreen({ nav.popBackStack() }, { nav.navigate(NavDestination.ORDERS) { launchSingleTop = true } }, { nav.popBackStack(NavDestination.PROFILE, false) })
            }
            composable(NavDestination.PROFILE) {
                ProfileScreen(onLogout = { resetTo(NavDestination.WELCOME) }, onSettings = { nav.navigate("tv2_settings_entry") })
            }
        }
    }
}

// Màn tạm cho phần chưa làm
@Composable
private fun PendingScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$title — Chờ tích hợp giao diện")
    }
}