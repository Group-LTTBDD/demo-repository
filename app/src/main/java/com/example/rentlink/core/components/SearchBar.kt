
package com.example.rentlink.core.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Tìm kiếm sản phẩm...",
    onFilterClick: (() -> Unit)? = null,
    onSearch: (String) -> Unit = {},
    showClearButton: Boolean = true,
    enabled: Boolean = true,
    searchIcon: ImageVector = Icons.Default.Search,
    filterIcon: ImageVector = Icons.Default.Tune,
    cornerRadius: Dp = 12.dp,
    containerColor: Color =
        MaterialTheme.colorScheme.surface,
    accentColor: Color =
        MaterialTheme.colorScheme.primary,
    borderColor: Color =
        MaterialTheme.colorScheme.outlineVariant
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        enabled = enabled,

        placeholder = {
            Text(placeholder)
        },

        leadingIcon = {
            Icon(
                imageVector = searchIcon,
                contentDescription = "Tìm kiếm",
                tint = accentColor
            )
        },

        trailingIcon = if (
            onFilterClick != null ||
            (showClearButton && value.isNotEmpty())
        ) {
            {
                Row {
                    if (
                        showClearButton &&
                        value.isNotEmpty()
                    ) {
                        IconButton(
                            onClick = {
                                onValueChange("")
                            },
                            enabled = enabled
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Xóa tìm kiếm"
                            )
                        }
                    }

                    if (onFilterClick != null) {
                        IconButton(
                            onClick = onFilterClick,
                            enabled = enabled
                        ) {
                            Icon(
                                imageVector = filterIcon,
                                contentDescription = "Bộ lọc",
                                tint = accentColor
                            )
                        }
                    }
                }
            }
        } else null,

        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),

        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch(value)
            }
        ),

        shape = RoundedCornerShape(cornerRadius),

        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedBorderColor = accentColor,
            unfocusedBorderColor = borderColor,
            cursorColor = accentColor
        )
    )
}
