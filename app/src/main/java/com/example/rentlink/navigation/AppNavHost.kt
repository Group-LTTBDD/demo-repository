package com.example.rentlink.navigation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.data.repository.ProductRepository
import com.example.rentlink.local.SearchHistoryRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
import com.example.rentlink.feature.favorites.FavoritesScreen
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
    val scope = rememberCoroutineScope()
    val historyRepo = remember { SearchHistoryRepository(context) }

    // Kiểm tra phiên đăng nhập đã được lưu
    val start = remember {
        if (FirebaseAuth.getInstance().currentUser != null) {NavDestination.HOME} else {NavDestination.WELCOME}
    }
    // Xoá toàn bộ lịch sử màn hình rồi sang màn đích
    fun resetTo(route: String) {
        vm.resetFilters()
        vm.keyword = ""
        searchVersion++
        nav.navigate(route) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    Scaffold(
        containerColor = Bg,
        // Thanh trên dùng chung cho 5 màn hình chính
        topBar = {
            val route = entry?.destination?.route
            if (route in NavDestination.mainRoutes) {
                MainTopBar(showNotification = route != NavDestination.POST,
                    onNotificationClick = { } ) } },
                        // Kết nối chức năng thông báo sau

        // Chỉ hiện thanh dưới ở khu vực chính
        bottomBar = { if (entry?.destination?.route in NavDestination.mainRoutes) MainBottomBar(nav) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
        // Mất mạng: báo đang xem dữ liệu đã lưu (SQLite)
        val savedAt = ProductRepository.offlineSavedAt
        val currentRoute = entry?.destination?.route
        if (savedAt != null &&
            (currentRoute == NavDestination.HOME || currentRoute == NavDestination.SEARCH)
        ) {
            OfflineBanner(savedAt)
        }
        NavHost(nav, startDestination = start, modifier = Modifier.weight(1f)) {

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
                    // Tìm từ Trang chủ cũng được ghi vào lịch sử tìm kiếm
                    if (keyword.isNotBlank()) {
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
                        scope.launch { historyRepo.add(uid, keyword.trim()) }
                    }
                    nav.navigate(NavDestination.SEARCH) {
                        popUpTo(NavDestination.HOME) { saveState = true }
                        launchSingleTop = true
                    }
                }
                HomeScreen(
                    onSearch = { openSearch(it, "all") },
                    onCategory = { openSearch("", it) },
                    onFilter = { nav.navigate("search_filter") },
                    onProductClick = openProduct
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
                        onPaid = {
                            // Xác nhận và lưu đơn thuê tạm thời
                            if (bookingVm.confirmPayment() != null) {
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
            composable(NavDestination.PROFILE) {
                ProfileScreen(
                    onOpenFavorites = { nav.navigate("favorites") },
                    onLogout = { resetTo(NavDestination.WELCOME) }
                )
            }
            composable("favorites") {
                FavoritesScreen(
                    onBack = { nav.popBackStack() },
                    onProductClick = openProduct
                )
            }
        }
        }
    }
}

// Dải thông báo khi đang dùng dữ liệu đã lưu
@Composable
private fun OfflineBanner(savedAt: Long) {
    val time = remember(savedAt) {
        SimpleDateFormat("HH:mm dd/MM/yyyy", Locale("vi", "VN")).format(Date(savedAt))
    }
    Text(
        text = "Không có kết nối mạng · đang hiển thị dữ liệu đã lưu lúc $time",
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF4D6))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = Color(0xFF6B5200),
        fontSize = 12.sp
    )
}

// Màn tạm cho phần chưa làm
@Composable
private fun PendingScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$title — Chờ tích hợp giao diện")
    }
}