package com.time.applauncher.myguide.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Holds all dimension tokens used across the app.
 * Injected via [LocalDimens] so every composable can read the correct values
 * for the current screen size without needing to call [LocalConfiguration] itself.
 */
data class Dimensions(
    // Spacing
    val spaceXs: Dp,
    val spaceSm: Dp,
    val spaceMd: Dp,
    val spaceLg: Dp,
    val spaceXl: Dp,
    val space2Xl: Dp,
    // Icon sizes
    val iconSm: Dp,
    val iconMd: Dp,
    val iconLg: Dp,
    val iconXl: Dp,
    // Component sizes
    val buttonHeight: Dp,
    val fabSize: Dp,
    val appIconSize: Dp,
    val avatarSize: Dp,
    val progressRingSize: Dp,
    val cardCornerRadius: Dp,
    // Layout
    val screenPadding: Dp,
    val sectionSpacing: Dp,
)

// < 360 dp width — small / older phones (Galaxy A series low-end, Moto E, etc.)
private val CompactDimensions = Dimensions(
    spaceXs = 4.dp,
    spaceSm = 8.dp,
    spaceMd = 12.dp,
    spaceLg = 14.dp,
    spaceXl = 18.dp,
    space2Xl = 20.dp,
    iconSm = 16.dp,
    iconMd = 20.dp,
    iconLg = 22.dp,
    iconXl = 28.dp,
    buttonHeight = 44.dp,
    fabSize = 40.dp,
    appIconSize = 48.dp,
    avatarSize = 40.dp,
    progressRingSize = 56.dp,
    cardCornerRadius = 16.dp,
    screenPadding = 12.dp,
    sectionSpacing = 20.dp,
)

// 360–479 dp — standard phones (Pixel, Galaxy S series, most phones)
private val MediumDimensions = Dimensions(
    spaceXs = 4.dp,
    spaceSm = 8.dp,
    spaceMd = 16.dp,
    spaceLg = 16.dp,
    spaceXl = 20.dp,
    space2Xl = 24.dp,
    iconSm = 18.dp,
    iconMd = 24.dp,
    iconLg = 24.dp,
    iconXl = 32.dp,
    buttonHeight = 50.dp,
    fabSize = 48.dp,
    appIconSize = 56.dp,
    avatarSize = 48.dp,
    progressRingSize = 64.dp,
    cardCornerRadius = 20.dp,
    screenPadding = 16.dp,
    sectionSpacing = 24.dp,
)

// ≥ 480 dp — large phones (iPhone Pro Max, Pixel Fold outer, tablets in portrait)
private val ExpandedDimensions = Dimensions(
    spaceXs = 6.dp,
    spaceSm = 12.dp,
    spaceMd = 20.dp,
    spaceLg = 20.dp,
    spaceXl = 24.dp,
    space2Xl = 32.dp,
    iconSm = 20.dp,
    iconMd = 28.dp,
    iconLg = 28.dp,
    iconXl = 40.dp,
    buttonHeight = 56.dp,
    fabSize = 56.dp,
    appIconSize = 64.dp,
    avatarSize = 56.dp,
    progressRingSize = 72.dp,
    cardCornerRadius = 24.dp,
    screenPadding = 24.dp,
    sectionSpacing = 32.dp,
)

val LocalDimens = staticCompositionLocalOf { MediumDimensions }

/**
 * Reads [LocalConfiguration] once and provides the appropriate [Dimensions]
 * to the entire subtree. Call this inside [MyGuideTheme].
 */
@Composable
fun ProvideDimens(content: @Composable () -> Unit) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val dimens = when {
        screenWidthDp < 360  -> CompactDimensions
        screenWidthDp >= 480 -> ExpandedDimensions
        else                 -> MediumDimensions
    }
    CompositionLocalProvider(LocalDimens provides dimens, content = content)
}
