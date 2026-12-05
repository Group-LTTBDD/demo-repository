package com.example.rentlink.feature.booking

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.rentlink.ProductImage as AsyncImage
import com.example.rentlink.feature.search.Product
import com.example.rentlink.feature.search.categoryName
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.ui.platform.LocalContext
import com.example.rentlink.local.FavoriteRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
// Hàm hiển thị màn hình chi tiết sản phẩm
@Composable
fun ProductDetailScreen(
    product: Product,
    onBack: () -> Unit,
    onBook: () -> Unit
) {

    // Yêu thích được lưu trong SQLite theo từng tài khoản
    val context = LocalContext.current
    val favRepo = remember { FavoriteRepository(context) }
    val favUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "guest" }
    val favScope = rememberCoroutineScope()
    var favorite by remember(product) { mutableStateOf(false) }
    LaunchedEffect(product) { favorite = favRepo.isFavorite(favUid, product) }

    RentPage(
        title = "Thông tin sản phẩm",
        onBack = onBack,

        // Nút chọn thời gian thuê cố định phía dưới
        footer = {
            RentButton(
                label = "Chọn thời gian thuê",
                enabled = product.available != false,
                onClick = onBook
            )
        }
    ) {

        // Ảnh sản phẩm
        AsyncImage(
            model = product.image,
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(RentLight),
            contentScale = ContentScale.Fit
        )
        // Tên sản phẩm và nút yêu thích (trái tim) bên phải
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = product.name,
                modifier = Modifier.weight(1f),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = RentDark
            )
            IconButton(
                onClick = {
                    favScope.launch { favorite = favRepo.toggle(favUid, product) }
                }
            ) {
                Icon(
                    imageVector = if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (favorite) "Bỏ yêu thích" else "Thêm vào yêu thích",
                    tint = if (favorite) Color.Red else RentDark,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        // Giá thuê theo ngày
        Text(
            text = money(daily(product)) + "/ngày",
            color = RentGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // Trạng thái sản phẩm
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            DetailTag(
                categoryName(product.category)
            )

            DetailTag(
                when (product.available) {
                    true -> "Còn trống"
                    false -> "Không khả dụng"
                    null -> "Chưa cập nhật lịch"
                }
            )
        }

        // Thông tin chủ sở hữu sản phẩm
        RentCard {

            RentHeading("Thông tin chủ đồ")

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Ảnh đại diện mặc định
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            RentLight,
                            RoundedCornerShape(50)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = product.ownerName
                            .firstOrNull()
                            ?.uppercaseChar()
                            ?.toString() ?: "?",
                        color = RentGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                // Thông tin người cho thuê
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = product.ownerName.ifBlank {
                            "Chưa có thông tin chủ đồ"
                        },
                        fontWeight = FontWeight.Bold,
                        color = RentDark
                    )

                    Text(
                        text = "Người cho thuê",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = product.location.ifBlank {
                            product.district.ifBlank {
                                "Chưa cập nhật địa điểm"
                            }
                        },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

            }
        }
        // Mô tả chi tiết sản phẩm
        RentHeading("Thông tin sản phẩm")

        Text(
            text = product.description.ifBlank {
                "Chưa có mô tả sản phẩm."
            },
            fontSize = 14.sp,
            color = RentDark,
            lineHeight = 21.sp
        )

        // Thông tin phụ kiện và tiền cọc
        RentCard {

            RentHeading("Phụ kiện đi kèm")

            Text(
                text = "Phụ kiện: thỏa thuận với chủ đồ.",
                fontSize = 13.sp
            )

            HorizontalDivider(
                color = Color(0xFFD9E4DE)
            )

            RentLine(
                label = if (product.depositVnd != null)
                    "Tiền cọc"
                else
                    "Tiền cọc tham khảo",

                value = money(deposit(product))
            )

            Text(
                text = "Tiền cọc được hoàn lại theo thỏa thuận.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        // Thời gian sản phẩm có thể cho thuê
        RentCard {

            RentHeading("Thời gian khả dụng")

            val from = product.availableFrom
            val until = product.availableUntil

            if (from != null && until != null) {

                Text(
                    "Từ: ${formatDetailDate(from)}"
                )

                Text(
                    "Đến: ${formatDetailDate(until)}"
                )

            } else {
                Text("Chưa cập nhật lịch khả dụng.", fontSize = 13.sp, color = Color.Gray)
            }

            Text(
                text = "Xem lịch và chọn ngày thuê",
                color = RentGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable(enabled = product.available != false, onClick = onBook)
            )
        }
        // Thông tin địa điểm giao nhận
        RentCard {
            RentHeading("Giao nhận")
            Text(text = product.location.ifBlank { product.district.ifBlank { "Chưa cập nhật địa điểm giao nhận." } }, fontSize = 14.sp)
            Text(text = "Gặp trực tiếp tại địa điểm đã thỏa thuận.", fontSize = 12.sp, color = Color.Gray)
        }

        // Lưu ý dành cho người thuê
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = RentLight,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RentHeading("Thuê đồ an toàn")
                Text(
                    text = "Giữ gìn sản phẩm và trả đồ đúng thời gian đã thỏa thuận.",
                    fontSize = 12.sp,
                    color = RentGreen
                )
            }
        }
    }
}

// Hàm hiển thị nhãn danh mục và trạng thái
@Composable
private fun DetailTag(label: String) {
    Surface(color = RentLight, shape = RoundedCornerShape(20.dp)) {
        Text(
            text = label,
            color = RentGreen,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

// Hàm chuyển thời gian sang định dạng ngày tháng
private fun formatDetailDate(value: Long): String { return SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")).format(value) }
// Hàm xem trước giao diện chi tiết sản phẩm
@Preview(showBackground = true, showSystemUi = true, widthDp = 393, heightDp = 852)

@Composable
private fun DetailPreview() { MaterialTheme { ProductDetailScreen(product = previewProduct, onBack = {}, onBook = {}) } }