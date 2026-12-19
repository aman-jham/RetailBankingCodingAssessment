package com.amanjham.retailbanking

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.runtime.getValue
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.amanjham.retailbanking.core.designsystem.theme.RetailBankingTheme
import com.amanjham.retailbanking.core.domain.session.SessionManager
import com.amanjham.retailbanking.ui.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate so the splash theme is swapped correctly.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setOnExitAnimationListener { provider ->
            ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).apply {
                duration = SPLASH_FADE_MS
                doOnEnd { provider.remove() }
                start()
            }
        }
        enableEdgeToEdge()
        applyScreenProtection()
        watchSessionTimeout()

        // Decided once per launch: a saved session (biometric unlock on) skips the password.
        val startWithUnlock = !sessionManager.isSignedIn && sessionManager.canUnlockWithBiometrics

        setContent {
            RetailBankingTheme {
                val sessionState by sessionManager.state.collectAsStateWithLifecycle()
                // Test tags become resource ids, so UI Automator (baseline profile, benchmarks)
                // can find Compose elements.
                Box(Modifier.semantics { testTagsAsResourceId = true }) {
                    AppNavHost(
                        sessionState = sessionState,
                        // Demo credentials are shown on screen in debug builds only.
                        showDemoHints = BuildConfig.DEBUG,
                        startWithUnlock = startWithUnlock,
                        canUnlockWithBiometrics = { sessionManager.canUnlockWithBiometrics },
                    )
                }
            }
        }
    }

    private fun applyScreenProtection() {
        // Release builds hide balances from screenshots, screen recording and the recents
        // preview. Debug builds allow screenshots so the app can be documented and tested.
        if (!BuildConfig.DEBUG) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        // Ignore taps while another app draws over this one (tapjacking protection).
        window.decorView.filterTouchesWhenObscured = true
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        sessionManager.onUserActivity()
    }

    override fun onDestroy() {
        // Leaving the app with Back ends the session; rotation and other config changes do not.
        if (isFinishing) sessionManager.onAppClosed()
        super.onDestroy()
    }

    /** Checks for inactivity while the app is in the foreground, and right after it returns to it. */
    private fun watchSessionTimeout() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    sessionManager.checkTimeout()
                    delay(TIMEOUT_CHECK_INTERVAL_MS)
                }
            }
        }
    }

    private companion object {
        const val SPLASH_FADE_MS = 300L
        const val TIMEOUT_CHECK_INTERVAL_MS = 10_000L
    }
}
