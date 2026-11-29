package com.example.rentlink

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppNav() } }
    }
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "welcome") {

        composable("welcome") {
            WelcomeScreen(
                onStart = { nav.navigate("register") },
                // Tạm thời chưa có màn Đăng nhập nên mở Quên mật khẩu để test
                onLogin = { nav.navigate("forgot") }
            )
        }

        composable("register") {
            RegisterScreen(
                onBack = { nav.popBackStack() },
                onCreate = { phone -> nav.navigate("otp/$phone/register") }
            )
        }

        composable("forgot") {
            ForgotPasswordScreen(
                onBack = { nav.popBackStack() },
                onSend = { phone -> nav.navigate("otp/$phone/reset") }
            )
        }

        composable("otp/{phone}/{flow}") { entry ->
            val phone = entry.arguments?.getString("phone") ?: ""
            val flow = entry.arguments?.getString("flow") ?: "register"
            OtpScreen(
                phone = phone,
                onVerified = {
                    if (flow == "reset") nav.navigate("newpass")
                    else nav.navigate("home") { popUpTo("welcome") }
                },
                onChangePhone = { nav.popBackStack() }
            )
        }

        composable("newpass") {
            NewPasswordScreen(onDone = {
                nav.navigate("welcome") { popUpTo("welcome") { inclusive = true } }
            })
        }

        composable("home") {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Trang chủ RentLink")
            }
        }
    }
}