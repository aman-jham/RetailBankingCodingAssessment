package com.amanjham.retailbanking.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amanjham.retailbanking.core.designsystem.component.DetailRow
import com.amanjham.retailbanking.core.designsystem.component.LoadingState
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.ui.ErrorState
import com.amanjham.retailbanking.core.ui.biometric.rememberBiometricAuthenticator
import com.amanjham.retailbanking.core.ui.R as UiR

@Composable
fun ProfileRoute(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val authenticator = rememberBiometricAuthenticator()
    val biometricAvailable = authenticator?.isAvailable() == true
    val title = stringResource(UiR.string.biometric_prompt_enable_title)
    val subtitle = stringResource(UiR.string.biometric_prompt_subtitle)
    val cancel = stringResource(UiR.string.biometric_prompt_cancel)

    ProfileScreen(
        state = state,
        biometricEnabled = biometricEnabled,
        biometricAvailable = biometricAvailable,
        onBiometricChange = { enable ->
            val cipher = if (enable) viewModel.biometricEnrollmentCipher() else null
            if (enable && authenticator != null && cipher != null) {
                // The token is saved only with the cipher this biometric check unlocks.
                authenticator.authenticate(cipher, title, subtitle, cancel, onSuccess = viewModel::onBiometricEnabled)
            } else if (!enable) {
                viewModel.onBiometricDisabled()
            }
        },
        onRetry = viewModel::onRetry,
        onLogout = viewModel::onLogout,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    onBiometricChange: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
) {
    when (state) {
        ProfileUiState.Loading -> LoadingState()
        is ProfileUiState.Error -> ErrorState(state.error, onRetry)
        is ProfileUiState.Content ->
            ProfileContent(state.customer, biometricEnabled, biometricAvailable, onBiometricChange, onLogout)
    }
}

@Composable
private fun ProfileContent(
    customer: Customer,
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    onBiometricChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(customer.name, style = MaterialTheme.typography.headlineSmall)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow(stringResource(R.string.profile_username), customer.username)
                DetailRow(stringResource(R.string.profile_email), customer.email)
                DetailRow(stringResource(R.string.profile_phone), customer.phone)
                DetailRow(stringResource(R.string.profile_city), customer.city)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .toggleable(
                        value = biometricEnabled,
                        enabled = biometricAvailable,
                        role = Role.Switch,
                        onValueChange = onBiometricChange,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.profile_biometric_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(
                            if (biometricAvailable) R.string.profile_biometric_summary else R.string.profile_biometric_unavailable,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // The whole row is the toggle, so the switch itself takes no clicks.
                Switch(checked = biometricEnabled, onCheckedChange = null, enabled = biometricAvailable)
            }
        }
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("logout"),
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
            Text(stringResource(R.string.profile_logout), modifier = Modifier.padding(start = 8.dp))
        }
    }
}
