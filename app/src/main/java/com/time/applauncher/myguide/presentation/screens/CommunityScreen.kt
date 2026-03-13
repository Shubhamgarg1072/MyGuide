package com.time.applauncher.myguide.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.time.applauncher.myguide.presentation.components.ActivityPost
import com.time.applauncher.myguide.presentation.components.GlassmorphicCard
import com.time.applauncher.myguide.ui.theme.LocalDimens

@Composable
fun CommunityScreen(modifier: Modifier = Modifier) {
    val dimens = LocalDimens.current
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    val tabs = listOf("Activity", "Community", "Groups")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimens.screenPadding),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(dimens.sectionSpacing),
    ) {
        item { CommunityHeader() }
        item {
            CommunityTabs(
                tabs = tabs,
                selectedIndex = selectedTabIndex,
                onTabSelected = { selectedTabIndex = it },
            )
        }
        item { FeedbackCard() }
        item { FriendsActivitySection() }
    }
}

@Composable
private fun CommunityHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Text(
            text = "VisionTrack",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun CommunityTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
) {
    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        divider = {},
        indicator = {},
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        color = if (selectedIndex == index) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold
                                     else FontWeight.Normal,
                    )
                },
            )
        }
    }
}

@Composable
private fun FeedbackCard() {
    val dimens = LocalDimens.current
    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(dimens.spaceXl)
                .fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Have thoughts?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(dimens.spaceXs))
                Text(
                    text = "Help us improve VisionTrack",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(dimens.spaceLg))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Give Feedback", color = Color.White)
            }
        }
    }
}

@Composable
private fun FriendsActivitySection() {
    val dimens = LocalDimens.current
    Column {
        Text(
            text = "👥 Friends' Activity",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(dimens.spaceLg))

        ActivityPost(
            userName = "Alex",
            action = "verified Daily Vocab",
            time = "15 mins ago • 30 Day Streak",
            bannerBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF3A3A5A), Color(0xFF1E1E30)),
            ),
        )

        Spacer(modifier = Modifier.height(dimens.spaceLg))

        ActivityPost(
            userName = "Sara",
            action = "completed a Milestone",
            time = "2 hours ago",
            innerCard = {
                GlassmorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color(0x336E7DFF),
                    cornerRadius = dimens.cardCornerRadius,
                ) {
                    Row(
                        modifier = Modifier.padding(dimens.spaceLg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stars,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(dimens.iconXl),
                        )
                        Spacer(modifier = Modifier.width(dimens.spaceLg))
                        Column {
                            Text(
                                text = "Consistency Master Level 3",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Completed 50 sessions without a break.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            },
        )
    }
}
