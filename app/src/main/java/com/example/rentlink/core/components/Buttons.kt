
package com.example.rentlink.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 52.dp,
    cornerRadius: Dp = 12.dp,
    containerColor: Color =
        MaterialTheme.colorScheme.primary,
    contentColor: Color =
        MaterialTheme.colorScheme.onPrimary
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.heightIn(min = height),
            shape = RoundedCornerShape(cornerRadius),
            border = BorderStroke(
                1.dp,
                if (enabled) containerColor
                else MaterialTheme.colorScheme.outlineVariant
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = containerColor
            )
        ) {
            RentButtonContent(text, icon)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.heightIn(min = height),
            shape = RoundedCornerShape(cornerRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor
            )
        ) {
            RentButtonContent(text, icon)
        }
    }
}

@Composable
private fun RentButtonContent(
    text: String,
    icon: ImageVector?
) {
    if (icon != null) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge
    )
}
