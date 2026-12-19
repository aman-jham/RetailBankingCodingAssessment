package com.amanjham.retailbanking.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

/**
 * Application id of the app variant under test (it differs per flavour). This module's
 * build file passes it to the test run as an instrumentation argument.
 */
val targetAppId: String
    get() = checkNotNull(InstrumentationRegistry.getArguments().getString("targetAppId")) {
        "targetAppId was not passed as an instrumentation argument"
    }
private const val TIMEOUT_MS = 15_000L

/**
 * The journey most users take: cold start, log in with the demo credentials and one-time
 * code, see the account summary, then visit every tab. Shared by the profile generator and
 * the benchmarks. Elements are found by their Compose test tags.
 */
fun MacrobenchmarkScope.loginAndBrowse() {
    element("login_username").text = "testuser"
    element("login_password").text = "Password123"
    element("login_button").click()

    element("otp_code").text = "123456"
    element("otp_verify").click()

    // The bottom bar appears whether or not the customer request succeeds (offline emulator).
    element("tab_home")
    device.wait(Until.hasObject(By.res("home_content")), TIMEOUT_MS)

    listOf("payments", "cards", "profile", "home").forEach { tab ->
        element("tab_$tab").click()
        device.waitForIdle()
    }
}

private fun MacrobenchmarkScope.element(tag: String): UiObject2 =
    checkNotNull(device.wait(Until.findObject(By.res(tag)), TIMEOUT_MS)) { "No element with tag $tag" }
