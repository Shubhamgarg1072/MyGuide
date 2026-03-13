package com.time.applauncher.myguide.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.time.applauncher.myguide.presentation.components.GlassmorphicCard
import com.time.applauncher.myguide.presentation.components.GradientButton
import com.time.applauncher.myguide.presentation.components.SectionHeader
import com.time.applauncher.myguide.presentation.components.TimelineNode
import com.time.applauncher.myguide.presentation.components.TimelineStatus
import com.time.applauncher.myguide.presentation.components.TodoItem
import com.time.applauncher.myguide.ui.theme.LocalDimens
import com.time.applauncher.myguide.ui.theme.PendingOrange

@Composable
fun RoadmapScreen(modifier: Modifier = Modifier) {
    val dimens = LocalDimens.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimens.screenPadding),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(dimens.sectionSpacing),
    ) {
        item { RoadmapHeader() }
        item { AIInputSection() }
        item { RoadmapTimelineSection() }
        item { ToDoListSection() }
        item { WeeklyVerificationCard() }
    }
}

@Composable
private fun RoadmapHeader() {
    val dimens = LocalDimens.current
    SectionHeader(
        title = "VisionTrack AI",
        leadingIcon = Icons.Default.AutoAwesome,
    )
}

@Composable
private fun AIInputSection() {
    val dimens = LocalDimens.current
    val gradient = Brush.linearGradient(
        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
        start = Offset(0f, 0f),
        end = Offset(1000f, 0f),
    )
    Column {
        Text(
            text = "What is your next vision?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = "I want to learn conversational French in 3 months...",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spaceSm),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        GradientButton(
            text = "Generate AI Roadmap",
            onClick = {},
            gradient = gradient,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(dimens.iconSm),
                    tint = Color.White,
                )
            },
        )
    }
}

@Composable
private fun RoadmapTimelineSection() {
    val dimens = LocalDimens.current
    Column {
        SectionHeader(
            title = "Roadmap",
            trailingContent = {
                Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {
                    Text("Active", color = MaterialTheme.colorScheme.primary)
                }
            },
        )
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        TimelineNode(
            title = "Phase 1: Basics",
            subtitle = "Grammar fundamentals and essential vocabulary (500 words).",
            status = TimelineStatus.Completed,
            isFirst = true,
        )
        TimelineNode(
            title = "Phase 2: Conversational",
            subtitle = "Daily scenario practice and listening comprehension.",
            status = TimelineStatus.Active,
            progress = 0.65f,
        )
        TimelineNode(
            title = "Phase 3: Fluent",
            subtitle = "Nuanced expressions and fast-paced interaction.",
            status = TimelineStatus.Future,
            isLast = true,
        )
    }
}

@Composable
private fun ToDoListSection() {
    val dimens = LocalDimens.current
    Column {
        SectionHeader(title = "To-Do List")
        Spacer(modifier = Modifier.height(dimens.spaceLg))
        TodoItem(text = "Review verb conjugation", isDone = true)
        Spacer(modifier = Modifier.height(dimens.spaceSm))
        TodoItem(text = "Complete 15-min audio drill", isDone = false)
    }
}

@Composable
private fun WeeklyVerificationCard() {
    val dimens = LocalDimens.current
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderGradient = Brush.linearGradient(
            colors = listOf(PendingOrange.copy(alpha = 0.5f), Color.Transparent),
        ),
    ) {
        Column(modifier = Modifier.padding(dimens.spaceXl)) {
            Text(
                text = "Weekly AI Verification",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(dimens.spaceLg))
            Text(
                text = "PROOF OF WORK REQUIRED",
                style = MaterialTheme.typography.labelSmall,
                color = PendingOrange,
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            Text(
                text = "Upload a 30-second recording of your conversational practice to unlock next milestones.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(dimens.space2Xl))
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text("Submit Evidence", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
