package com.amanjham.retailbanking.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amanjham.retailbanking.core.designsystem.component.DetailRow
import com.amanjham.retailbanking.core.designsystem.component.LoadingState
import com.amanjham.retailbanking.core.model.Account
import com.amanjham.retailbanking.core.ui.format.formatForDisplay
import com.amanjham.retailbanking.core.ui.icon
import com.amanjham.retailbanking.core.ui.labelRes

@Composable
fun AccountDetailsRoute(viewModel: AccountDetailsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountDetailsScreen(state)
}

@Composable
fun AccountDetailsScreen(state: AccountDetailsUiState) {
    when (state) {
        AccountDetailsUiState.Loading -> LoadingState()
        AccountDetailsUiState.NotFound -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.account_details_not_found))
        }
        is AccountDetailsUiState.Content -> AccountDetailsContent(state.account)
    }
}

@Composable
private fun AccountDetailsContent(account: Account) {
    val typeLabel = stringResource(account.type.labelRes())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(account.type.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(typeLabel, style = MaterialTheme.typography.titleMedium)
                Text(
                    account.balance.formatForDisplay(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(R.string.home_available_balance),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow(stringResource(R.string.account_details_type), typeLabel)
                DetailRow(stringResource(R.string.account_details_number), account.maskedNumber)
                DetailRow(stringResource(R.string.account_details_currency), account.balance.currencyCode)
            }
        }
        Text(
            stringResource(R.string.account_details_transactions),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
