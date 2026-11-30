package com.example.rentlink.navigation

import android.widget.Toast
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
import com.example.rentlink.feature.search.SearchScreen
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

// Bộ điều hướng duy nhất của app: gộp phần đăng nhập/đăng ký (Firebase) và các tab chính.
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val entry by nav.currentBackStackEntryAsState()

    // Đã đăng nhập từ trước -> vào thẳng Trang chủ (quyết định 1 lần lúc mở app)
    val start = remember {
        if (FirebaseAuth.getInstance().currentUser != null) NavDestination.HOME
        else NavDestination.WELCOME
    }

    // Xoá toàn bộ lịch sử màn hình rồi sang màn đích
    fun resetTo(route: String) {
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
                HomeScreen(
                    onOpenSearch = {
                        nav.navigate(NavDestination.SEARCH) {
                            popUpTo(NavDestination.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(NavDestination.SEARCH) { SearchScreen() }
            composable(NavDestination.POST) { PendingScreen("Đăng đồ") }
            composable(NavDestination.ORDERS) { PendingScreen("Đơn thuê") }
            composable(NavDestination.PROFILE) {
                ProfileScreen(onLogout = { resetTo(NavDestination.WELCOME) })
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