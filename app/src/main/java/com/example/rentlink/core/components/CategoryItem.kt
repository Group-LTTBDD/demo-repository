
package com.example.rentlink.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CategoryItem(
    name: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    showLabel: Boolean = true,
    itemWidth: Dp = 80.dp,
    boxSize: Dp = 56.dp,
    iconSize: Dp = 26.dp,
    cornerRadius: Dp = 16.dp,
    containerColor: Color =
        MaterialTheme.colorScheme.secondaryContainer,
    iconColor: Color =
        MaterialTheme.colorScheme.onSecondaryContainer,
    selectedColor: Color =
        MaterialTheme.colorScheme.primary,
    selectedIconColor: Color =
        MaterialTheme.colorScheme.onPrimary
) {
    Column(
        modifier = modifier
            .width(itemWidth)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(vertical = 4.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .background(
                    color =
                        if (selected)
                            selectedColor
                        else
                            containerColor,
                    shape = RoundedCornerShape(cornerRadius)
                ),

            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                modifier = Modifier.size(iconSize),

                tint =
                    if (selected)
                        selectedIconColor
                    else
                        iconColor
            )
        }

        if (showLabel) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,

                color =
                    if (selected)
                        selectedColor
                    else
                        MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
