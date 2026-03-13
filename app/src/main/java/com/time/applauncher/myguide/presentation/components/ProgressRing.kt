package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A circular progress indicator with a centred percentage label and a text label below.
 *
 * @param label      Text shown below the ring (e.g. "Daily").
 * @param percentage Value 0–100 representing how full the ring is.
 * @param color      Ring fill colour; the track is automatically set to 20 % opacity of this colour.
 */
@Composable
fun ProgressRing(
    label: String,
    percentage: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalDimens.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(dimens.progressRingSize),
        ) {
            CircularProgressIndicator(
                progress = { percentage / 100f },
                color = color,
                strokeWidth = 6.dp,
                trackColor = color.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxSize(),
            )
            Text(
                text = "${percentage.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(modifier = Modifier.height(dimens.spaceSm))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
