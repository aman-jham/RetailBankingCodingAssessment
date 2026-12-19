package com.amanjham.retailbanking.feature.payments

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.amanjham.retailbanking.core.designsystem.component.PlaceholderScreen
import kotlinx.serialization.Serializable

@Serializable
data object PaymentsDestination

/** Placeholder: out of scope for the assessment, kept as its own module so it can grow independently. */
fun NavGraphBuilder.paymentsScreen() {
    composable<PaymentsDestination> {
        PlaceholderScreen(
            icon = Icons.Outlined.SwapHoriz,
            title = stringResource(R.string.payments_title),
            message = stringResource(R.string.payments_placeholder),
        )
    }
}
