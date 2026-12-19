package com.amanjham.retailbanking.feature.cards

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.amanjham.retailbanking.core.designsystem.component.PlaceholderScreen
import kotlinx.serialization.Serializable

@Serializable
data object CardsDestination

/** Placeholder: out of scope for the assessment, kept as its own module so it can grow independently. */
fun NavGraphBuilder.cardsScreen() {
    composable<CardsDestination> {
        PlaceholderScreen(
            icon = Icons.Outlined.CreditCard,
            title = stringResource(R.string.cards_title),
            message = stringResource(R.string.cards_placeholder),
        )
    }
}
