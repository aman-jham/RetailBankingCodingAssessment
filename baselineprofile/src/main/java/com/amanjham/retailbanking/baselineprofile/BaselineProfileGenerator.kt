package com.amanjham.retailbanking.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the baseline profile shipped with the app, so the startup and login code is
 * compiled ahead of time instead of being interpreted on first run.
 *
 * Runs on the Gradle-managed emulator set up in this module's build file:
 * `./gradlew :app:generateBaselineProfile`
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    /** Cold start only: also used as the startup profile, which decides DEX layout. */
    @Test
    fun startup() = rule.collect(packageName = targetAppId, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
    }

    /** The main journey after start: login, one-time code, home and every tab. */
    @Test
    fun loginJourney() = rule.collect(packageName = targetAppId) {
        pressHome()
        startActivityAndWait()
        loginAndBrowse()
    }
}
