package com.example.rentlink.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class BadgeType {
    SUCCESS,
    WARNING,
    INFO,
    ERROR,
    NEUTRAL
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier,
    type: BadgeType? = null,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    cornerRadius: Dp = 50.dp,
    horizontalPadding: Dp = 12.dp,
    verticalPadding: Dp = 6.dp
) {
    val badgeType = type ?: when (status) {

        "Còn trống",
        "Có sẵn",
        "Đã xác nhận",
        "Hoàn thành" -> BadgeType.SUCCESS

        "Chờ xác nhận",
        "Đang chờ" -> BadgeType.WARNING

        "Đang thuê",
        "Đang xử lý" -> BadgeType.INFO

        "Đã hủy",
        "Từ chối",
        "Hết hàng",
        "Không khả dụng" -> BadgeType.ERROR

        else -> BadgeType.NEUTRAL
    }

    val (defaultBackground, defaultContent) =
        when (badgeType) {

            BadgeType.SUCCESS ->
                Color(0xFFE4F1EA) to Color(0xFF26796A)

            BadgeType.WARNING ->
                Color(0xFFFFF1D6) to Color(0xFF946200)

            BadgeType.INFO ->
                Color(0xFFE3EDF9) to Color(0xFF245DA8)

            BadgeType.ERROR ->
                MaterialTheme.colorScheme.errorContainer to
                        MaterialTheme.colorScheme.onErrorContainer

            BadgeType.NEUTRAL ->
                MaterialTheme.colorScheme.surfaceVariant to
                        MaterialTheme.colorScheme.onSurfaceVariant
        }

    val background = containerColor ?: defaultBackground
    val foreground = contentColor ?: defaultContent

    Row(
        modifier = modifier
            .background(
                color = background,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(
                horizontal = horizontalPadding,
                vertical = verticalPadding
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier.size(14.dp)
            )

            Spacer(Modifier.width(4.dp))
        }

        Text(
            text = status,
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
    }
}