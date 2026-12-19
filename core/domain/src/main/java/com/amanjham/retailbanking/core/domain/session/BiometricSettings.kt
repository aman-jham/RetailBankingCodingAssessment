package com.amanjham.retailbanking.core.domain.session

/** Whether the user chose to unlock the app with biometrics instead of logging in again. */
interface BiometricSettings {
    var isEnabled: Boolean

    /** Id of the user who turned biometric unlock on, i.e. whose session is saved. */
    var ownerId: String?
}
