package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/** Represents the completion state of a roadmap phase. */
enum class TimelineStatus { Completed, Active, Future }

/**
 * A single node in a vertical roadmap timeline.
 *
 * @param title    Phase title.
 * @param subtitle Phase description.
 * @param status   Whether the phase is [TimelineStatus.Completed], [TimelineStatus.Active], or [TimelineStatus.Future].
 * @param progress Optional 0–1 progress value; shown as a [LinearProgressIndicator] when not null.
 * @param isFirst  When true, the connector line starts below the icon instead of at the top.
 * @param isLast   When true, the downward connector line is hidden.
 */
@Composable
fun TimelineNode(
    title: String,
    subtitle: String,
    status: TimelineStatus,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    isFirst: Boolean = false,
    isLast: Boolean = false,
) {
    val dimens = LocalDimens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        // Vertical connector + status icon
        Box(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .padding(top = if (isFirst) dimens.avatarSize else 0.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                )
            }
            val icon = when (status) {
                TimelineStatus.Completed -> Icons.Default.CheckCircle
                TimelineStatus.Active    -> Icons.Default.Circle
                TimelineStatus.Future    -> Icons.Outlined.Circle
            }
            val tint = when (status) {
                TimelineStatus.Completed,
                TimelineStatus.Active -> MaterialTheme.colorScheme.primary
                TimelineStatus.Future -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            }
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(dimens.iconLg),
                )
            }
        }

        // Card content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else dimens.space2Xl),
        ) {
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = if (status == TimelineStatus.Completed) Color.Transparent
                                  else Color(0x1A9D50BB),
            ) {
                Column(modifier = Modifier.padding(dimens.spaceLg)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(dimens.spaceXs))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (status == TimelineStatus.Completed) {
                        Spacer(modifier = Modifier.height(dimens.spaceSm))
                        Text(
                            text = "COMPLETED 100%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (progress != null) {
                        Spacer(modifier = Modifier.height(dimens.spaceMd))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}
