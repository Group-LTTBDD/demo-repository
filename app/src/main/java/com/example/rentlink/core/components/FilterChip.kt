
package com.example.rentlink.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RentLinkFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    showCheck: Boolean = true,
    cornerRadius: Dp = 50.dp,
    selectedColor: Color =
        MaterialTheme.colorScheme.primary,
    selectedContentColor: Color =
        MaterialTheme.colorScheme.onPrimary,
    unselectedColor: Color =
        MaterialTheme.colorScheme.surface,
    unselectedContentColor: Color =
        MaterialTheme.colorScheme.onSurface,
    borderColor: Color =
        MaterialTheme.colorScheme.outlineVariant
) {
    val background =
        if (selected)
            selectedColor
        else
            unselectedColor

    val foreground =
        if (selected)
            selectedContentColor
        else
            unselectedContentColor

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(cornerRadius),

        color =
            if (enabled)
                background
            else
                MaterialTheme.colorScheme.surfaceVariant,

        contentColor =
            if (enabled)
                foreground
            else
                MaterialTheme.colorScheme.onSurface
                    .copy(alpha = 0.38f),

        border = BorderStroke(
            width = 1.dp,
            color =
                if (selected && enabled)
                    selectedColor
                else
                    borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),

            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayIcon =
                if (selected && showCheck)
                    Icons.Default.Check
                else
                    icon

            if (displayIcon != null) {
                Icon(
                    imageVector = displayIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(6.dp))
            }

            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
