package com.amanjham.retailbanking.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amanjham.retailbanking.core.domain.session.SessionState
import com.amanjham.retailbanking.core.domain.session.SignOutReason
import com.amanjham.retailbanking.feature.login.LoginDestination
import com.amanjham.retailbanking.feature.login.loginFlow
import com.amanjham.retailbanking.feature.login.navigateToLogin
import com.amanjham.retailbanking.feature.unlock.UnlockDestination
import com.amanjham.retailbanking.feature.unlock.unlockScreen
import com.amanjham.retailbanking.ui.main.MainScreen

/**
 * Top-level navigation: Login -> OTP -> Main, or Unlock -> Main when a saved session exists.
 * [canUnlockWithBiometrics] is read when the session ends to pick the screen to return to.
 */
@Composable
fun AppNavHost(
    sessionState: SessionState,
    showDemoHints: Boolean,
    startWithUnlock: Boolean,
    canUnlockWithBiometrics: () -> Boolean,
) {
    val navController = rememberNavController()
    val goToMain: () -> Unit = {
        // Login screens leave the back stack: Back from Home exits the app.
        navController.navigate(MainRoute) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    // The signed-in area is guarded by the session, not by individual screens: logout and
    // inactivity timeout both end up here. Checked on every navigation as well as on every
    // session change, so Main can't be reached or kept without an active session.
    val backStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(sessionState, backStackEntry) {
        val inMain = backStackEntry?.destination?.hasRoute(MainRoute::class) == true
        if (sessionState is SessionState.SignedOut && inMain) {
            val expired = sessionState.reason == SignOutReason.INACTIVITY_TIMEOUT
            val target: Any = if (canUnlockWithBiometrics()) UnlockDestination else LoginDestination(sessionExpired = expired)
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val startDestination: Any = if (startWithUnlock) UnlockDestination else LoginDestination()

    NavHost(navController = navController, startDestination = startDestination) {
        unlockScreen(
            onUnlocked = goToMain,
            onUsePassword = {
                navController.navigateToLogin {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
        )
        loginFlow(navController, showDemoHint = showDemoHints, onLoggedIn = goToMain)
        composable<MainRoute> {
            // Nothing from the signed-in area is drawn while the redirect above is in flight.
            if (sessionState is SessionState.SignedIn) MainScreen()
        }
    }
}
