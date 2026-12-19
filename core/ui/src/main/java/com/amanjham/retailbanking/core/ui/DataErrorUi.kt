package com.amanjham.retailbanking.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.amanjham.retailbanking.core.designsystem.component.ErrorState
import com.amanjham.retailbanking.core.model.DataError

/** A user-facing message for each kind of data error. */
@Composable
fun DataError.message(): String = when (this) {
    DataError.Network -> stringResource(R.string.error_network)
    is DataError.Server -> stringResource(R.string.error_server, code)
    DataError.NoData -> stringResource(R.string.error_no_data)
    DataError.Unknown -> stringResource(R.string.error_unknown)
}

@Composable
fun ErrorState(error: DataError, onRetry: () -> Unit, modifier: Modifier = Modifier) =
    ErrorState(message = error.message(), onRetry = onRetry, modifier = modifier)
