package com.samtv.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface

/**
 * TV: focusable tv-material Surface.
 * Phone: regular touch clickable — TV Surface often ignores touch.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AdaptiveClickable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusedContainerColor: Color = MaterialTheme.colorScheme.secondary,
    focusedScale: Float = 1.05f,
    content: @Composable () -> Unit,
) {
    val layout = rememberDeviceLayout()
    if (layout.isTelevision) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            colors = ClickableSurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = focusedContainerColor,
                pressedContainerColor = focusedContainerColor.copy(alpha = 0.85f),
            ),
            scale = ClickableSurfaceDefaults.scale(focusedScale = focusedScale),
        ) {
            content()
        }
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick),
        ) {
            content()
        }
    }
}
