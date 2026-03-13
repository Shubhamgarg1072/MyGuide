package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A circular avatar that displays the first letter of [name].
 *
 * @param name            Used to derive the initial shown inside the circle.
 * @param size            Explicit diameter; falls back to [LocalDimens.avatarSize] when null.
 * @param backgroundColor Fill colour of the circle.
 */
@Composable
fun UserAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.secondary,
) {
    val dimens = LocalDimens.current
    val actualSize = size ?: dimens.avatarSize
    Box(
        modifier = modifier
            .size(actualSize)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.first().uppercaseChar().toString(),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}
