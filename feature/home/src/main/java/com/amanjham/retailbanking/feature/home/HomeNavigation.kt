package com.amanjham.retailbanking.feature.home

import androidx.compose.material3.SnackbarHostState
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

/** The Home tab's graph: its own back stack, so details stay inside the tab. */
@Serializable
data object HomeGraph

@Serializable
data object HomeDestination

@Serializable
data class AccountDetailsDestination(val accountId: String)

fun NavDestination?.isAccountDetails(): Boolean = this?.hasRoute(AccountDetailsDestination::class) == true

fun NavGraphBuilder.homeGraph(navController: NavController, snackbarHostState: SnackbarHostState) {
    navigation<HomeGraph>(startDestination = HomeDestination) {
        composable<HomeDestination> {
            HomeRoute(
                snackbarHostState = snackbarHostState,
                onAccountClick = { id -> navController.navigate(AccountDetailsDestination(id)) },
            )
        }
        composable<AccountDetailsDestination> { AccountDetailsRoute() }
    }
}
