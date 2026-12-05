package com.example.rentlink

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

// Hàm hiển thị ảnh sản phẩm từ Base64, URL hoặc URI
@Composable
fun ProductImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {

    // Kiểm tra ảnh Base64 được lưu trong Firestore
    if (model is String && model.startsWith("data:image")) {

        // Giải mã ảnh và ghi nhớ kết quả
        val bitmap = remember(model) {

            try {

                val bytes = Base64.decode(
                    model.substringAfter(","),
                    Base64.DEFAULT
                )

                BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size
                )?.asImageBitmap()

            } catch (e: Exception) {

                null
            }
        }

        // Hiển thị ảnh sau khi giải mã
        if (bitmap != null) {

            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )

        } else {

            Box(modifier = modifier)
        }

    } else {

        // Hiển thị ảnh URL hoặc URI thông thường bằng Coil
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

// Hàm xem trước thành phần ảnh sản phẩm
@Preview(showBackground = true)
@Composable
private fun ProductImagePreview() {

    MaterialTheme {

        ProductImage(
            model = android.R.drawable.ic_menu_camera,
            contentDescription = "Ảnh sản phẩm mẫu",
            modifier = Modifier.size(150.dp),
            contentScale = ContentScale.Fit
        )
    }
}