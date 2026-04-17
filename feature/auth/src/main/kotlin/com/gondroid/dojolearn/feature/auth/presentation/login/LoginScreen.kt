package com.gondroid.dojolearn.feature.auth.presentation.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnDividerWithText
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.components.DojoLearnSocialButton
import com.gondroid.dojolearn.core.ui.components.DojoLearnTextField
import com.gondroid.dojolearn.core.ui.components.GlowOrb
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import com.gondroid.dojolearn.feature.auth.BuildConfig
import com.gondroid.dojolearn.feature.auth.R
import com.gondroid.dojolearn.core.ui.R as CoreUiR

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var formVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { formVisible = true }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background)
    ) {
        // Decorative glow orbs
        GlowOrb(
            color = DojoLearnColors.Accent,
            size = 300.dp,
            offsetX = (-80).dp,
            offsetY = (-60).dp,
            alpha = 0.12f,
        )
        GlowOrb(
            color = DojoLearnColors.Success,
            size = 250.dp,
            offsetX = 150.dp,
            offsetY = 400.dp,
            alpha = 0.07f,
        )

        AnimatedVisibility(
            visible = formVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 }),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DojoLearnDimens.ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(60.dp))

                // ── Logo ──
                LoginLogo()

                Spacer(Modifier.height(36.dp))

                // ── Email field ──
                DojoLearnTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = "Correo electrónico",
                    placeholder = "tu@email.com",
                    keyboardType = KeyboardType.Email,
                    leadingIcon = Icons.Rounded.Email,
                    isError = uiState.emailError != null,
                    errorMessage = uiState.emailError,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(DojoLearnDimens.SpacingMd))

                // ── Password field ──
                DojoLearnTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChanged,
                    label = "Contraseña",
                    placeholder = "••••••••",
                    isPassword = true,
                    leadingIcon = Icons.Rounded.Lock,
                    isError = uiState.passwordError != null,
                    errorMessage = uiState.passwordError,
                    modifier = Modifier.fillMaxWidth(),
                )

                // ── Forgot password ──
                TextButton(
                    onClick = onNavigateToForgotPassword,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        style = DojoLearnTypography.bodySmall.copy(
                            color = DojoLearnColors.AccentLight,
                        ),
                    )
                }

                // ── Error banner ──
                AnimatedVisibility(visible = uiState.generalError != null) {
                    DojoLearnErrorBanner(
                        message = uiState.generalError.orEmpty(),
                        modifier = Modifier.padding(bottom = DojoLearnDimens.SpacingSm),
                    )
                }

                Spacer(Modifier.height(DojoLearnDimens.SpacingSm))

                // ── Login button ──
                DojoLearnGradientButton(
                    text = if (uiState.isLoading) "Ingresando..." else "Iniciar sesión",
                    gradient = DojoLearnColors.AccentGradient,
                    enabled = !uiState.isLoading,
                    onClick = viewModel::loginWithEmail,
                )

                Spacer(Modifier.height(DojoLearnDimens.SpacingXl))

                // ── Divider ──
                DojoLearnDividerWithText(text = "o continúa con")

                Spacer(Modifier.height(DojoLearnDimens.SpacingLg))

                // ── Social buttons ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingMd),
                ) {
                    DojoLearnSocialButton(
                        text = "Google",
                        icon = CoreUiR.drawable.ic_google,
                        onClick = viewModel::loginWithGoogle,
                        modifier = Modifier.weight(1f),
                    )
                    DojoLearnSocialButton(
                        text = "Facebook",
                        icon = R.drawable.ic_facebook,
                        onClick = viewModel::loginWithFacebook,
                        modifier = Modifier.weight(1f),
                    )
                }

                // ── Debug mock section ──
                if (BuildConfig.DEBUG) {
                    Spacer(Modifier.height(DojoLearnDimens.SpacingXl))
                    HorizontalDivider(
                        color = DojoLearnColors.BorderLight,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                    Spacer(Modifier.height(DojoLearnDimens.SpacingLg))
                    MockLoginButton(onClick = viewModel::loginMock)
                    Text(
                        text = "Usa datos mock para validar flujos sin backend",
                        style = DojoLearnTypography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = DojoLearnDimens.SpacingSm),
                    )
                }

                Spacer(Modifier.height(DojoLearnDimens.Spacing3xl))
            }
        }
    }
}

@Composable
private fun LoginLogo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(DojoLearnColors.AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "\uD83C\uDF93",
                fontSize = 36.sp,
            )
        }
        Spacer(Modifier.height(DojoLearnDimens.SpacingMd))
        Text(
            text = "LearnApp",
            style = DojoLearnTypography.headlineMedium.copy(
                brush = Brush.linearGradient(
                    listOf(DojoLearnColors.Accent, DojoLearnColors.AccentLight)
                ),
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(Modifier.height(DojoLearnDimens.SpacingXs))
        Text(
            text = "Tu plataforma de aprendizaje",
            style = DojoLearnTypography.bodyMedium,
        )
    }
}

@Composable
private fun MockLoginButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DojoLearnColors.AccentSoft)
            .border(
                width = 1.dp,
                color = DojoLearnColors.AccentLight.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "\uD83E\uDDEA Ingresar modo prueba",
            style = DojoLearnTypography.labelMedium.copy(
                color = DojoLearnColors.AccentLight,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun LoginScreenPreview() {
    DojoLearnTheme {
        LoginScreen(
            onLoginSuccess = {},
            onNavigateToForgotPassword = {},
        )
    }
}
