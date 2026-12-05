package com.example.rentlink.feature.post

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val MAX_PHOTOS = 10

private val PostBackground = Color(0xFFF6F8F5)
private val PostInk = Color(0xFF203B36)
private val PostMuted = Color(0xFF63756D)
private val PostGreen = Color(0xFF26786A)
private val PostBorder = Color(0xFFDDE6E0)
private val PostSoftGreen = Color(0xFFE5F1EB)
private val PostErrorRed = Color(0xFFB93829)

data class NewRentalListing(
    val photos: List<Uri>,
    val fields: Map<String, String>,
    val equipmentChecked: Boolean,
    val ownershipConfirmed: Boolean
)

private data class RentalField(
    val key: String,
    val label: String,
    val placeholder: String = "",
    val initial: String = "",
    val multiline: Boolean = false,
    val required: Boolean = label.trimEnd().endsWith("*")
)

private val PostDetails = listOf(
    RentalField(
        key = "name",
        label = "Tên đồ *",
        placeholder = "Ví dụ: Máy ảnh Sony, xe đạp, lều cắm trại..."
    ),
    RentalField(
        key = "category",
        label = "Danh mục *",
        placeholder = "Ví dụ: Thiết bị điện tử, thể thao, du lịch..."
    ),
    RentalField(
        key = "description",
        label = "Mô tả *",
        placeholder = "Mô tả chi tiết món đồ, cách sử dụng và lưu ý khi thuê...",
        multiline = true
    ),
    RentalField(
        key = "condition",
        label = "Tình trạng *",
        placeholder = "Ví dụ: Mới 95%, hoạt động tốt, đã kiểm tra..."
    )
)

private val PostRentalTerms = listOf(
    RentalField(
        key = "accessories",
        label = "Phụ kiện đi kèm *",
        placeholder = "Liệt kê phụ kiện giao kèm (nếu có)...",
        multiline = true
    ),
    RentalField(
        key = "dailyPrice",
        label = "Giá thuê mỗi ngày *",
        placeholder = "Ví dụ: 100.000 ₫/ngày"
    ),
    RentalField(
        key = "deposit",
        label = "Tiền cọc hoàn lại *",
        placeholder = "Ví dụ: 500.000 ₫"
    ),
    RentalField(
        key = "area",
        label = "Khu vực giao nhận *",
        placeholder = "Ví dụ: Quận 1, TP.HCM"
    ),
    RentalField(
        key = "meetingPoint",
        label = "Điểm hẹn",
        placeholder = "Nhập địa điểm giao nhận cụ thể (không bắt buộc)"
    ),
    RentalField(
        key = "delivery",
        label = "Phương thức giao nhận *",
        placeholder = "Ví dụ: Gặp trực tiếp hoặc giao tận nơi"
    )
)

private val PostAvailability = listOf(
    RentalField(
        key = "startDate",
        label = "Từ ngày *",
        placeholder = "DD/MM/YYYY"
    ),
    RentalField(
        key = "endDate",
        label = "Đến ngày *",
        placeholder = "DD/MM/YYYY"
    ),
    RentalField(
        key = "hours",
        label = "Giờ nhận/trả *",
        placeholder = "Ví dụ: 08:00–20:00"
    )
)

@Composable
fun PostListingScreen(
    modifier: Modifier = Modifier,
    onSubmit: (NewRentalListing) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedPhotos by rememberSaveable { mutableStateOf<List<Uri>>(emptyList()) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val openPhotoPicker = rememberPhotoPickerLauncher(
        maxItems = MAX_PHOTOS,
        currentCount = selectedPhotos.size
    ) { newUris ->
        selectedPhotos = (selectedPhotos + newUris).distinct().take(MAX_PHOTOS)
    }

    val openCamera = rememberCameraWithPermissionLauncher(
        onPhotoCaptured = { capturedUri ->
            if (selectedPhotos.size < MAX_PHOTOS) {
                selectedPhotos = (selectedPhotos + capturedUri).distinct()
            }
        },
        onPermissionDenied = {
            showPermissionDialog = true
        }
    )

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Cần cấp quyền truy cập") },
            text = {
                Text(
                    "Để chụp ảnh sản phẩm hoặc hỗ trợ vị trí giao nhận, vui lòng cấp " +
                            "quyền trong Cài đặt ứng dụng (bạn có thể chọn \"Trong khi dùng " +
                            "ứng dụng\" hoặc \"Luôn cho phép\" tùy quyền)."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        openAppSettings(context)
                    }
                ) {
                    Text("Mở Cài đặt")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    var equipmentChecked by rememberSaveable { mutableStateOf(false) }
    var ownershipConfirmed by rememberSaveable { mutableStateOf(false) }
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    val fields = remember { PostDetails + PostRentalTerms + PostAvailability }
    val values = remember(fields) { mutableStateMapOf<String, String>() }
    fields.forEach { field ->
        val savedValue = rememberSaveable(field.key) { field.initial }
        if (!values.containsKey(field.key)) {
            values[field.key] = savedValue
        }
    }

    val requiredFields = remember(fields) { fields.filter { it.required } }
    val allRequiredFilled = requiredFields.all { field ->
        values[field.key]?.trim()?.isNotEmpty() == true
    }
    val canSubmit = ownershipConfirmed && allRequiredFilled

    val handleSaveOrSubmit = {
        submitAttempted = true
        if (canSubmit) {
            onSubmit(
                NewRentalListing(
                    photos = selectedPhotos,
                    fields = values.toMap(),
                    equipmentChecked = equipmentChecked,
                    ownershipConfirmed = ownershipConfirmed
                )
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PostBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Đăng bài chia sẻ của bạn",
                    color = PostInk,
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = handleSaveOrSubmit,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PostGreen,
                        contentColor = Color.White,
                        disabledContainerColor = PostGreen.copy(alpha = 0.4f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    )
                ) {
                    Text(
                        text = "Lưu",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Đồ tốt xứng đáng được dùng nhiều hơn.",
                color = PostMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Image(
                painter = rememberPhotoPainter(uri = selectedPhotos.firstOrNull()),
                contentDescription = "Ảnh bìa sản phẩm",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            if (selectedPhotos.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ảnh đã chọn (${selectedPhotos.size}/$MAX_PHOTOS) · Chạm ảnh để đặt làm ảnh bìa",
                        color = PostMuted,
                        fontSize = 12.sp
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(selectedPhotos, key = { _, uri -> uri.toString() }) { index, uri ->
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (index == 0) 2.dp else 1.dp,
                                        color = if (index == 0) PostGreen else PostBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (index > 0) {
                                            val mutable = selectedPhotos.toMutableList()
                                            val chosen = mutable.removeAt(index)
                                            mutable.add(0, chosen)
                                            selectedPhotos = mutable
                                        }
                                    }
                            ) {
                                Image(
                                    painter = rememberPhotoPainter(uri = uri),
                                    contentDescription = "Ảnh ${index + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (index == 0) {
                                    Text(
                                        text = "Bìa",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(4.dp)
                                            .background(PostGreen, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable {
                                            selectedPhotos = selectedPhotos.filterNot { it == uri }
                                        }
                                ) {
                                    Text("×", color = Color.White, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = openPhotoPicker,
                    enabled = selectedPhotos.size < MAX_PHOTOS,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PostBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = PostGreen
                    )
                ) {
                    Text("＋", fontSize = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Text("Thư viện", fontSize = 14.sp)
                }

                OutlinedButton(
                    onClick = openCamera,
                    enabled = selectedPhotos.size < MAX_PHOTOS,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PostBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = PostGreen
                    )
                ) {
                    Text("Chụp ảnh", fontSize = 14.sp)
                }
            }

            Text(
                text = "Chụp rõ toàn bộ đồ, tình trạng thực tế và phụ kiện. " +
                        "Ảnh đầu là ảnh bìa.",
                color = PostMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            PostDetails.forEach { field ->
                val text = values[field.key].orEmpty()
                PostRentalInput(
                    field = field,
                    value = text,
                    isError = submitAttempted && field.required && text.trim().isEmpty(),
                    onValueChange = { values[field.key] = it }
                )
            }

            PostRentalTerms.forEach { field ->
                val text = values[field.key].orEmpty()
                PostRentalInput(
                    field = field,
                    value = text,
                    isError = submitAttempted && field.required && text.trim().isEmpty(),
                    onValueChange = { values[field.key] = it }
                )
            }

            Text(
                text = "Lịch có thể thuê *",
                color = PostInk,
                fontSize = 18.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.SemiBold
            )

            PostAvailability.forEach { field ->
                val text = values[field.key].orEmpty()
                PostRentalInput(
                    field = field,
                    value = text,
                    isError = submitAttempted && field.required && text.trim().isEmpty(),
                    onValueChange = { values[field.key] = it }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PostSoftGreen, RoundedCornerShape(10.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Bạn là người cho thuê",
                    color = PostGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Bạn tự xác nhận thông tin là chính xác.",
                    color = PostGreen,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }

            PostConfirmation(
                checked = ownershipConfirmed,
                onCheckedChange = { ownershipConfirmed = it },
                text = "Tôi xác nhận thông tin đúng thực tế và có quyền " +
                        "cho thuê món đồ này.",
                textColor = PostMuted
            )

            if (submitAttempted && !canSubmit) {
                Text(
                    text = "Vui lòng nhập đầy đủ các trường bắt buộc (*) và tick xác nhận quyền cho thuê.",
                    color = PostErrorRed,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun PostRentalInput(
    field: RentalField,
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            text = field.label,
            color = if (isError) PostErrorRed else PostInk,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = !field.multiline,
            textStyle = TextStyle(
                color = PostInk,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isError) PostErrorRed else PostBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = if (field.multiline) 96.dp else 49.dp
                            )
                            .padding(13.dp),
                        contentAlignment = if (field.multiline) {
                            Alignment.TopStart
                        } else {
                            Alignment.CenterStart
                        }
                    ) {
                        if (value.isEmpty() && field.placeholder.isNotEmpty()) {
                            Text(
                                text = field.placeholder,
                                color = PostMuted.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }
                        innerTextField()
                    }
                }
            }
        )

        if (isError) {
            Text(
                text = "Không được để trống trường này.",
                color = PostErrorRed,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun PostConfirmation(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    textColor: Color = PostInk
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(24.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = PostGreen,
                uncheckedColor = PostGreen
            )
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}