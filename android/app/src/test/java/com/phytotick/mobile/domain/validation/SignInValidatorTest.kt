package com.phytotick.mobile.domain.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInValidatorTest {
    @Test
    fun `valid credentials pass validation`() {
        assertTrue(
            SignInValidator.isValid(
                "anna@example.com",
                "password",
            ),
        )
    }

    @Test
    fun `invalid email does not pass validation`() {
        assertFalse(
            SignInValidator.isValid(
                "anna.example.com",
                "password",
            ),
        )

        assertNull(
            SignInValidator.validatePassword("password"),
        )
    }

    @Test
    fun `blank password does not pass validation`() {
        assertFalse(
            SignInValidator.isValid(
                "anna@example.com",
                " ",
            ),
        )
    }
}
