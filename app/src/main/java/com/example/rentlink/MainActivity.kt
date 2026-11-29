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
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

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
                onLogin = { nav.navigate("login") }          // thay "forgot" cũ
            )
        }

        composable("login") {
            LoginScreen(
                onBack = { nav.popBackStack() },
                onForgot = { nav.navigate("forgot") },
                onRegister = { nav.navigate("register") },
                onSuccess = { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }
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
            val context = LocalContext.current
            val phone = entry.arguments?.getString("phone") ?: ""
            val flow = entry.arguments?.getString("flow") ?: "register"
            OtpScreen(
                phone = phone,
                onVerified = {
                    if (flow == "reset") {
                        nav.navigate("newpass")
                    } else {
                        val user = FirebaseAuth.getInstance().currentUser
                        val cred = EmailAuthProvider.getCredential(SignupDraft.email, SignupDraft.password)
                        if (user == null) {
                            Toast.makeText(context, "Phiên xác thực hết hạn, thử lại", Toast.LENGTH_LONG).show()
                        } else {
                            user.linkWithCredential(cred).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    nav.navigate("home") { popUpTo("welcome") { inclusive = true } }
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