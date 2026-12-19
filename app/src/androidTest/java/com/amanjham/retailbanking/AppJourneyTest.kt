package com.amanjham.retailbanking

import androidx.annotation.StringRes
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.amanjham.retailbanking.core.data.mock.MockAccountRepository
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import com.amanjham.retailbanking.core.testing.FakeCustomerRepository
import com.amanjham.retailbanking.core.testing.TEST_CUSTOMER
import com.amanjham.retailbanking.core.ui.format.format
import com.amanjham.retailbanking.core.ui.labelRes
import com.amanjham.retailbanking.feature.login.LoginTestTags
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.amanjham.retailbanking.core.designsystem.R as DesignR
import com.amanjham.retailbanking.core.ui.R as UiR
import com.amanjham.retailbanking.feature.home.R as HomeR

/**
 * End-to-end tests of the real app on a device: real screens, navigation, ViewModels, session
 * and mock authentication. Only the customer API is replaced by a fake. Expected text comes
 * from the app's own resources, so the tests pass in any device language.
 */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
class AppJourneyTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // Biometric setting and saved session (PrefsBiometricSettings, KeystoreBiometricVault).
    @get:Rule(order = 1)
    val clearDataRule = ClearAppDataRule("settings", "secure_session")

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var customers: FakeCustomerRepository

    @Inject
    lateinit var accounts: MockAccountRepository

    private val welcome get() = string(HomeR.string.home_welcome, TEST_CUSTOMER.name)

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun loginWithCode_showsCustomerAndAccounts() {
        logIn()

        composeRule.onNodeWithText(welcome).assertIsDisplayed()
        composeRule.onNodeWithText(TEST_CUSTOMER.username).assertIsDisplayed()
        composeRule.onNodeWithText(TEST_CUSTOMER.email).assertIsDisplayed()

        val locale = composeRule.activity.resources.configuration.locales[0]
        runBlocking { accounts.getAccounts() }.forEach { account ->
            val tag = "account_${account.id}"
            composeRule.onNodeWithTag("home_content").performScrollToNode(hasTestTag(tag))
            // Cards are read as one sentence: type, last four digits and balance.
            composeRule.onNodeWithTag(tag).assertContentDescriptionEquals(
                string(
                    HomeR.string.account_a11y_summary,
                    string(account.type.labelRes()),
                    account.number.takeLast(4),
                    account.balance.format(locale),
                ),
            )
        }
    }

    @Test
    fun switchingTabs_keepsHomeWithoutLoadingAgain() {
        logIn()
        val requestsAfterHome = customers.requestCount

        listOf("payments", "cards", "home").forEach { tab ->
            composeRule.onNodeWithTag("tab_$tab").performClick()
            composeRule.onNodeWithTag("tab_$tab").assertIsSelected()
        }

        composeRule.onNodeWithText(welcome).assertIsDisplayed()
        assertEquals(requestsAfterHome, customers.requestCount)
    }

    @Test
    fun apiFailure_showsErrorAndRetryRecovers() {
        customers.results = mutableListOf(
            DataResult.Failure(DataError.Network),
            DataResult.Success(TEST_CUSTOMER),
        )
        logIn(waitForHome = false)

        waitFor(hasText(string(UiR.string.error_network)))
        composeRule.onNodeWithText(string(DesignR.string.retry)).performClick()

        waitFor(hasText(welcome))
    }

    @Test
    fun logout_returnsToLogin() {
        logIn()

        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithTag("logout").performClick()

        waitFor(hasTestTag(LoginTestTags.BUTTON))
        assertEquals(1, customers.clearCount)
    }

    private fun logIn(waitForHome: Boolean = true) {
        waitFor(hasTestTag(LoginTestTags.USERNAME))
        composeRule.onNodeWithTag(LoginTestTags.USERNAME).performTextInput("testuser")
        composeRule.onNodeWithTag(LoginTestTags.PASSWORD).performTextInput("Password123")
        composeRule.onNodeWithTag(LoginTestTags.BUTTON).performClick()

        waitFor(hasTestTag("otp_code"))
        composeRule.onNodeWithTag("otp_code").performTextInput("123456")
        composeRule.onNodeWithTag("otp_verify").performClick()

        if (waitForHome) waitFor(hasText(welcome))
    }

    private fun string(@StringRes id: Int, vararg args: Any): String =
        composeRule.activity.getString(id, *args)

    private fun waitFor(matcher: SemanticsMatcher) =
        composeRule.waitUntilAtLeastOneExists(matcher, timeoutMillis = 10_000)
}
