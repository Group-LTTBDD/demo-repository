package com.example.rentlink

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OtpScreen(
    phone: String,                 // số điện thoại truyền từ màn trước
    onVerified: () -> Unit,
    onChangePhone: () -> Unit,
    vm: OtpViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()

    LaunchedEffect(Unit) { activity?.let { vm.sendOtp(it, phone) } }
    LaunchedEffect(state.verified) { if (state.verified) onVerified() }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Nhập mã xác thực", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Mã gồm 6 số đã được gửi đến ${maskPhone(phone)}", color = Color.Gray)
        Spacer(Modifier.height(32.dp))

        OtpInput(
            value = state.otp,
            onValueChange = vm::onOtpChange,
            isError = state.error != null
        )

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFD32F2F), fontSize = 14.sp)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.onOtpChange(state.otp) },
            enabled = state.otp.length == 6 && !state.isVerifying,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.isVerifying) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Xác nhận")
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { activity?.let { vm.sendOtp(it, phone, resend = true) } },
            enabled = state.secondsLeft == 0 && !state.isSending,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (state.secondsLeft > 0) "Gửi lại sau ${state.secondsLeft} giây" else "Gửi lại mã")
        }

        TextButton(onClick = onChangePhone) { Text("Đổi số điện thoại") }
    }
}

@Composable
fun OtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    length: Int = 6,
    autoFocus: Boolean = false
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(length) { i ->
                    val borderColor = when {
                        isError -> Color(0xFFD32F2F)
                        i == value.length -> Color(0xFF26796A)
                        else -> Color(0xFFD9D9D9)
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp, 52.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = value.getOrNull(i)?.toString() ?: "",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
}

// "0901234567" -> "090 *** 4567"
fun maskPhone(phone: String): String {
    val d = phone.filter { it.isDigit() }
    return if (d.length >= 7) "${d.take(3)} *** ${d.takeLast(4)}" else phone
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}