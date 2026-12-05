package com.example.rentlink.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rentlink.*
import com.example.rentlink.core.model.NavDestination
import com.example.rentlink.data.repository.ProductRepository
import com.example.rentlink.feature.booking.*
import com.example.rentlink.feature.favorites.FavoritesScreen
import com.example.rentlink.feature.home.HomeScreen
import com.example.rentlink.feature.orders.*
import com.example.rentlink.feature.post.ListingRepository
import com.example.rentlink.feature.post.MyListingsScreen
import com.example.rentlink.feature.post.PostListingScreen
import com.example.rentlink.feature.post.RentalListing
import com.example.rentlink.feature.search.*
import com.example.rentlink.feature.support.*
import com.example.rentlink.local.SearchHistoryRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Bộ điều hướng duy nhất của app: gộp phần đăng nhập/đăng ký (Firebase) và các tab chính.
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    // Dùng chung trạng thái tìm kiếm giữa Home và Khám phá.
    val vm: SearchViewModel = viewModel()
    val bookingVm: BookingViewModel = viewModel()
    // ViewModel quản lý đơn thuê trên Firebase
    val ordersVm: OrdersViewModel = viewModel()
    var initialOwnerTab by remember { mutableStateOf(false) }
    var pendingOnly by remember { mutableStateOf(false) }
    var paymentOrder by remember { mutableStateOf<RentalOrder?>(null) }
    val openProduct: (Product) -> Unit = {
        bookingVm.select(it)
        nav.navigate("tv2_detail")
    }
    var searchVersion by remember { mutableStateOf(0) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        AppLanguage.setLanguage(context, "vi")
    }

    val entry by nav.currentBackStackEntryAsState()

    // Theo dõi tài khoản và thông báo độc lập với màn hình Orders.
    val auth = remember { FirebaseAuth.getInstance() }
    var noticeUid by remember { mutableStateOf(auth.currentUser?.uid.orEmpty()) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener {
            noticeUid = it.currentUser?.uid.orEmpty()
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    // Theo dõi dấu đã đọc trên hồ sơ Firebase của tài khoản hiện tại.
    var readIds by remember(noticeUid) { mutableStateOf(emptySet<String>()) }
    DisposableEffect(noticeUid) {
        val uid = noticeUid
        val listener = if (uid.isNotBlank()) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && auth.currentUser?.uid == uid) {
                        readIds = (snapshot?.get("readNoticeIds") as? List<*>)
                            .orEmpty()
                            .filterIsInstance<String>()
                            .toSet()
                    }
                }
        } else {
            null
        }
        onDispose { listener?.remove() }
    }

    var renterNotices by remember(noticeUid) { mutableStateOf(emptyList<RentalOrder>()) }
    var ownerNotices by remember(noticeUid) { mutableStateOf(emptyList<RentalOrder>()) }
    var noticeError by remember(noticeUid) { mutableStateOf("") }

    DisposableEffect(noticeUid) {
        val uid = noticeUid
        val renter = if (uid.isNotBlank()) {
            OrderRepository.listenRenterOrders(
                uid,
                { if (auth.currentUser?.uid == uid) renterNotices = it },
                { if (auth.currentUser?.uid == uid) noticeError = it }
            )
        } else {
            null
        }
        val owner = if (uid.isNotBlank()) {
            OrderRepository.listenOwnerOrders(
                uid,
                { if (auth.currentUser?.uid == uid) ownerNotices = it },
                { if (auth.currentUser?.uid == uid) noticeError = it }
            )
        } else {
            null
        }
        onDispose {
            renter?.remove()
            owner?.remove()
        }
    }

    // Mỗi sự kiện đã lưu tạo một thông báo riêng, sắp xếp theo thời gian.
    val notices = (renterNotices + ownerNotices).distinctBy { it.id }
        .flatMap { order ->
            val history = order.noticeHistory.ifEmpty {
                mapOf(order.status to Timestamp(Date(order.createdAt.coerceAtLeast(0L))))
            }
            history.mapNotNull { (status, timestamp) ->
                val time = timestamp?.toDate()?.time ?: order.createdAt
                buildOrderNotice(order.copy(status = status), noticeUid, readIds, time)
            }
        }.sortedByDescending { it.createdAt }

    val scope = rememberCoroutineScope()
    val historyRepo = remember { SearchHistoryRepository(context) }

    // Kiểm tra phiên đăng nhập đã được lưu
    val start = remember {
        if (FirebaseAuth.getInstance().currentUser != null) {
            NavDestination.HOME
        } else {
            NavDestination.WELCOME
        }
    }

    // Xoá toàn bộ lịch sử màn hình rồi sang màn đích
    fun resetTo(route: String) {
        vm.resetFilters()
        vm.keyword = ""
        searchVersion++
        nav.navigate(route) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    // Hàm mở đúng tab đơn thuê từ hồ sơ
    fun openOrders(ownerTab: Boolean = false, onlyPending: Boolean = false) {
        initialOwnerTab = ownerTab
        pendingOnly = onlyPending
        nav.navigate(NavDestination.ORDERS) {
            popUpTo(NavDestination.HOME) { saveState = false }
            launchSingleTop = true
            restoreState = false
        }
    }

    Scaffold(
        containerColor = Bg,
        // Thanh trên dùng chung cho 5 màn hình chính
        topBar = {
            val route = entry?.destination?.route
            if (route in NavDestination.mainRoutes) {
                MainTopBar(
                    showNotification = route != NavDestination.POST,
                    hasUnreadNotifications = notices.any { it.unread },
                    onNotificationClick = {
                        nav.navigate("notifications")
                    },
                    showSettings = route == NavDestination.PROFILE,
                    onSettingsClick = { nav.navigate("settings") }
                )
            }
        },
        // Chỉ hiện thanh dưới ở khu vực chính
        bottomBar = {
            if (entry?.destination?.route in NavDestination.mainRoutes) {
                MainBottomBar(
                    nav,
                    onOrdersSelected = {
                        initialOwnerTab = false
                        pendingOnly = false
                    }
                )
            }
        }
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

            NavHost(nav, startDestination = "splash", modifier = Modifier.weight(1f)) {

                composable("splash") {
                    SplashScreen(durationMillis = 2000L) {
                        nav.navigate(start) {
                            popUpTo("splash") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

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
                    var creating by remember { mutableStateOf(false) }
                    RegisterScreen(
                        onBack = { nav.popBackStack() },
                        onCreate = { phone ->
                            if (!creating) {
                                creating = true
                                FirebaseAuth.getInstance()
                                    .createUserWithEmailAndPassword(SignupDraft.email, SignupDraft.password)
                                    .addOnCompleteListener { task ->
                                        val user = task.result?.user
                                        if (task.isSuccessful && user != null) {
                                            val profile = UserProfile(SignupDraft.name, SignupDraft.email, phone)
                                            UserRepository.saveProfile(user.uid, profile) { ok ->
                                                creating = false
                                                SignupDraft.password = ""
                                                if (!ok) {
                                                    Toast.makeText(
                                                        context,
                                                        "Chưa lưu được hồ sơ, kiểm tra mạng",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                                resetTo(NavDestination.HOME)
                                            }
                                        } else {
                                            creating = false
                                            val msg = if (task.exception is FirebaseAuthUserCollisionException) {
                                                "Email này đã được đăng ký"
                                            } else {
                                                "Không tạo được tài khoản: ${task.exception?.localizedMessage}"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    }
                            }
                        }
                    )
                }

                composable(NavDestination.FORGOT) {
                    ForgotPasswordScreen(onBack = { nav.popBackStack() })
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
                                    Toast.makeText(
                                        context,
                                        "Phiên xác thực hết hạn, thử lại",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    val cred = EmailAuthProvider.getCredential(SignupDraft.email, SignupDraft.password)
                                    user.linkWithCredential(cred).addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val profile = UserProfile(SignupDraft.name, SignupDraft.email, phone)
                                            UserRepository.saveProfile(user.uid, profile) { ok ->
                                                SignupDraft.password = ""
                                                if (!ok) {
                                                    Toast.makeText(
                                                        context,
                                                        "Chưa lưu được hồ sơ, kiểm tra mạng",
                                                        Toast.LENGTH_LONG
                                                    ).show()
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
                    fun openSearch(keyword: String, category: String) {
                        vm.resetFilters()
                        vm.keyword = keyword
                        vm.category = category
                        searchVersion++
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
                    key(searchVersion) {
                        SearchScreen(
                            vm = vm,
                            onOpenFilter = { nav.navigate("search_filter") },
                            onProductClick = openProduct
                        )
                    }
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
                    var posting by remember { mutableStateOf(false) }
                    PostListingScreen(
                        onSubmit = { draft ->
                            if (posting) return@PostListingScreen
                            val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                            if (uid.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Vui lòng đăng nhập để đăng bài",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@PostListingScreen
                            }

                            posting = true
                            val fields = draft.fields
                            val listing = RentalListing(
                                photos = draft.photos,
                                name = fields["name"].orEmpty(),
                                category = fields["category"].orEmpty(),
                                description = fields["description"].orEmpty(),
                                condition = fields["condition"].orEmpty(),
                                tested = draft.equipmentChecked,
                                accessories = fields["accessories"].orEmpty(),
                                dailyPrice = fields["dailyPrice"].orEmpty().filter(Char::isDigit),
                                deposit = fields["deposit"].orEmpty().filter(Char::isDigit),
                                area = fields["area"].orEmpty(),
                                meetingPoint = fields["meetingPoint"].orEmpty(),
                                deliveryMethod = fields["delivery"].orEmpty(),
                                availableFrom = fields["startDate"].orEmpty(),
                                availableUntil = fields["endDate"].orEmpty(),
                                pickupHours = fields["hours"].orEmpty(),
                                confirmed = draft.ownershipConfirmed
                            )

                            ListingRepository.create(
                                ownerId = uid,
                                l = listing,
                                imageUrl = draft.photos.firstOrNull()?.toString().orEmpty()
                            ) { ok ->
                                posting = false
                                if (ok) {
                                    Toast.makeText(
                                        context,
                                        "Đã đăng bài thành công",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    nav.navigate(NavDestination.HOME) {
                                        popUpTo(NavDestination.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Không thể đăng bài, vui lòng thử lại",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    )
                }

                composable("tv2_detail") {
                    bookingVm.selected?.let {
                        ProductDetailScreen(it, { nav.popBackStack() }, { nav.navigate("tv2_booking") })
                    }
                }

                // Gửi yêu cầu thuê lên Firebase, chưa thanh toán ngay
                composable("tv2_booking") {
                    bookingVm.selected?.let { product ->
                        BookingScreen(product, { nav.popBackStack() }) { start, end ->
                            val user = FirebaseAuth.getInstance().currentUser
                            if (user == null ||
                                product.ownerId.isBlank() ||
                                product.ownerId == user.uid ||
                                product.documentId.isBlank()
                            ) {
                                Toast.makeText(
                                    context,
                                    "Sản phẩm chưa có thông tin chủ đồ hợp lệ",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else if (bookingVm.submit(start, end)) {
                                ordersVm.createOrder(
                                    order = RentalOrder(
                                        productId = product.documentId,
                                        productName = product.name,
                                        productImage = product.image,
                                        location = product.location,
                                        renterId = user.uid,
                                        renterName = user.displayName ?: user.email.orEmpty(),
                                        ownerId = product.ownerId,
                                        ownerName = product.ownerName,
                                        startDate = start,
                                        endDate = end,
                                        dailyPrice = daily(product),
                                        deposit = deposit(product)
                                    ),
                                    onSuccess = { id ->
                                        nav.navigate("order_detail/${Uri.encode(id)}") {
                                            popUpTo(NavDestination.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                        if (ordersVm.errorMessage.isNotBlank()) {
                            LaunchedEffect(ordersVm.errorMessage) {
                                Toast.makeText(context, ordersVm.errorMessage, Toast.LENGTH_LONG).show()
                                ordersVm.clearError()
                            }
                        }
                    }
                }

                // Danh sách đơn thuê và cho thuê từ Firebase
                composable(NavDestination.ORDERS) {
                    OrdersScreen(
                        viewModel = ordersVm,
                        initialOwnerTab = initialOwnerTab,
                        pendingOnly = pendingOnly,
                        onOrderClick = { id ->
                            nav.navigate("order_detail/${Uri.encode(id)}")
                        },
                        onEditListing = {
                            nav.navigate("my_listings")
                        },
                        onHelp = {
                            nav.navigate("help")
                        }
                    )
                }

                // Chi tiết đơn và mở thanh toán sau khi chủ đồ duyệt
                composable("order_detail/{orderId}") { backStack ->
                    val id = backStack.arguments?.getString("orderId").orEmpty()
                    OrderDetailScreen(
                        orderId = id,
                        viewModel = ordersVm,
                        onBack = { nav.popBackStack() },
                        onPayment = { orderId ->
                            val order = ordersVm.selectedOrder
                            if (order != null && order.id == orderId &&
                                order.renterId == ordersVm.uid &&
                                order.status == OrderStatus.APPROVED.name
                            ) {
                                paymentOrder = order
                                nav.navigate("tv2_payment") { launchSingleTop = true }
                            }
                        }
                    )
                }

                // Dùng lại giao diện thanh toán V8 với dữ liệu đơn Firebase
                composable("tv2_payment") {
                    val order = paymentOrder
                    if (order != null && order.renterId == ordersVm.uid) {
                        val product = Product(
                            id = 0,
                            name = order.productName,
                            price = order.dailyPrice.toDouble(),
                            rating = 0.0,
                            category = "",
                            image = order.productImage,
                            pricePerDay = order.dailyPrice.toInt(),
                            location = order.location,
                            ownerId = order.ownerId,
                            ownerName = order.ownerName,
                            documentId = order.productId,
                            depositVnd = order.deposit
                        )
                        PaymentScreen(
                            draft = RentalDraft(
                                product = product,
                                start = order.startDate,
                                end = order.endDate,
                                id = order.id,
                                status = "AWAITING_PAYMENT",
                                fullPayment = order.fullPayment
                            ),
                            onBack = { nav.popBackStack() },
                            onPaid = { full ->
                                ordersVm.changeStatus(
                                    orderId = order.id,
                                    status = OrderStatus.PAYMENT_PENDING,
                                    fullPayment = full,
                                    onSuccess = {
                                        paymentOrder = null
                                        nav.popBackStack()
                                    }
                                )
                            }
                        )
                        if (ordersVm.errorMessage.isNotBlank()) {
                            LaunchedEffect(ordersVm.errorMessage) {
                                Toast.makeText(context, ordersVm.errorMessage, Toast.LENGTH_LONG).show()
                                ordersVm.clearError()
                            }
                        }
                    } else {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                    }
                }

                composable(NavDestination.PROFILE) {
                    ProfileScreen(
                        ordersVm = ordersVm,
                        onOpenRentOrders = { openOrders() },
                        onOpenLendOrders = { openOrders(ownerTab = true) },
                        onOpenPendingOrders = { openOrders(ownerTab = true, onlyPending = true) },
                        onOpenFavorites = { nav.navigate("favorites") },
                        onOpenMyListings = { nav.navigate("my_listings") },
                        onOpenNotifications = { nav.navigate("notifications") },
                        onHelp = { nav.navigate("help") },
                        onOpenWallet = {
                            Toast.makeText(
                                context,
                                "Ví chưa tích hợp; thanh toán chỉ mô phỏng",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onLogout = { resetTo(NavDestination.WELCOME) }
                    )
                }

                // Màn hình Cài đặt tài khoản toàn trang
                composable("settings") {
                    SettingsScreen(
                        onBack = { nav.popBackStack() },
                        onHelp = { nav.navigate("help") },
                        onLogout = { resetTo(NavDestination.WELCOME) }
                    )
                }

                // Mở danh sách bài đăng của tài khoản hiện tại
                composable("my_listings") {
                    MyListingsScreen(onBack = { nav.popBackStack() })
                }

                // Màn hình thông báo trạng thái đơn, lưu dấu đã đọc theo UID
                composable("notifications") {
                    if (noticeError.isNotBlank()) Text(noticeError)
                    NotificationScreen(
                        notices,
                        onBack = { nav.popBackStack() },
                        onRead = { id ->
                            if (noticeUid.isNotBlank()) {
                                FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(noticeUid)
                                    .update("readNoticeIds", FieldValue.arrayUnion(id))
                                    .addOnFailureListener {
                                        Toast.makeText(
                                            context,
                                            "Không lưu được dấu đã đọc",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }
                        },
                        onOpenOrder = { id -> nav.navigate("order_detail/${Uri.encode(id)}") }
                    )
                }

                // Màn hình trợ giúp dùng chung
                composable("help") {
                    HelpScreen(
                        onBack = { nav.popBackStack() },
                        onOrders = { openOrders() },
                        onProfile = { nav.navigate(NavDestination.PROFILE) { launchSingleTop = true } }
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

// Chuyển trạng thái đơn thành thông báo phù hợp với vai trò người nhận.
private fun buildOrderNotice(
    order: RentalOrder,
    uid: String,
    readIds: Set<String>,
    createdAt: Long
): RentalNotice? {
    if (uid.isBlank() || (uid != order.ownerId && uid != order.renterId)) return null
    val owner = uid == order.ownerId
    val title = when (order.status) {
        "PENDING" -> if (owner) "Bạn có yêu cầu thuê mới" else return null
        "APPROVED" -> if (!owner) "Đơn thuê đã được chấp nhận" else return null
        "REJECTED" -> if (!owner) "Đơn thuê đã bị từ chối" else return null
        "PAYMENT_PENDING" -> if (owner) "Người thuê báo đã thanh toán" else return null
        "UPCOMING" -> if (!owner) "Chủ đồ đã xác nhận thanh toán" else return null
        "RENTING" -> if (!owner) "Đồ thuê đã được giao" else return null
        "RETURNED" -> if (owner) "Người thuê báo đã trả đồ" else return null
        "COMPLETED" -> if (!owner) "Đơn thuê đã hoàn thành" else return null
        "CANCELLED" -> if (owner) "Đơn thuê đã bị hủy" else return null
        "DISPUTED" -> "Đơn thuê đang có tranh chấp"
        else -> return null
    }
    val id = "${order.id}_${order.status}"
    return RentalNotice(
        id = id,
        title = title,
        body = "${order.productName}: ${order.statusLabel()}",
        time = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN")).format(Date(createdAt)),
        today = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(createdAt)) ==
                SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()),
        unread = id !in readIds,
        orderId = order.id,
        createdAt = createdAt
    )
}