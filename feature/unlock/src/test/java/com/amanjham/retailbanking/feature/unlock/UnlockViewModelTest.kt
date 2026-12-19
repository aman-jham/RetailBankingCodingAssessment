package com.amanjham.retailbanking.feature.unlock

import com.amanjham.retailbanking.core.domain.session.SessionState
import com.amanjham.retailbanking.core.testing.FakeAuthRepository
import com.amanjham.retailbanking.core.testing.FakeBiometricSettings
import com.amanjham.retailbanking.core.testing.FakeBiometricVault
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import com.amanjham.retailbanking.core.testing.testSessionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UnlockViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val vault = FakeBiometricVault().apply { token = "saved" }
    private val session = testSessionManager(
        auth = auth,
        vault = vault,
        biometricSettings = FakeBiometricSettings(isEnabled = true),
    )
    private val viewModel = UnlockViewModel(session)

    @Test
    fun `biometric success resumes the saved session`() {
        viewModel.onBiometricSuccess(vault.authenticatedCipher())

        assertTrue(viewModel.state.value.unlocked)
        assertEquals(SessionState.SignedIn, session.state.value)
    }

    @Test
    fun `rejected saved session asks for a full login`() {
        auth.refreshResult = null

        viewModel.onBiometricSuccess(vault.authenticatedCipher())

        val state = viewModel.state.value
        assertTrue(state.failed)
        assertFalse(state.unlocked)
        assertFalse(session.isSignedIn)
    }

    @Test
    fun `no cipher when biometrics changed, so the screen falls back to password`() {
        vault.biometricsAvailable = false

        assertEquals(null, viewModel.unlockCipher())
    }
}
