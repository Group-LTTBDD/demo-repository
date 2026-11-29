package com.example.rentlink.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.rentlink.*
import com.example.rentlink.core.model.NavDestination
import com.example.rentlink.feature.search.SearchScreen
// Quản lý điều hướng, giữ nguyên xử lý Firebase của nhóm.
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    // Chỉ hiện thanh điều hướng sau khi vào khu vực chính.
    Scaffold(bottomBar = {
        if (entry?.destination?.route in NavDestination.mainRoutes) MainBottomBar(nav)
    }) { padding ->
    NavHost(nav, startDestination = NavDestination.WELCOME, modifier = Modifier.padding(padding)) {

        composable(NavDestination.WELCOME) {
            WelcomeScreen(
                onStart = { nav.navigate(NavDestination.REGISTER) },
                onLogin = { nav.navigate(NavDestination.LOGIN) }          // thay "forgot" cũ
            )
        }

        composable(NavDestination.LOGIN) {
            LoginScreen(
                onBack = { nav.popBackStack() },
                onForgot = { nav.navigate(NavDestination.FORGOT) },
                onRegister = { nav.navigate(NavDestination.REGISTER) },
                onSuccess = { nav.navigate(NavDestination.HOME) { popUpTo(NavDestination.WELCOME) { inclusive = true } } }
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

        composable(NavDestination.OTP) { entry ->
            val context = LocalContext.current
            val phone = entry.arguments?.getString("phone") ?: ""
            val flow = entry.arguments?.getString("flow") ?: "register"
            OtpScreen(
                phone = phone,
                onVerified = {
                    if (flow == "reset") {
                        nav.navigate(NavDestination.NEW_PASSWORD)
                    } else {
                        val user = FirebaseAuth.getInstance().currentUser
                        val cred = EmailAuthProvider.getCredential(SignupDraft.email, SignupDraft.password)
                        if (user == null) {
                            Toast.makeText(context, "Phiên xác thực hết hạn, thử lại", Toast.LENGTH_LONG).show()
                        } else {
                            user.linkWithCredential(cred).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    nav.navigate(NavDestination.HOME) { popUpTo(NavDestination.WELCOME) { inclusive = true } }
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
            NewPasswordScreen(onDone = {
                nav.navigate(NavDestination.WELCOME) { popUpTo(NavDestination.WELCOME) { inclusive = true } }
            })
        }

        // Các màn hình thật sẽ được ghép khi thành viên bàn giao.
        composable(NavDestination.HOME) { PendingScreen("Trang chủ") }
        // Điều hướng đến màn hình tìm kiếm sản phẩm
        composable(NavDestination.SEARCH) {SearchScreen() }
        composable(NavDestination.POST) { PendingScreen("Đăng đồ") }
        composable(NavDestination.ORDERS) { PendingScreen("Đơn thuê") }
        composable(NavDestination.PROFILE) { PendingScreen("Cá nhân") }
    }
    }
}

// Hiển thị màn hình tạm, không triển khai thay chức năng của thành viên khác.
@Composable
private fun PendingScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$title — Chờ tích hợp giao diện")
    }
}
