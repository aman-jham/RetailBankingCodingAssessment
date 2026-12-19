package com.amanjham.retailbanking.feature.unlock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amanjham.retailbanking.core.designsystem.component.BankLogo
import com.amanjham.retailbanking.core.ui.biometric.rememberBiometricAuthenticator
import com.amanjham.retailbanking.core.ui.R as UiR

@Composable
fun UnlockRoute(
    onUnlocked: () -> Unit,
    onUsePassword: () -> Unit,
    viewModel: UnlockViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val authenticator = rememberBiometricAuthenticator()
    val title = stringResource(UiR.string.biometric_prompt_title)
    val subtitle = stringResource(UiR.string.biometric_prompt_subtitle)
    val cancel = stringResource(UiR.string.biometric_prompt_cancel)

    val prompt: () -> Unit = {
        val cipher = if (authenticator?.isAvailable() == true) viewModel.unlockCipher() else null
        if (authenticator != null && cipher != null) {
            authenticator.authenticate(cipher, title, subtitle, cancel, onSuccess = viewModel::onBiometricSuccess)
        } else {
            // Biometrics were removed or changed since unlock was turned on.
            onUsePassword()
        }
    }

    LaunchedEffect(Unit) { prompt() }
    LaunchedEffect(state.unlocked) { if (state.unlocked) onUnlocked() }

    UnlockScreen(state = state, onUnlock = prompt, onUsePassword = onUsePassword)
}

@Composable
fun UnlockScreen(state: UnlockUiState, onUnlock: () -> Unit, onUsePassword: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            BankLogo()
            Text(stringResource(R.string.unlock_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(if (state.failed) R.string.unlock_failed else R.string.unlock_subtitle),
                textAlign = TextAlign.Center,
                color = if (state.failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!state.failed) {
                Button(
                    onClick = onUnlock,
                    enabled = !state.isUnlocking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    if (state.isUnlocking) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Fingerprint, contentDescription = null)
                        Text(stringResource(R.string.unlock_button), Modifier.padding(start = 8.dp))
                    }
                }
            }
            TextButton(onClick = onUsePassword) { Text(stringResource(R.string.unlock_use_password)) }
        }
    }
}
