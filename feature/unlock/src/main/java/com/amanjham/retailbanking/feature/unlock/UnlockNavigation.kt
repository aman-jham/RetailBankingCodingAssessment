package com.amanjham.retailbanking.feature.unlock

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object UnlockDestination

/** Biometric unlock of a saved session. Shown instead of login when one exists. */
fun NavGraphBuilder.unlockScreen(onUnlocked: () -> Unit, onUsePassword: () -> Unit) {
    composable<UnlockDestination> {
        UnlockRoute(onUnlocked = onUnlocked, onUsePassword = onUsePassword)
    }
}
