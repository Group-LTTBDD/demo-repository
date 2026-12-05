package com.example.rentlink.feature.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentlink.ProductImage as AsyncImage
import com.example.rentlink.feature.post.ListingRepository
import com.example.rentlink.feature.post.RentalListing
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val OrderGreen = Color(0xFF247568)
private val OrderBackground = Color(0xFFF4F7F4)
private val OrderDark = Color(0xFF203D37)
private val OrderLight = Color(0xFFE1F0E9)

// Hàm kết nối màn hình đơn thuê với ViewModel
@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel,
    onOrderClick: (String) -> Unit,
    onEditListing: () -> Unit = {},
    onHelp: () -> Unit = {},
    initialOwnerTab: Boolean = false,
    pendingOnly: Boolean = false
) {
    // Theo dõi dữ liệu Firebase
    DisposableEffect(viewModel) {
        viewModel.loadOrders()

        onDispose {
            viewModel.stopListening()
        }
    }

    val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    var listings by remember(uid) { mutableStateOf<List<Pair<String, RentalListing>>>(emptyList()) }
    var listingLoading by remember(uid) { mutableStateOf(uid.isNotBlank()) }
    var listingError by remember(uid) { mutableStateOf("") }
    var retry by remember(uid) { mutableIntStateOf(0) }

    // Theo dõi bài đăng riêng biệt với danh sách đơn thuê
    DisposableEffect(uid, retry) {
        listingLoading = uid.isNotBlank()
        listingError = ""
        val listener = if (uid.isNotBlank()) {
            ListingRepository.listenMine(
                uid = uid,
                onResult = {
                    listings = it
                    listingLoading = false
                    listingError = ""
                },
                onError = {
                    listingError = it
                    listingLoading = false
                }
            )
        } else {
            null
        }
        onDispose { listener?.remove() }
    }

    OrdersContent(
        listings = listings,
        listingLoading = listingLoading,
        listingError = listingError,
        onRetryListings = { retry++ },
        renterOrders = viewModel.renterOrders,
        ownerOrders = viewModel.ownerOrders,
        loading = viewModel.loading,
        error = viewModel.errorMessage,
        initialOwnerTab = initialOwnerTab,
        pendingOnly = pendingOnly,
        onOrderClick = onOrderClick,
        onEditListing = onEditListing,
        onHelp = onHelp,
        onRetry = {
            viewModel.loadOrders()
        }
    )
}

// Hàm hiển thị giao diện quản lý đơn thuê
@Composable
private fun OrdersContent(
    renterOrders: List<RentalOrder>,
    ownerOrders: List<RentalOrder>,
    loading: Boolean,
    error: String,
    initialOwnerTab: Boolean,
    pendingOnly: Boolean,
    onOrderClick: (String) -> Unit,
    onEditListing: () -> Unit,
    onHelp: () -> Unit,
    onRetry: () -> Unit,
    listings: List<Pair<String, RentalListing>> = emptyList(),
    listingLoading: Boolean = false,
    listingError: String = "",
    onRetryListings: () -> Unit = {}
) {
    // Trạng thái tab Thuê và Cho thuê
    var ownerTab by rememberSaveable(
        initialOwnerTab,
        pendingOnly
    ) {
        mutableStateOf(initialOwnerTab)
    }

    // Trạng thái bộ lọc đơn chờ xác nhận
    var filterPending by rememberSaveable(pendingOnly) {
        mutableStateOf(pendingOnly)
    }

    // Lọc danh sách theo tab hiện tại
    val currentOrders = if (ownerTab) {
        if (filterPending) {
            ownerOrders.filter {
                it.status == OrderStatus.PENDING.name
            }
        } else {
            ownerOrders
        }
    } else {
        renterOrders
    }

    val pendingCount = ownerOrders.count {
        it.status == OrderStatus.PENDING.name
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OrderBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Đơn thuê",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = OrderDark
            )

            Text(
                "Theo dõi đơn thuê và yêu cầu cho thuê.",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        item {
            OrderTabs(
                ownerTab = ownerTab,
                onChange = {
                    ownerTab = it
                    filterPending = false
                }
            )
        }

        // Các chức năng của người cho thuê
        if (ownerTab) {
            item {
                Text(
                    "Sản phẩm của bạn (${listings.size})",
                    fontWeight = FontWeight.Bold,
                    color = OrderDark,
                    fontSize = 17.sp
                )
            }
            if (listingLoading) {
                item { CircularProgressIndicator(color = OrderGreen) }
            }
            if (listingError.isNotBlank()) {
                item {
                    Text(listingError, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onRetryListings) { Text("Thử lại") }
                }
            }
            if (!listingLoading && listingError.isBlank() && listings.isEmpty()) {
                item {
                    Text("Bạn chưa có bài đăng nào", color = Color.Gray)
                }
            }
            items(listings, key = { "listing_${it.first}" }) { (_, listing) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(listing.name, fontWeight = FontWeight.Bold, color = OrderDark)
                        Text(
                            listing.category + " · " + listing.area,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Text(
                            formatOrderMoney(listing.dailyPrice.toLongOrNull() ?: 0L) + "/ngày",
                            color = OrderGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Text(
                    "Yêu cầu thuê sản phẩm của bạn",
                    fontWeight = FontWeight.Bold,
                    color = OrderDark,
                    fontSize = 17.sp
                )
            }

            item {
                OutlinedButton(
                    onClick = onEditListing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Chỉnh sửa bài đăng",
                        color = OrderGreen
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            filterPending = !filterPending
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = OrderLight
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        Modifier.padding(14.dp)
                    ) {
                        Text(
                            "$pendingCount đơn chờ xác nhận",
                            color = OrderGreen,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            if (filterPending) {
                                "Nhấn để xem tất cả đơn"
                            } else {
                                "Nhấn để lọc đơn chờ xác nhận"
                            },
                            fontSize = 12.sp,
                            color = OrderGreen
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    "Đơn thuê của bạn",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrderDark
                )
            }
        }

        // Hiển thị trạng thái tải dữ liệu
        if (loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = OrderGreen
                    )
                }
            }
        }

        // Hiển thị lỗi khi không tải được dữ liệu
        if (error.isNotBlank()) {
            item {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error
                )

                OutlinedButton(
                    onClick = onRetry
                ) {
                    Text("Thử lại")
                }
            }
        }

        // Hiển thị danh sách đơn thuê
        items(
            items = currentOrders,
            key = { "order_${it.id}" }
        ) { order ->
            RentalOrderCard(
                order = order,
                isOwner = ownerTab,
                onClick = {
                    onOrderClick(order.id)
                }
            )
        }

        // Hiển thị khi chưa có đơn thuê
        if (
            currentOrders.isEmpty() &&
            !loading &&
            error.isBlank()
        ) {
            item {
                EmptyOrders(
                    isOwner = ownerTab,
                    pendingOnly = ownerTab && filterPending
                )
            }
        }

        item {
            TextButton(
                onClick = onHelp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Cần trợ giúp?",
                    color = OrderGreen
                )
            }
        }
    }
}

// Hàm hiển thị hai tab Thuê và Cho thuê
@Composable
private fun OrderTabs(
    ownerTab: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                OrderLight,
                RoundedCornerShape(12.dp)
            )
            .padding(4.dp)
    ) {
        listOf(false, true).forEach { isOwner ->
            val selected = ownerTab == isOwner

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (selected) {
                            OrderGreen
                        } else {
                            Color.Transparent
                        },
                        RoundedCornerShape(9.dp)
                    )
                    .clickable {
                        onChange(isOwner)
                    }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isOwner) {
                        "Cho thuê"
                    } else {
                        "Thuê"
                    },
                    color = if (selected) {
                        Color.White
                    } else {
                        OrderGreen
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Hàm hiển thị thông tin một đơn thuê
@Composable
private fun RentalOrderCard(
    order: RentalOrder,
    isOwner: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Trạng thái đơn thuê
            Text(
                order.statusLabel(),
                color = OrderGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = order.productImage,
                    contentDescription = order.productName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .background(
                            OrderLight,
                            RoundedCornerShape(8.dp)
                        )
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        order.productName,
                        fontWeight = FontWeight.Bold,
                        color = OrderDark
                    )

                    Text(
                        order.location.ifBlank {
                            "Chưa cập nhật địa điểm"
                        },
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    Text(
                        if (isOwner) {
                            "Người thuê: ${order.renterName}"
                        } else {
                            "Chủ đồ: ${order.ownerName}"
                        },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = "Xem chi tiết",
                    tint = OrderGreen
                )
            }

            HorizontalDivider()

            Text(
                "${formatOrderDate(order.startDate)} - " +
                        formatOrderDate(order.endDate),
                color = Color.Gray,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Tổng tiền",
                    color = OrderDark
                )

                Text(
                    formatOrderMoney(order.totalAmount()),
                    color = OrderGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Hàm hiển thị giao diện khi không có đơn
@Composable
private fun EmptyOrders(
    isOwner: Boolean,
    pendingOnly: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Outlined.DateRange,
                contentDescription = null,
                tint = OrderGreen,
                modifier = Modifier.size(46.dp)
            )

            Text(
                when {
                    pendingOnly ->
                        "Không có đơn chờ xác nhận"

                    isOwner ->
                        "Chưa có yêu cầu cho thuê"

                    else ->
                        "Bạn chưa có đơn thuê nào"
                },
                fontWeight = FontWeight.Bold,
                color = OrderDark
            )
        }
    }
}

// Hàm định dạng ngày thuê
private fun formatOrderDate(value: Long): String {
    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale("vi", "VN")
    ).format(Date(value))
}

// Hàm xem trước giao diện đơn thuê
@Preview(
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun OrdersPreview() {
    MaterialTheme {
        OrdersContent(
            renterOrders = listOf(
                RentalOrder(
                    id = "ORDER01",
                    productName = "Fujifilm X-T5",
                    ownerName = "Người cho thuê",
                    location = "TP. Hồ Chí Minh",
                    dailyPrice = 200_000L,
                    deposit = 500_000L,
                    startDate = System.currentTimeMillis(),
                    endDate = System.currentTimeMillis() +
                            86_400_000L * 2,
                    status = OrderStatus.PENDING.name
                )
            ),
            ownerOrders = emptyList(),
            loading = false,
            error = "",
            initialOwnerTab = true,
            listings = listOf(
                "preview" to RentalListing(
                    name = "Fujifilm X-T5",
                    dailyPrice = "200000",
                    area = "TP. Hồ Chí Minh"
                )
            ),
            pendingOnly = false,
            onOrderClick = {},
            onEditListing = {},
            onHelp = {},
            onRetry = {}
        )
    }
}