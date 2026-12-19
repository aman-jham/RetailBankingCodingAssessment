package com.amanjham.retailbanking.feature.login

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
data class LoginDestination(val sessionExpired: Boolean = false)

@Serializable
data object OtpDestination

fun NavController.navigateToLogin(sessionExpired: Boolean = false, builder: NavOptionsBuilder.() -> Unit = {}) =
    navigate(LoginDestination(sessionExpired), builder)

/**
 * Login flow: password, then one-time code. [onLoggedIn] is called once the session has started;
 * the app decides where to go next.
 */
fun NavGraphBuilder.loginFlow(
    navController: NavController,
    showDemoHint: Boolean,
    onLoggedIn: () -> Unit,
) {
    composable<LoginDestination> { entry ->
        LoginRoute(
            sessionExpired = entry.toRoute<LoginDestination>().sessionExpired,
            showDemoHint = showDemoHint,
            onOtpRequired = { navController.navigate(OtpDestination) },
        )
    }
    composable<OtpDestination> {
        OtpRoute(
            showDemoHint = showDemoHint,
            onVerified = onLoggedIn,
            onBackToLogin = { navController.popBackStack() },
        )
    }
}
