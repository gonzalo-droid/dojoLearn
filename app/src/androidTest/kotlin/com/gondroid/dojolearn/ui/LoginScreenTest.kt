package com.gondroid.dojolearn.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.gondroid.dojolearn.core.ui.components.DojoLearnErrorBanner
import com.gondroid.dojolearn.core.ui.components.DojoLearnTextField
import com.gondroid.dojolearn.core.ui.theme.DojoLearnTheme
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for Login screen elements.
 *
 * Note: LoginScreen directly injects LoginViewModel via hiltViewModel() and is not stateless.
 * These tests exercise the core UI components used by the login screen to verify rendering
 * of fields, error states, and indicators. A full Hilt-integrated test would require
 * @HiltAndroidTest with a custom test runner and hilt-android-testing dependency.
 */
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginFields_displayEmailAndPasswordLabels() {
        composeTestRule.setContent {
            DojoLearnTheme {
                DojoLearnTextField(
                    value = "",
                    onValueChange = {},
                    label = "Correo electrónico",
                    placeholder = "tu@email.com",
                )
            }
        }

        composeTestRule.onNodeWithText("Correo electrónico", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun loginFields_displayPasswordLabel() {
        composeTestRule.setContent {
            DojoLearnTheme {
                DojoLearnTextField(
                    value = "",
                    onValueChange = {},
                    label = "Contraseña",
                    placeholder = "••••••••",
                    isPassword = true,
                )
            }
        }

        composeTestRule.onNodeWithText("Contraseña", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun loginFields_showsEmailError_whenErrorPresent() {
        composeTestRule.setContent {
            DojoLearnTheme {
                DojoLearnTextField(
                    value = "notanemail",
                    onValueChange = {},
                    label = "Correo electrónico",
                    placeholder = "tu@email.com",
                    isError = true,
                    errorMessage = "Email no válido",
                )
            }
        }

        composeTestRule.onNodeWithText("Email no válido", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun loginFields_showsPasswordError_whenErrorPresent() {
        composeTestRule.setContent {
            DojoLearnTheme {
                DojoLearnTextField(
                    value = "abc",
                    onValueChange = {},
                    label = "Contraseña",
                    placeholder = "••••••••",
                    isPassword = true,
                    isError = true,
                    errorMessage = "Mínimo 6 caracteres",
                )
            }
        }

        composeTestRule.onNodeWithText("Mínimo 6 caracteres", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun loginFields_showsGeneralError_viaErrorBanner() {
        composeTestRule.setContent {
            DojoLearnTheme {
                DojoLearnErrorBanner(message = "Credenciales incorrectas")
            }
        }

        composeTestRule.onNodeWithText("Credenciales incorrectas", substring = true)
            .assertIsDisplayed()
    }
}
