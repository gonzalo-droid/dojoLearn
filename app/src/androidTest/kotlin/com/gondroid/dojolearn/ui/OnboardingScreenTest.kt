package com.gondroid.dojolearn.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import com.gondroid.dojolearn.feature.auth.presentation.onboarding.OnboardingScreen
import com.gondroid.dojolearn.feature.auth.presentation.onboarding.onboardingPages
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingScreen_showsFirstPageTitle() {
        composeTestRule.setContent {
            DojoLearnTheme {
                OnboardingScreen(
                    pages = onboardingPages,
                    onFinish = {},
                    onSkip = {},
                )
            }
        }

        composeTestRule.onNodeWithText(onboardingPages[0].title, substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_showsSkipButton_onFirstPage() {
        composeTestRule.setContent {
            DojoLearnTheme {
                OnboardingScreen(
                    pages = onboardingPages,
                    onFinish = {},
                    onSkip = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Omitir", ignoreCase = true, substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_showsSiguienteButton_onFirstPage() {
        composeTestRule.setContent {
            DojoLearnTheme {
                OnboardingScreen(
                    pages = onboardingPages,
                    onFinish = {},
                    onSkip = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Siguiente", ignoreCase = true, substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_skipButton_callsOnSkip() {
        var skipCalled = false
        composeTestRule.setContent {
            DojoLearnTheme {
                OnboardingScreen(
                    pages = onboardingPages,
                    onFinish = {},
                    onSkip = { skipCalled = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Omitir", ignoreCase = true, substring = true).performClick()
        assert(skipCalled)
    }
}
