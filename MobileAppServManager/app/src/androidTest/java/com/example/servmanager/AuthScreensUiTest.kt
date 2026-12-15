package com.example.servmanager

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.servmanager.presentation.viewmodels.LoginIntent
import com.example.servmanager.presentation.viewmodels.LoginUiState
import com.example.servmanager.presentation.viewmodels.RegisterUiState
import com.example.servmanager.presentation.viewmodels.TwoFactorUiState
import com.example.servmanager.presentation.views.LoginScreen
import com.example.servmanager.presentation.views.RegisterScreen
import com.example.servmanager.presentation.views.TwoFactorScreen
import com.example.servmanager.ui.theme.ServManagerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_displaysFormAndSubmitsIntentOnClick() {
        var loginClicked = false

        composeTestRule.setContent {
            ServManagerTheme {
                LoginScreen(
                    state = LoginUiState(email = "admin@serv.io", password = "secret"),
                    onIntent = { intent ->
                        if (intent is LoginIntent.SubmitLogin) loginClicked = true
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome back.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").performClick()
        assertTrue(loginClicked)
    }

    @Test
    fun registerScreen_displaysFormAndErrorBanner() {
        composeTestRule.setContent {
            ServManagerTheme {
                RegisterScreen(
                    state = RegisterUiState(errorMessage = "Пароли не совпадают"),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Create account.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Пароли не совпадают").assertIsDisplayed()
    }

    @Test
    fun twoFactorScreen_displaysCodeInputBlock() {
        composeTestRule.setContent {
            ServManagerTheme {
                TwoFactorScreen(
                    state = TwoFactorUiState(code = "123456"),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Two-factor authentication").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
    }
}