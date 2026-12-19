package com.amanjham.retailbanking

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * Clears saved settings before the activity starts, so every test begins on the login screen
 * even if biometric unlock was turned on in an earlier manual run on the same device.
 */
class ClearAppDataRule(private vararg val prefsNames: String) : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            prefsNames.forEach { name ->
                context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
            }
            base.evaluate()
        }
    }
}
