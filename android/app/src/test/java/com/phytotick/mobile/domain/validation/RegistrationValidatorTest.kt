package com.phytotick.mobile.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationValidatorTest {
    @Test
    fun `valid registration has no errors`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна Морозова",
                email = "anna@example.com",
                password = "GreenPlant123",
                termsAccepted = true,
            )

        assertFalse(result.hasErrors)
        assertNull(result.name)
        assertNull(result.email)
        assertNull(result.password)
        assertNull(result.terms)
    }

    @Test
    fun `blank name is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "   ",
                email = "anna@example.com",
                password = "GreenPlant123",
                termsAccepted = true,
            )

        assertEquals(
            "Введите ваше имя.",
            result.name,
        )
    }

    @Test
    fun `invalid email is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна",
                email = "not-an-email",
                password = "GreenPlant123",
                termsAccepted = true,
            )

        assertEquals(
            "Введите корректный email.",
            result.email,
        )
    }

    @Test
    fun `short password is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна",
                email = "anna@example.com",
                password = "abc123",
                termsAccepted = true,
            )

        assertEquals(
            "Пароль должен содержать не менее 8 символов.",
            result.password,
        )
    }

    @Test
    fun `password without digit is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна",
                email = "anna@example.com",
                password = "GreenPlant",
                termsAccepted = true,
            )

        assertEquals(
            "Добавьте в пароль хотя бы одну цифру.",
            result.password,
        )
    }

    @Test
    fun `terms must be accepted`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна",
                email = "anna@example.com",
                password = "GreenPlant123",
                termsAccepted = false,
            )

        assertEquals(
            "Необходимо принять условия использования.",
            result.terms,
        )

        assertTrue(result.hasErrors)
    }

    @Test
    fun `name longer than forty characters is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "А".repeat(41),
                email = "anna@example.com",
                password = "GreenPlant123",
                termsAccepted = true,
            )

        assertEquals(
            "Имя не должно превышать 40 символов.",
            result.name,
        )
    }

    @Test
    fun `name with unsupported characters is rejected`() {
        val result =
            RegistrationValidator.validate(
                name = "Анна123",
                email = "anna@example.com",
                password = "GreenPlant123",
                termsAccepted = true,
            )

        assertEquals(
            "Имя может содержать только буквы, пробелы и дефис.",
            result.name,
        )
    }
}
