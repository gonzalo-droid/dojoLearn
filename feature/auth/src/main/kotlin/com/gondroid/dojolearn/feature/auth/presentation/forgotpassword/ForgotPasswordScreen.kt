package com.gondroid.dojolearn.feature.auth.presentation.forgotpassword

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.components.DojoLearnTextField
import com.gondroid.dojolearn.core.ui.components.GlowOrb
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun ForgotPasswordRoute(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ForgotPasswordScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onSendResetLink = viewModel::sendResetLink,
        onBack = onBack,
    )
}

@Composable
fun ForgotPasswordScreen(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSendResetLink: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background)
    ) {
        GlowOrb(
            color = DojoLearnColors.Accent,
            size = 260.dp,
            offsetX = 100.dp,
            offsetY = (-60).dp,
            alpha = 0.12f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = DojoLearnDimens.SpacingXxl)
        ) {
            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Volver",
                        tint = DojoLearnColors.TextPrimary
                    )
                }
                Text(
                    text = "Recuperar contraseña",
                    style = DojoLearnTypography.titleMedium.copy(
                        color = DojoLearnColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing3xl))

            AnimatedContent(
                targetState = uiState.isSent,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "forgot_password_content"
            ) { isSent ->
                if (!isSent) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            style = DojoLearnTypography.headlineMedium.copy(
                                color = DojoLearnColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))

                        Text(
                            text = "Te enviaremos un enlace para restablecer tu contraseña",
                            style = DojoLearnTypography.bodyMedium.copy(
                                color = DojoLearnColors.TextSecondary
                            )
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing3xl))

                        DojoLearnTextField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            label = "Correo electrónico",
                            placeholder = "tu@email.com",
                            keyboardType = KeyboardType.Email,
                            leadingIcon = Icons.Rounded.Email,
                            isError = uiState.emailError != null,
                            errorMessage = uiState.emailError,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                        AnimatedVisibility(
                            visible = uiState.generalError != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            DojoLearnErrorBanner(
                                message = uiState.generalError.orEmpty(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                        DojoLearnGradientButton(
                            text = "Enviar enlace",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onSendResetLink,
                            enabled = !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing3xl))

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(DojoLearnColors.AccentSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "\u2709\uFE0F",
                                style = DojoLearnTypography.headlineMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

                        Text(
                            text = "Enlace enviado",
                            style = DojoLearnTypography.headlineMedium.copy(
                                color = DojoLearnColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingMd))

                        Text(
                            text = "Hemos enviado un enlace a ${uiState.email}",
                            style = DojoLearnTypography.bodyMedium.copy(
                                color = DojoLearnColors.TextSecondary
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing3xl))

                        DojoLearnGradientButton(
                            text = "Volver al login",
                            gradient = DojoLearnColors.AccentGradient,
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun ForgotPasswordScreenPreview() {
    DojoLearnTheme {
        ForgotPasswordScreen(
            uiState = ForgotPasswordUiState(email = "usuario@ejemplo.com"),
            onEmailChange = {},
            onSendResetLink = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun ForgotPasswordScreenSentPreview() {
    DojoLearnTheme {
        ForgotPasswordScreen(
            uiState = ForgotPasswordUiState(email = "usuario@ejemplo.com", isSent = true),
            onEmailChange = {},
            onSendResetLink = {},
            onBack = {},
        )
    }
}
