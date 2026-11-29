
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

@Composable
fun InfoCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = 20.dp,
    containerColor: Color =
        MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color =
        MaterialTheme.colorScheme.onSecondaryContainer
) {
    Row(
        modifier = modifier
            .background(
                color = containerColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(contentPadding),

        verticalAlignment = Alignment.Top
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    color = contentColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))
            }

            Text(
                text = body,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
