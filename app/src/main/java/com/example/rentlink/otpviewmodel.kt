package com.example.rentlink
import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import android.util.Log
data class OtpUiState(
    val otp: String = "",
    val isSending: Boolean = false,
    val isVerifying: Boolean = false,
    val secondsLeft: Int = 0,
    val error: String? = null,
    val verified: Boolean = false
)

class OtpViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var timerJob: Job? = null

    private val _state = MutableStateFlow(OtpUiState())
    val state = _state.asStateFlow()

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        // Android tự đọc được SMS -> đăng nhập luôn, không cần gõ
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            signIn(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("OtpVM", "verify failed: ${e.javaClass.simpleName}: ${e.message}", e)
            val msg = when (e) {
                is FirebaseAuthInvalidCredentialsException -> "Số điện thoại không hợp lệ"
                is FirebaseTooManyRequestsException -> "Bạn thử quá nhiều lần, vui lòng đợi một lúc"
                else -> "Không gửi được mã: ${e.localizedMessage}"
            }
            _state.update { it.copy(isSending = false, error = msg) }
        }

        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
            verificationId = id
            resendToken = token
            _state.update { it.copy(isSending = false, error = null) }
            startTimer()
        }
    }

    fun sendOtp(activity: Activity, phone: String, resend: Boolean = false) {
        _state.update { it.copy(isSending = true, error = null) }
        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(toE164(phone))
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resend) resendToken?.let { builder.setForceResendingToken(it) }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    fun onOtpChange(value: String) {
        if (value.length > 6 || !value.all { it.isDigit() }) return
        _state.update { it.copy(otp = value, error = null) }
        if (value.length == 6) verify(value)   // đủ 6 số thì tự xác minh
    }

    private fun verify(code: String) {
        val id = verificationId ?: return
        signIn(PhoneAuthProvider.getCredential(id, code))
    }

    private fun signIn(credential: PhoneAuthCredential) {
        _state.update { it.copy(isVerifying = true) }
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _state.update { it.copy(isVerifying = false, verified = true) }
            } else {
                val msg = when ((task.exception as? FirebaseAuthInvalidCredentialsException)?.errorCode) {
                    "ERROR_SESSION_EXPIRED" -> "Mã đã hết hạn"
                    "ERROR_INVALID_VERIFICATION_CODE" -> "Mã không đúng"
                    else -> "Xác thực thất bại, thử lại"
                }
                _state.update { it.copy(isVerifying = false, otp = "", error = msg) }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (s in 60 downTo 0) {
                _state.update { it.copy(secondsLeft = s) }
                delay(1000)
            }
        }
    }

    // "090 123 4567" -> "+84901234567"
    private fun toE164(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.startsWith("0")) "+84" + digits.drop(1) else "+$digits"
    }
}