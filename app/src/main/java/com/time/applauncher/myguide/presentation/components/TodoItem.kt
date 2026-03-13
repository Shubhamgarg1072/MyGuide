package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A single to-do row displayed inside a [GlassmorphicCard].
 *
 * @param text   The task description.
 * @param isDone Whether the task is completed (shows a filled check vs an empty circle).
 */
@Composable
fun TodoItem(
    text: String,
    isDone: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalDimens.current
    GlassmorphicCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (isDone) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(dimens.iconLg),
            )
            Spacer(modifier = Modifier.width(dimens.spaceLg))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
