package com.amanjham.retailbanking.feature.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amanjham.retailbanking.core.designsystem.component.BankLogo

@Composable
fun OtpRoute(
    showDemoHint: Boolean,
    onVerified: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: OtpViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.verified) {
        if (state.verified) onVerified()
    }

    OtpScreen(
        state = state,
        showDemoHint = showDemoHint,
        onCodeChange = viewModel::onCodeChange,
        onVerify = viewModel::onVerify,
        onBackToLogin = onBackToLogin,
    )
}

@Composable
fun OtpScreen(
    state: OtpUiState,
    showDemoHint: Boolean,
    onCodeChange: (String) -> Unit,
    onVerify: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BankLogo(size = 64.dp)
            Text(stringResource(R.string.otp_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.otp_subtitle),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = { Text(stringResource(R.string.otp_code)) },
                singleLine = true,
                enabled = !state.isLoading && state.error != OtpError.Restart,
                isError = state.error != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onVerify() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentType = ContentType.SmsOtpCode }
                    .testTag("otp_code"),
            )

            state.error?.let { error ->
                Text(
                    text = when (error) {
                        is OtpError.Invalid ->
                            pluralStringResource(R.plurals.otp_error_invalid, error.attemptsLeft, error.attemptsLeft)
                        OtpError.Restart -> stringResource(R.string.otp_error_restart)
                    },
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            Button(
                onClick = onVerify,
                enabled = state.canVerify,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("otp_verify"),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.otp_verify))
                }
            }

            TextButton(onClick = onBackToLogin) {
                Text(stringResource(R.string.otp_back_to_login))
            }

            if (showDemoHint) {
                Text(
                    stringResource(R.string.otp_demo_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
