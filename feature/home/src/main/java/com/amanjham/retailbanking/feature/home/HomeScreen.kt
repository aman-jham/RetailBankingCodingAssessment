package com.amanjham.retailbanking.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amanjham.retailbanking.core.designsystem.component.DetailRow
import com.amanjham.retailbanking.core.designsystem.component.LoadingState
import com.amanjham.retailbanking.core.model.Account
import com.amanjham.retailbanking.core.model.AccountType
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.ui.ErrorState
import com.amanjham.retailbanking.core.ui.format.formatForDisplay
import com.amanjham.retailbanking.core.ui.icon
import com.amanjham.retailbanking.core.ui.labelRes

@Composable
fun HomeRoute(
    snackbarHostState: SnackbarHostState,
    onAccountClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val refreshFailedMessage = stringResource(R.string.home_refresh_failed)
    val refreshError = (state as? HomeUiState.Content)?.refreshError
    LaunchedEffect(refreshError) {
        if (refreshError != null) {
            snackbarHostState.showSnackbar(refreshFailedMessage)
            viewModel.onRefreshErrorShown()
        }
    }

    HomeScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
        onAccountClick = onAccountClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAccountClick: (String) -> Unit,
) {
    when (state) {
        HomeUiState.Loading -> LoadingState()
        is HomeUiState.Error -> ErrorState(state.error, onRetry)
        is HomeUiState.Content -> PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            HomeContent(state.customer, state.accounts, onAccountClick)
        }
    }
}

@Composable
private fun HomeContent(customer: Customer, accounts: List<Account>, onAccountClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.home_welcome, customer.name),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }
        item { CustomerCard(customer) }
        item {
            Text(
                stringResource(R.string.home_accounts),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { heading() },
            )
        }
        items(accounts, key = { it.id }) { account ->
            AccountCard(account, onClick = { onAccountClick(account.id) })
        }
    }
}

@Composable
private fun CustomerCard(customer: Customer) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.home_your_details), style = MaterialTheme.typography.titleMedium)
            DetailRow(stringResource(R.string.home_name), customer.name)
            DetailRow(stringResource(R.string.home_username), customer.username)
            DetailRow(stringResource(R.string.home_email), customer.email)
        }
    }
}

@Composable
private fun AccountCard(account: Account, onClick: () -> Unit) {
    val typeLabel = stringResource(account.type.labelRes())
    val balance = account.balance.formatForDisplay()
    // Read as one sentence by screen readers instead of "star star star star".
    val summary = stringResource(R.string.account_a11y_summary, typeLabel, account.number.takeLast(4), balance)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            // The tag must come before clearAndSetSemantics, which clears everything after it.
            .testTag("account_${account.id}")
            .clickable(onClick = onClick)
            .clearAndSetSemantics { contentDescription = summary },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(account.type.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(typeLabel, style = MaterialTheme.typography.titleSmall)
                Text(account.maskedNumber, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(balance, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(R.string.home_available_balance),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
