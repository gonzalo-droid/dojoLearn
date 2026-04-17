package com.gondroid.dojolearn.feature.auth.presentation.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography

@Composable
fun SplashRoute(
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()

    LaunchedEffect(destination) {
        when (destination) {
            SplashDestination.Login -> onNavigateToLogin()
            SplashDestination.Onboarding -> onNavigateToOnboarding()
            SplashDestination.Main -> onNavigateToMain()
            null -> Unit
        }
    }

    SplashScreen(isLoading = destination == null)
}

@Composable
fun SplashScreen(isLoading: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isLoading) 1f else 0.95f,
        animationSpec = tween(600),
        label = "splash_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (isLoading) 1f else 0.8f,
        animationSpec = tween(600),
        label = "splash_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .systemBarsPadding()
                .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(DojoLearnColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "\uD83C\uDF93",
                    fontSize = 40.sp,
                )
            }

            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

            Text(
                text = "DojoLearn",
                style = DojoLearnTypography.headlineLarge,
                color = DojoLearnColors.TextPrimary,
            )

            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingSm))

            Text(
                text = "Aprende sin límites",
                style = DojoLearnTypography.bodyLarge,
                color = DojoLearnColors.TextSecondary,
            )

            Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing4xl))

            if (isLoading) {
                CircularProgressIndicator(
                    color = DojoLearnColors.Accent,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun SplashScreenLoadingPreview() {
    DojoLearnTheme {
        SplashScreen(isLoading = true)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun SplashScreenDonePreview() {
    DojoLearnTheme {
        SplashScreen(isLoading = false)
    }
}
