package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * App bottom navigation bar with five items and a centre FAB.
 *
 * @param currentScreen Route string of the currently displayed screen.
 * @param onNavigate    Called with the destination route when a nav item is tapped.
 */
@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    currentScreen: String = "home",
    onNavigate: (String) -> Unit,
) {
    val dimens = LocalDimens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.screenPadding, vertical = dimens.spaceXl)
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                shape = MaterialTheme.shapes.large,
            ),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavItem(
            icon = Icons.Default.Home,
            isSelected = currentScreen == "home",
            onClick = { onNavigate("home") },
        )
        NavItem(
            icon = Icons.Default.Timeline,
            isSelected = currentScreen == "roadmap",
            onClick = { onNavigate("roadmap") },
        )

        // Centre FAB
        IconButton(
            onClick = { /* TODO */ },
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                .size(dimens.fabSize),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = MaterialTheme.colorScheme.background,
                modifier = Modifier.size(dimens.iconLg),
            )
        }

        NavItem(
            icon = Icons.Default.People,
            isSelected = currentScreen == "community",
            onClick = { onNavigate("community") },
        )
        NavItem(
            icon = Icons.Default.Settings,
            isSelected = currentScreen == "settings",
            onClick = { onNavigate("settings") },
        )
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val dimens = LocalDimens.current
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary
                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.size(dimens.iconLg),
        )
    }
}
