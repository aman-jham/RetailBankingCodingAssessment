package com.amanjham.retailbanking.feature.login

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amanjham.retailbanking.core.designsystem.theme.RetailBankingTheme
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.ValidateLoginInputUseCase
import com.amanjham.retailbanking.core.testing.FakeAuthRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Compose UI tests for the login screen, run on the JVM with Robolectric. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val auth = FakeAuthRepository()

    private fun setScreen(sessionExpired: Boolean = false): LoginViewModel {
        val viewModel = LoginViewModel(ValidateLoginInputUseCase(), auth)
        composeRule.setContent {
            RetailBankingTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                LoginScreen(
                    state = state,
                    sessionExpired = sessionExpired,
                    showDemoHint = false,
                    onUsernameChange = viewModel::onUsernameChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onLogin = viewModel::onLogin,
                )
            }
        }
        return viewModel
    }

    @Test
    fun emptySubmitShowsBothFieldErrors() {
        setScreen()

        composeRule.onNodeWithTag(LoginTestTags.BUTTON).performClick()

        composeRule.onNodeWithText("Enter your username").assertIsDisplayed()
        composeRule.onNodeWithText("Enter your password").assertIsDisplayed()
    }

    @Test
    fun wrongPasswordShowsCredentialsError() {
        auth.loginResult = LoginResult.InvalidCredentials(attemptsLeft = 4)
        setScreen()

        composeRule.onNodeWithTag(LoginTestTags.USERNAME).performTextInput("testuser")
        composeRule.onNodeWithTag(LoginTestTags.PASSWORD).performTextInput("wrong")
        composeRule.onNodeWithTag(LoginTestTags.BUTTON).performClick()

        composeRule.onNodeWithText("Incorrect username or password. 4 attempts left.").assertIsDisplayed()
    }

    @Test
    fun lockedOutUsesSingularForOneSecond() {
        auth.loginResult = LoginResult.LockedOut(retryAfterSeconds = 1)
        setScreen()

        composeRule.onNodeWithTag(LoginTestTags.USERNAME).performTextInput("testuser")
        composeRule.onNodeWithTag(LoginTestTags.PASSWORD).performTextInput("x")
        composeRule.onNodeWithTag(LoginTestTags.BUTTON).performClick()

        composeRule.onNodeWithText("Too many failed attempts. Try again in 1 second.").assertIsDisplayed()
    }

    @Test
    fun passwordToggleHasAccessibleLabel() {
        setScreen()

        composeRule.onNodeWithContentDescription("Show password").performClick()

        composeRule.onNodeWithContentDescription("Hide password").assertIsDisplayed()
    }

    @Test
    fun buttonIsDisabledWhileLoggingIn() {
        auth.loginGate = kotlinx.coroutines.CompletableDeferred()
        setScreen()

        composeRule.onNodeWithTag(LoginTestTags.USERNAME).performTextInput("testuser")
        composeRule.onNodeWithTag(LoginTestTags.PASSWORD).performTextInput("Password123")
        composeRule.onNodeWithTag(LoginTestTags.BUTTON).performClick()

        composeRule.onNodeWithTag(LoginTestTags.BUTTON).assertIsNotEnabled()
    }

    @Test
    fun sessionExpiredMessageIsShown() {
        setScreen(sessionExpired = true)

        composeRule.onNodeWithText("You were logged out after 5 minutes of inactivity.").assertIsDisplayed()
    }
}
