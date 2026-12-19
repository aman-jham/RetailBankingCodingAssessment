package com.amanjham.retailbanking.feature.login

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amanjham.retailbanking.core.designsystem.theme.RetailBankingTheme
import com.amanjham.retailbanking.core.domain.auth.FieldError
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Checks the German translation is picked up, including plurals. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class, qualifiers = "de")
class LoginScreenGermanTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(state: LoginUiState) = composeRule.setContent {
        RetailBankingTheme {
            LoginScreen(state, sessionExpired = false, showDemoHint = false, {}, {}, {})
        }
    }

    @Test
    fun showsGermanLabelsAndValidation() {
        show(LoginUiState(usernameError = FieldError.REQUIRED))

        composeRule.onNodeWithText("Willkommen zurück").assertIsDisplayed()
        composeRule.onNodeWithText("Anmelden").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bitte geben Sie Ihren Benutzernamen ein").assertIsDisplayed()
    }

    @Test
    fun usesGermanPlurals() {
        show(LoginUiState(loginError = LoginError.InvalidCredentials(attemptsLeft = 1)))

        composeRule.onNodeWithText("Benutzername oder Passwort falsch. Noch 1 Versuch.").performScrollTo().assertIsDisplayed()
    }
}
