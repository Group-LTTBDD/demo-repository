
package com.example.rentlink.core.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String = "",
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
    titleColor: Color =
        MaterialTheme.colorScheme.onSurface,
    actionColor: Color =
        MaterialTheme.colorScheme.primary,
    titleStyle: TextStyle =
        MaterialTheme.typography.titleMedium
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = titleStyle,
            fontWeight = FontWeight.SemiBold,
            color = titleColor
        )

        if (
            onAction != null &&
            (actionText.isNotBlank() || actionIcon != null)
        ) {
            TextButton(
                onClick = onAction,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = actionColor
                )
            ) {
                if (actionText.isNotBlank()) {
                    Text(actionText)
                }

                if (actionIcon != null) {
                    if (actionText.isNotBlank()) {
                        Spacer(Modifier.width(4.dp))
                    }

                    Icon(
                        imageVector = actionIcon,
                        contentDescription =
                            if (actionText.isBlank())
                                "Tùy chọn"
                            else null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
