package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A frosted-glass style card.
 *
 * @param cornerRadius    Corner radius; defaults to [LocalDimens.cardCornerRadius] when null,
 *                        so it adapts to the current screen size automatically.
 * @param backgroundColor Background fill (use a low-alpha colour for the glass effect).
 * @param borderGradient  Gradient applied to the 1 dp border.
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    backgroundColor: Color = Color(0x229D50BB),
    borderGradient: Brush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.2f),
            Color.White.copy(alpha = 0.05f),
        )
    ),
    content: @Composable BoxScope.() -> Unit,
) {
    val radius = cornerRadius ?: LocalDimens.current.cardCornerRadius
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.dp, brush = borderGradient, shape = shape),
    ) {
        content()
    }
}
