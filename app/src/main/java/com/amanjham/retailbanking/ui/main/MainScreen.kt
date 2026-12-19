package com.amanjham.retailbanking.ui.main

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amanjham.retailbanking.R
import com.amanjham.retailbanking.feature.cards.CardsDestination
import com.amanjham.retailbanking.feature.cards.cardsScreen
import com.amanjham.retailbanking.feature.home.HomeGraph
import com.amanjham.retailbanking.feature.home.homeGraph
import com.amanjham.retailbanking.feature.home.isAccountDetails
import com.amanjham.retailbanking.feature.payments.PaymentsDestination
import com.amanjham.retailbanking.feature.payments.paymentsScreen
import com.amanjham.retailbanking.feature.profile.ProfileDestination
import com.amanjham.retailbanking.feature.profile.profileScreen
import kotlin.reflect.KClass
import com.amanjham.retailbanking.core.designsystem.R as DesignR
import com.amanjham.retailbanking.feature.home.R as HomeR


enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @param:StringRes val label: Int,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    HOME(HomeGraph, HomeGraph::class, R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    PAYMENTS(PaymentsDestination, PaymentsDestination::class, R.string.tab_payments, Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz),
    CARDS(CardsDestination, CardsDestination::class, R.string.tab_cards, Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    PROFILE(ProfileDestination, ProfileDestination::class, R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
}

/** Signed-in area: bottom navigation with one back stack per tab. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTab = TopLevelDestination.entries.firstOrNull { currentDestination.isInTab(it) }
        ?: TopLevelDestination.HOME

    Scaffold(
        topBar = {
            val isDetails = currentDestination.isAccountDetails()
            CenterAlignedTopAppBar(
                title = {
                    Text(stringResource(if (isDetails) HomeR.string.account_details_title else currentTab.label))
                },
                navigationIcon = {
                    if (isDetails) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(DesignR.string.navigate_back),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { tab ->
                    val selected = tab == currentTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateToTab(tab) },
                        icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeGraph,
            modifier = Modifier.padding(padding),
        ) {
            homeGraph(navController, snackbarHostState)
            paymentsScreen()
            cardsScreen()
            profileScreen()
        }
    }
}

private fun NavDestination?.isInTab(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

/**
 * Switches tab the standard way: one entry per tab on the stack, each tab's state saved
 * and restored, so screens (and their ViewModels) are not recreated and data is not refetched.
 * Back from any tab returns to Home.
 */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
