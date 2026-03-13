package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A full-width button with a gradient background.
 *
 * @param text        Label shown when not loading.
 * @param onClick     Click handler.
 * @param gradient    Brush used for the background (and disabled overlay when [enabled] is false).
 * @param isLoading   When true, replaces the label with a [CircularProgressIndicator].
 * @param enabled     Controls whether the button responds to clicks.
 * @param shape       Overrides the default pill shape.
 * @param leadingIcon Optional composable drawn before the label.
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    gradient: Brush,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    shape: Shape? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    val dimens = LocalDimens.current
    val buttonShape = shape ?: MaterialTheme.shapes.extraLarge
    val backgroundBrush = if (enabled) gradient else Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        )
    )

    Box(
        modifier = modifier
            .height(dimens.buttonHeight)
            .background(brush = backgroundBrush, shape = buttonShape)
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxSize(),
            enabled = enabled && !isLoading,
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
            contentPadding = PaddingValues(horizontal = dimens.spaceLg),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
            ),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(dimens.iconMd),
                    strokeWidth = 2.dp,
                )
            } else {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(dimens.spaceSm))
                }
                Text(text = text, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
