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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.time.applauncher.myguide.presentation.components.GlassmorphicCard
import com.time.applauncher.myguide.presentation.components.ProgressRing
import com.time.applauncher.myguide.presentation.components.SectionHeader
import com.time.applauncher.myguide.ui.theme.LocalDimens

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onCaptureMilestone: () -> Unit = {}) {
    val dimens = LocalDimens.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
    ) {
        item { HomeHeader() }
        item { ActiveMissionCard() }
        item { GoalsOverview() }
        item { DailyProofCard(onCapture = onCaptureMilestone) }
        item { ScheduleSection() }
    }
}

@Composable
private fun HomeHeader() {
    val dimens = LocalDimens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "VisionTrack",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "🔥 12 Day Streak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(dimens.iconLg),
            )
        }
    }
}

@Composable
private fun ActiveMissionCard() {
    val dimens = LocalDimens.current
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.primary,
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(gradientBrush, shape = MaterialTheme.shapes.large)
            .padding(dimens.spaceXl),
    ) {
        Column {
            Text(
                text = "ACTIVE MISSION",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.8f),
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            Text(
                text = "Goal: Learn Spanish",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(dimens.spaceMd))
            Text(
                text = "Why: To move to Madrid and experience local culture.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun GoalsOverview() {
    val dimens = LocalDimens.current
    Column {
        SectionHeader(title = "Overview")
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            ProgressRing(label = "Daily",   percentage = 85f, color = MaterialTheme.colorScheme.primary)
            ProgressRing(label = "Monthly", percentage = 42f, color = MaterialTheme.colorScheme.secondary)
            ProgressRing(label = "Yearly",  percentage = 15f, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun DailyProofCard(onCapture: () -> Unit = {}) {
    val dimens = LocalDimens.current
    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(dimens.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Daily Proof",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {
                    Text("+50 XP", color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(dimens.space2Xl))
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Camera",
                modifier = Modifier.size(dimens.iconXl + dimens.spaceMd),
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(dimens.spaceLg))
            Text(
                text = "Upload Today's Proof",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(dimens.space2Xl))
            Button(
                onClick = onCapture,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Capture Milestone", color = Color.White)
            }
        }
    }
}

@Composable
private fun ScheduleSection() {
    val dimens = LocalDimens.current
    Column {
        SectionHeader(
            title = "Schedule",
            trailingContent = {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        )
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg)) {
            ScheduleCard(
                time = "2:00 PM",
                title = "Grammar Drill",
                subtitle = "Conjugation Focus",
                timeColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
            )
            ScheduleCard(
                time = "9:00 PM",
                title = "Vocab Quiz",
                subtitle = "Daily 50 Words",
                timeColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ScheduleCard(
    time: String,
    title: String,
    subtitle: String,
    timeColor: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalDimens.current
    GlassmorphicCard(modifier = modifier) {
        Column(modifier = Modifier.padding(dimens.spaceLg)) {
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = timeColor,
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
