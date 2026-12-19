package com.amanjham.retailbanking.core.security

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrefsBiometricSettingsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = PrefsBiometricSettings(context)

    @After
    fun tearDown() {
        settings.isEnabled = false
        settings.ownerId = null
    }

    @Test
    fun startsOffWithNoOwner() {
        assertFalse(settings.isEnabled)
        assertNull(settings.ownerId)
    }

    @Test
    fun valuesSurviveANewInstance() {
        settings.isEnabled = true
        settings.ownerId = "user-1"

        val reopened = PrefsBiometricSettings(context)

        assertTrue(reopened.isEnabled)
        assertEquals("user-1", reopened.ownerId)
    }

    @Test
    fun clearingTheOwnerRemovesIt() {
        settings.ownerId = "user-1"

        settings.ownerId = null

        assertNull(PrefsBiometricSettings(context).ownerId)
    }
}
