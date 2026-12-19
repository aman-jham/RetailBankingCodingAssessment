package com.amanjham.retailbanking.core.domain.session

/** Whether the user chose to unlock the app with biometrics instead of logging in again. */
interface BiometricSettings {
    var isEnabled: Boolean
}
