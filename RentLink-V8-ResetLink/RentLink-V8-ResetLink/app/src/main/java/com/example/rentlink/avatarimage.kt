package com.example.rentlink

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

// Hiển thị ảnh đại diện: tự giải mã nếu là chuỗi Base64, còn lại (Uri, link http) dùng Coil
@Composable
fun AvatarImage(model: Any?, contentDescription: String?, modifier: Modifier = Modifier) {
    if (model is String && model.startsWith("data:image")) {
        val bitmap = remember(model) {
            try {
                val bytes = Base64.decode(model.substringAfter(","), Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        } else {
            Box(modifier)
        }
    } else {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}