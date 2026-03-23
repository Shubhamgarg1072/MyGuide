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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.time.applauncher.myguide.presentation.auth.AuthIntent
import com.time.applauncher.myguide.presentation.auth.AuthViewModel
import com.time.applauncher.myguide.presentation.components.GlassmorphicCard
import com.time.applauncher.myguide.presentation.components.GradientButton
import com.time.applauncher.myguide.ui.theme.Dimensions
import com.time.applauncher.myguide.ui.theme.LocalDimens

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val dimens    = LocalDimens.current
    val state     by viewModel.state.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    // Local UI-only state (not part of app state)
    var email          by remember { mutableStateOf("") }
    var password       by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSigningUp    by remember { mutableStateOf(false) }

    // Navigate when Firebase confirms a valid session (covers both login action + persisted session)
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == true) onLoginSuccess()
    }

    // Show a loading screen while Firebase resolves the persisted session
    if (isLoggedIn == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimens.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(1f))

        if (state.verificationEmailSent) {
            VerificationSentContent(
                email = email,
                isLoading = state.isLoading,
                onResend = {
                    viewModel.onIntent(AuthIntent.ResendVerification(email, password))
                },
                onBackToLogin = {
                    isSigningUp = false
                    viewModel.onIntent(AuthIntent.BackToLogin)
                },
                dimens = dimens,
            )
        } else {
            Text(
                text = "VisionTrack",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            Text(
                text = if (isSigningUp) "Create an account to track your visions"
                       else "Sign in to continue your journey",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(dimens.space2Xl))

            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = androidx.compose.ui.graphics.Color(0x229D50BB),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimens.space2Xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = MaterialTheme.colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimens.iconLg),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                    Spacer(modifier = Modifier.height(dimens.spaceLg))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = MaterialTheme.colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimens.iconLg),
                            )
                        },
                        trailingIcon = {
                            val image = if (passwordVisible) Icons.Default.Visibility
                                        else Icons.Default.VisibilityOff
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = image,
                                    contentDescription = "Toggle password visibility",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                                               else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        ),
                    )

                    Spacer(modifier = Modifier.height(dimens.space2Xl))

                    if (state.error != null) {
                        Text(
                            text = state.error!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = dimens.spaceLg),
                        )
                    }

                    GradientButton(
                        text = if (isSigningUp) "Sign Up" else "Login",
                        onClick = {
                            if (isSigningUp) viewModel.onIntent(AuthIntent.SignUp(email, password))
                            else             viewModel.onIntent(AuthIntent.Login(email, password))
                        },
                        gradient = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                            ),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                        isLoading = state.isLoading,
                    )

                    Spacer(modifier = Modifier.height(dimens.spaceLg))

                    TextButton(onClick = {
                        isSigningUp = !isSigningUp
                        viewModel.onIntent(AuthIntent.ClearError)
                    }) {
                        Text(
                            text = if (isSigningUp) "Already have an account? Login"
                                   else "Don't have an account? Sign Up",
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun VerificationSentContent(
    email: String,
    isLoading: Boolean,
    onResend: () -> Unit,
    onBackToLogin: () -> Unit,
    dimens: Dimensions,
) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = androidx.compose.ui.graphics.Color(0x229D50BB),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.space2Xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Default.MarkEmailRead,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimens.iconLg * 3),
            )
            Spacer(modifier = Modifier.height(dimens.spaceLg))
            Text(
                text = "Verify your email",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            Text(
                text = "A verification link has been sent to\n$email\n\nPlease check your inbox and click the link to activate your account.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(dimens.space2Xl))
            GradientButton(
                text = "Resend Verification Email",
                onClick = onResend,
                gradient = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    ),
                ),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                isLoading = isLoading,
            )
            Spacer(modifier = Modifier.height(dimens.spaceLg))
            TextButton(onClick = onBackToLogin) {
                Text(
                    text = "Back to Login",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
