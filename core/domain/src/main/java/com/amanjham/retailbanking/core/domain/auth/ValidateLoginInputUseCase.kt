package com.amanjham.retailbanking.core.domain.auth

import javax.inject.Inject

enum class FieldError { REQUIRED }

data class LoginInputValidation(
    val usernameError: FieldError? = null,
    val passwordError: FieldError? = null,
) {
    val isValid: Boolean get() = usernameError == null && passwordError == null
}

/** Checks the login form before anything is sent. Credentials themselves are checked by [AuthRepository]. */
class ValidateLoginInputUseCase @Inject constructor() {
    operator fun invoke(username: String, password: String): LoginInputValidation =
        LoginInputValidation(
            usernameError = if (username.isBlank()) FieldError.REQUIRED else null,
            passwordError = if (password.isEmpty()) FieldError.REQUIRED else null,
        )
}
