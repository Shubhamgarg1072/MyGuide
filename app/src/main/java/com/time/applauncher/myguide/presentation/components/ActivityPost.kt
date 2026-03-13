package com.time.applauncher.myguide.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.time.applauncher.myguide.ui.theme.LocalDimens

/**
 * A social-feed post card for the Community screen.
 *
 * @param userName    Display name of the author.
 * @param action      Short description of what the user did (e.g. "verified Daily Vocab").
 * @param time        Timestamp / streak string shown below the author line.
 * @param bannerBrush Optional gradient banner rendered at the top of the card.
 *                    When present the avatar overlaps the bottom of the banner.
 * @param innerCard   Optional composable slot rendered inside the card below the header
 *                    (e.g. a milestone achievement card).
 */
@Composable
fun ActivityPost(
    userName: String,
    action: String,
    time: String,
    modifier: Modifier = Modifier,
    bannerBrush: Brush? = null,
    innerCard: @Composable (() -> Unit)? = null,
) {
    val dimens = LocalDimens.current
    val bannerHeight = dimens.progressRingSize + dimens.space2Xl
    val avatarOverlap = dimens.avatarSize / 2

    GlassmorphicCard(modifier = modifier.fillMaxWidth()) {
        Column {
            if (bannerBrush != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .background(bannerBrush)
                )
                Row(
                    modifier = Modifier
                        .padding(horizontal = dimens.spaceLg)
                        .offset(y = -avatarOverlap),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    UserAvatar(name = userName)
                    Spacer(modifier = Modifier.width(dimens.spaceSm))
                    Column(modifier = Modifier.padding(top = avatarOverlap)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold,
                                )) { append("$userName ") }
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                                    append(action)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = time,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.padding(dimens.spaceLg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(name = userName)
                    Spacer(modifier = Modifier.width(dimens.spaceSm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold,
                                )) { append("$userName ") }
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                                    append(action)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = time,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (innerCard != null) {
                Box(modifier = Modifier.padding(horizontal = dimens.spaceLg)) { innerCard() }
                Spacer(modifier = Modifier.height(dimens.spaceLg))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimens.spaceXs),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
            ) {
                TextButton(onClick = {}) {
                    Text("🔥", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(dimens.spaceSm))
                    Text("Cheer", color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(dimens.spaceSm))
                    Text("Comment", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
