package com.example.rentlink.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ProductCard(
    name: String,
    price: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    location: String = "",
    image: Painter? = null,
    status: String = "",
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null,
    horizontal: Boolean = false,
    showLocation: Boolean = true,
    enabled: Boolean = true,
    imageHeight: Dp = 160.dp,
    imageWidth: Dp = 120.dp,
    cornerRadius: Dp = 16.dp,
    contentPadding: Dp = 12.dp,
    elevation: Dp = 1.dp,
    containerColor: Color =
        MaterialTheme.colorScheme.surface,
    accentColor: Color =
        MaterialTheme.colorScheme.primary,
    contentColor: Color =
        MaterialTheme.colorScheme.onSurface,
    imageContent: (@Composable () -> Unit)? = null,
    rating: Double? = null,
    reviewCount: Int? = null,
    distance: String = "",
    showRating: Boolean = true,
    showDistance: Boolean = true
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation
        )
    ) {
        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProductImage(
                    name = name,
                    image = image,
                    modifier = Modifier
                        .width(imageWidth)
                        .height(imageHeight)
                        .clip(RoundedCornerShape(12.dp)),
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    imageContent = imageContent
                )

                Spacer(Modifier.width(12.dp))

                ProductInformation(
                    name = name,
                    price = price,
                    location = location,
                    status = status,
                    rating = rating,
                    reviewCount = reviewCount,
                    distance = distance,
                    showLocation = showLocation,
                    showRating = showRating,
                    showDistance = showDistance,
                    accentColor = accentColor,
                    contentColor = contentColor,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column {
                ProductImage(
                    name = name,
                    image = image,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight),
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    imageContent = imageContent
                )

                ProductInformation(
                    name = name,
                    price = price,
                    location = location,
                    status = status,
                    rating = rating,
                    reviewCount = reviewCount,
                    distance = distance,
                    showLocation = showLocation,
                    showRating = showRating,
                    showDistance = showDistance,
                    accentColor = accentColor,
                    contentColor = contentColor,
                    modifier = Modifier.padding(contentPadding)
                )
            }
        }
    }
}

@Composable
private fun ProductImage(
    name: String,
    image: Painter?,
    modifier: Modifier,
    isFavorite: Boolean,
    onFavoriteClick: (() -> Unit)?,
    imageContent: (@Composable () -> Unit)?
) {
    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant
        ),
        contentAlignment = Alignment.Center
    ) {
        when {
            imageContent != null -> {
                imageContent()
            }

            image != null -> {
                Image(
                    painter = image,
                    contentDescription = name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            else -> {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Ảnh sản phẩm",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (onFavoriteClick != null) {
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface
                            .copy(alpha = 0.9f),
                        shape = RoundedCornerShape(50)
                    )
            ) {
                Icon(
                    imageVector = if (isFavorite)
                        Icons.Default.Favorite
                    else
                        Icons.Default.FavoriteBorder,

                    contentDescription = if (isFavorite)
                        "Bỏ yêu thích"
                    else
                        "Thêm yêu thích",

                    tint = if (isFavorite)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ProductInformation(
    name: String,
    price: String,
    location: String,
    status: String,
    rating: Double?,
    reviewCount: Int?,
    distance: String,
    showLocation: Boolean,
    showRating: Boolean,
    showDistance: Boolean,
    accentColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = price,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )

        if (showRating && rating != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Đánh giá",
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = rating.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor,
                    fontWeight = FontWeight.Medium
                )

                if (reviewCount != null) {
                    Text(
                        text = " ($reviewCount đánh giá)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (showLocation && location.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (showDistance && distance.isNotBlank()) {
            Text(
                text = "Cách bạn $distance",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (status.isNotBlank()) {
            StatusBadge(status = status)
        }
    }
}