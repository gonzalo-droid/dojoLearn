package com.gondroid.dojolearn.feature.auth.presentation.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gondroid.dojolearn.core.ui.components.DojoLearnGradientButton
import com.gondroid.dojolearn.core.ui.theme.DojoLearnColors
import com.gondroid.dojolearn.core.ui.theme.DojoLearnDimens
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTypography
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun OnboardingRoute(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    OnboardingScreen(
        pages = onboardingPages,
        onFinish = {
            viewModel.completeOnboarding()
            onFinish()
        },
        onSkip = {
            viewModel.completeOnboarding()
            onFinish()
        },
    )
}

@Composable
fun OnboardingScreen(
    pages: List<OnboardingPage>,
    onFinish: () -> Unit,
    onSkip: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val lastPage = pages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DojoLearnColors.Background),
    ) {
        if (currentPage < lastPage) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(
                        top = DojoLearnDimens.SpacingLg,
                        end = DojoLearnDimens.SpacingLg,
                    ),
            ) {
                Text(
                    text = "Omitir",
                    style = DojoLearnTypography.bodyMedium.copy(
                        color = DojoLearnColors.TextSecondary,
                    ),
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 160.dp),
        ) { page ->
            val pageOffset = (pagerState.currentPage - page + pagerState.currentPageOffsetFraction).absoluteValue

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = androidx.compose.ui.util.lerp(
                            start = 0.5f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f),
                        )
                    }
                    .padding(horizontal = DojoLearnDimens.ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = pages[page].gradient,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = pages[page].emoji,
                        fontSize = 48.sp,
                    )
                }

                Spacer(modifier = Modifier.height(DojoLearnDimens.Spacing3xl))

                Text(
                    text = pages[page].title,
                    style = DojoLearnTypography.headlineMedium,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingLg))

                Text(
                    text = pages[page].subtitle,
                    style = DojoLearnTypography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = DojoLearnDimens.Spacing3xl),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = DojoLearnDimens.ScreenPadding,
                    vertical = DojoLearnDimens.SpacingXxl,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DojoLearnDimens.SpacingSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pages.indices.forEach { index ->
                    val dotWidth by animateDpAsState(
                        targetValue = if (index == pagerState.currentPage) 28.dp else DojoLearnDimens.SpacingSm,
                        label = "dot_width_$index",
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(DojoLearnDimens.SpacingSm)
                            .background(
                                color = if (index == pagerState.currentPage) {
                                    DojoLearnColors.Accent
                                } else {
                                    DojoLearnColors.TextMuted
                                },
                                shape = if (index == pagerState.currentPage) {
                                    RoundedCornerShape(4.dp)
                                } else {
                                    CircleShape
                                },
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(DojoLearnDimens.SpacingXxl))

            DojoLearnGradientButton(
                text = if (currentPage < lastPage) "Siguiente" else "Comenzar",
                gradient = pages[currentPage].gradient,
                onClick = {
                    if (currentPage < lastPage) {
                        scope.launch {
                            pagerState.animateScrollToPage(currentPage + 1)
                        }
                    } else {
                        onFinish()
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1729)
@Composable
private fun OnboardingScreenPreview() {
    DojoLearnTheme {
        OnboardingScreen(
            pages = onboardingPages,
            onFinish = {},
            onSkip = {},
        )
    }
}
