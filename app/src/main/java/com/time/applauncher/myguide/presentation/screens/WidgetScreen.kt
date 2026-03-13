package com.time.applauncher.myguide.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.time.applauncher.myguide.presentation.components.AppIconItem
import com.time.applauncher.myguide.presentation.components.GlassmorphicCard
import com.time.applauncher.myguide.ui.theme.LocalDimens

@Composable
fun WidgetScreen(modifier: Modifier = Modifier) {
    val dimens = LocalDimens.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(
            modifier = Modifier
                .padding(dimens.screenPadding)
                .padding(top = dimens.space2Xl + dimens.space2Xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.space2Xl),
        ) {
            VisionTrackWidget()
            AppGridRow(
                icons = listOf(
                    Triple(Icons.Default.Mail,    "Mail",     Color(0xFFE57373)),
                    Triple(Icons.Default.Phone,   "Phone",    Color(0xFF81C784)),
                    Triple(Icons.Default.Message, "Messages", Color(0xFF64B5F6)),
                    Triple(Icons.Default.MusicNote, "Music",  Color(0xFFBA68C8)),
                ),
            )
            AppGridRow(
                icons = listOf(
                    Triple(Icons.Default.Photo,         "Photos",   Color(0xFFFFD54F)),
                    Triple(Icons.Default.Settings,      "Settings", Color(0xFF9E9E9E)),
                    Triple(Icons.Default.DriveFileMove, "Drive",    Color(0xFF4FC3F7)),
                    Triple(Icons.Default.AutoAwesome,   "Vision",   MaterialTheme.colorScheme.primary),
                ),
            )
            Spacer(modifier = Modifier.weight(1f))
            DockBar()
        }
    }
}

@Composable
private fun VisionTrackWidget() {
    val dimens = LocalDimens.current
    GlassmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimens.progressRingSize * 3),
        backgroundColor = Color(0x33BB86FC),
    ) {
        Column(
            modifier = Modifier
                .padding(dimens.spaceLg)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconLg),
                )
                Spacer(modifier = Modifier.width(dimens.spaceSm))
                Column {
                    Text(
                        text = "VisionTrack",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Language Learning",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Daily progress
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "DAILY GOAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "85%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(dimens.spaceXs))
                LinearProgressIndicator(
                    progress = { 0.85f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                )
            }

            // Active mission
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ACTIVE MISSION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(text = "Move to Madrid", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(
                    onClick = {},
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(dimens.iconLg),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppGridRow(
    icons: List<Triple<androidx.compose.ui.graphics.vector.ImageVector, String, Color>>,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        icons.forEach { (icon, label, color) ->
            AppIconItem(icon = icon, label = label, color = color)
        }
    }
}

@Composable
private fun DockBar() {
    val dimens = LocalDimens.current
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = dimens.cardCornerRadius * 2,
        backgroundColor = Color(0x22FFFFFF),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spaceLg),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Icon(Icons.Default.Phone,         contentDescription = null, tint = Color.White, modifier = Modifier.size(dimens.iconLg))
            Icon(Icons.Default.Message,       contentDescription = null, tint = Color.White, modifier = Modifier.size(dimens.iconLg))
            Icon(Icons.Default.CameraAlt,     contentDescription = null, tint = Color.White, modifier = Modifier.size(dimens.iconLg))
            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(dimens.iconLg))
        }
    }
}
