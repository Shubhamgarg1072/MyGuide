package com.time.applauncher.myguide.presentation.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.time.applauncher.myguide.data.model.UninstallStatus
import com.time.applauncher.myguide.ui.theme.LocalDimens

@Composable
fun SettingsScreen(
    onLogout: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state  by viewModel.state.collectAsStateWithLifecycle()
    val dimens = LocalDimens.current

    // Collect one-time navigation effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.SignedOut -> onLogout()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .padding(dimens.screenPadding),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )

            // ── User info card ─────────────────────────────────────────────
            state.user?.let { user ->
                InfoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp),
                        )
                        Column {
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                            )
                            Text(
                                text = "UID: ${user.uid.take(12)}…",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray,
                            )
                        }
                    }
                }
            }

            // ── Device admin card ──────────────────────────────────────────
            InfoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )
                    Column {
                        Text(
                            text = "Device Admin Protection",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                        Text(
                            text = if (state.user?.deviceAdminEnabled == true) "Active – app is protected"
                                   else "Inactive",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.user?.deviceAdminEnabled == true) Color(0xFF00C853)
                                    else Color(0xFFFF5252),
                        )
                    }
                }
            }

            // ── Uninstall request card ─────────────────────────────────────
            UninstallRequestCard(
                status = state.uninstallStatus,
                isLoading = state.isLoading,
                onRequest = { viewModel.onIntent(SettingsIntent.RequestUninstallPermission) },
                onCancel  = { viewModel.onIntent(SettingsIntent.CancelUninstallRequest) },
            )

            state.error?.let { err ->
                Text(
                    text = err,
                    color = Color(0xFFFF5252),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }

            // ── Sign out ───────────────────────────────────────────────────
            OutlinedButton(
                onClick = { viewModel.onIntent(SettingsIntent.SignOut) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFF5252),
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Sign Out")
            }
        }
    }
}

@Composable
private fun UninstallRequestCard(
    status: String,
    isLoading: Boolean,
    onRequest: () -> Unit,
    onCancel: () -> Unit,
) {
    val dimens = LocalDimens.current
    InfoCard {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
            Text(
                text = "Remove App Permission",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
            Text(
                text = "To uninstall this app you must first get admin approval. " +
                       "Submit a request and wait for it to be granted.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
            )
            Spacer(modifier = Modifier.height(dimens.spaceXs))
            StatusBadge(status = status)
            Spacer(modifier = Modifier.height(dimens.spaceXs))

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                when (status) {
                    UninstallStatus.NONE, UninstallStatus.DENIED -> {
                        Button(
                            onClick = onRequest,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            Text("Request Uninstall Permission")
                        }
                    }
                    UninstallStatus.PENDING -> {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFFF5252),
                            ),
                        ) {
                            Text("Cancel Request")
                        }
                    }
                    UninstallStatus.GRANTED -> {
                        Text(
                            text = "Permission granted! You can now remove device admin " +
                                   "from Settings → Security → Device Admins and then uninstall.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF00C853),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (icon, label, color) = when (status) {
        UninstallStatus.PENDING -> Triple(Icons.Default.HourglassEmpty, "Pending Admin Approval", Color(0xFFFFD600))
        UninstallStatus.GRANTED -> Triple(Icons.Default.CheckCircle,    "Approved – Admin Granted", Color(0xFF00C853))
        UninstallStatus.DENIED  -> Triple(Icons.Default.Cancel,          "Denied by Admin", Color(0xFFFF5252))
        else                    -> Triple(Icons.Default.AdminPanelSettings, "No Request", Color.Gray)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}
