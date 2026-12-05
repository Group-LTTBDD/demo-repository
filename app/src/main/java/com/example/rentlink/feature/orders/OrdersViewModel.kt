package com.example.rentlink.feature.orders

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

class OrdersViewModel : ViewModel() {

    // Danh sách đơn đi thuê
    var renterOrders by mutableStateOf<List<RentalOrder>>(
        emptyList()
    )
        private set

    // Danh sách đơn cho thuê
    var ownerOrders by mutableStateOf<List<RentalOrder>>(
        emptyList()
    )
        private set

    // Chi tiết đơn đang được mở
    var selectedOrder by mutableStateOf<RentalOrder?>(null)
        private set

    // Trạng thái tải danh sách
    var loading by mutableStateOf(false)
        private set

    // Trạng thái tải chi tiết
    var detailLoading by mutableStateOf(false)
        private set

    // Trạng thái đang xử lý
    var processing by mutableStateOf(false)
        private set

    // Nội dung lỗi
    var errorMessage by mutableStateOf("")
        private set

    private var renterListener: ListenerRegistration? = null

    private var ownerListener: ListenerRegistration? = null

    private var detailListener: ListenerRegistration? = null

    // ID tài khoản đang đăng nhập
    val uid: String
        get() = FirebaseAuth.getInstance()
            .currentUser?.uid.orEmpty()

    // Hàm tải danh sách đơn thuê và cho thuê
    fun loadOrders() {

        stopListening()

        renterOrders = emptyList()
        ownerOrders = emptyList()
        errorMessage = ""

        val currentUid = uid

        if (currentUid.isBlank()) {
            loading = false
            errorMessage = "Bạn chưa đăng nhập."
            return
        }

        loading = true

        var renterLoaded = false
        var ownerLoaded = false

        renterListener = OrderRepository.listenRenterOrders(
            uid = currentUid,

            onResult = { orders ->

                if (uid == currentUid) {

                    renterOrders = orders
                    renterLoaded = true

                    loading = !(renterLoaded && ownerLoaded)
                }
            },

            onError = { error ->

                if (uid == currentUid) {
                    errorMessage = error
                    renterLoaded = true
                    loading = !(renterLoaded && ownerLoaded)
                }
            }
        )

        ownerListener = OrderRepository.listenOwnerOrders(
            uid = currentUid,

            onResult = { orders ->

                if (uid == currentUid) {

                    ownerOrders = orders
                    ownerLoaded = true

                    loading = !(renterLoaded && ownerLoaded)
                }
            },

            onError = { error ->

                if (uid == currentUid) {
                    errorMessage = error
                    ownerLoaded = true
                    loading = !(renterLoaded && ownerLoaded)
                }
            }
        )
    }

    // Hàm tìm đơn thuê theo ID
    fun findOrder(orderId: String): RentalOrder? {

        return (renterOrders + ownerOrders)
            .firstOrNull {
                it.id == orderId
            }
    }

    // Hàm tải chi tiết đơn thuê
    fun loadOrder(orderId: String) {

        stopDetailListening()

        selectedOrder = findOrder(orderId)
        detailLoading = true
        errorMessage = ""

        val currentUid = uid

        if (currentUid.isBlank() || orderId.isBlank()) {
            selectedOrder = null
            detailLoading = false
            errorMessage = "Không thể mở đơn thuê."
            return
        }

        detailListener = OrderRepository.listenOrder(
            orderId = orderId,

            onResult = { order ->

                if (uid == currentUid) {
                    selectedOrder = order
                    detailLoading = false
                }
            },

            onError = { error ->

                if (uid == currentUid) {
                    errorMessage = error
                    detailLoading = false
                }
            }
        )
    }

    // Hàm tạo yêu cầu thuê mới
    fun createOrder(
        order: RentalOrder,
        onSuccess: (String) -> Unit
    ) {

        if (processing) return

        processing = true
        errorMessage = ""

        OrderRepository.createOrder(
            order = order,

            onSuccess = { id ->
                processing = false
                onSuccess(id)
            },

            onError = { error ->
                processing = false
                errorMessage = error
            }
        )
    }

    // Hàm thay đổi trạng thái đơn thuê
    fun changeStatus(
        orderId: String,
        status: OrderStatus,
        rejectReason: String = "",
        fullPayment: Boolean? = null,
        onSuccess: () -> Unit = {}
    ) {

        if (processing) return

        processing = true
        errorMessage = ""

        OrderRepository.updateStatus(
            orderId = orderId,
            newStatus = status,
            rejectReason = rejectReason,
            fullPayment = fullPayment,

            onSuccess = {
                processing = false
                onSuccess()
            },

            onError = { error ->
                processing = false
                errorMessage = error
            }
        )
    }

    // Hàm xóa nội dung lỗi
    fun clearError() {
        errorMessage = ""
    }

    // Hàm dừng theo dõi danh sách đơn
    fun stopListening() {

        renterListener?.remove()
        ownerListener?.remove()

        renterListener = null
        ownerListener = null
    }

    // Hàm dừng theo dõi chi tiết đơn
    fun stopDetailListening() {

        detailListener?.remove()
        detailListener = null
    }

    // Hàm xóa dữ liệu phiên khi cần thiết
    fun clearSession() {

        stopListening()
        stopDetailListening()

        renterOrders = emptyList()
        ownerOrders = emptyList()
        selectedOrder = null

        loading = false
        detailLoading = false
        processing = false
        errorMessage = ""
    }

    // Hàm giải phóng listener khi ViewModel bị hủy
    override fun onCleared() {

        stopListening()
        stopDetailListening()

        super.onCleared()
    }
}