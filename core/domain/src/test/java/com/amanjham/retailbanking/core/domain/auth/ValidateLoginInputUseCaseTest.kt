package com.amanjham.retailbanking.core.domain.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateLoginInputUseCaseTest {

    private val validate = ValidateLoginInputUseCase()

    @Test
    fun `valid when both fields are filled`() {
        assertTrue(validate("testuser", "Password123").isValid)
    }

    @Test
    fun `username is required`() {
        val result = validate("", "Password123")
        assertEquals(FieldError.REQUIRED, result.usernameError)
        assertEquals(null, result.passwordError)
        assertFalse(result.isValid)
    }

    @Test
    fun `whitespace-only username counts as empty`() {
        assertEquals(FieldError.REQUIRED, validate("   ", "Password123").usernameError)
    }

    @Test
    fun `password is required`() {
        val result = validate("testuser", "")
        assertEquals(FieldError.REQUIRED, result.passwordError)
        assertFalse(result.isValid)
    }

    @Test
    fun `reports both errors at once`() {
        val result = validate("", "")
        assertEquals(FieldError.REQUIRED, result.usernameError)
        assertEquals(FieldError.REQUIRED, result.passwordError)
    }
}
