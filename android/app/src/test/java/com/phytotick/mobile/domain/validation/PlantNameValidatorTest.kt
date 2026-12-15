package com.phytotick.mobile.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlantNameValidatorTest {
    @Test
    fun `valid plant name is accepted`() {
        assertNull(
            PlantNameValidator.validate("Санни"),
        )

        assertNull(
            PlantNameValidator.validate("  Монстера  "),
        )
    }

    @Test
    fun `blank plant name is rejected`() {
        assertEquals(
            "Введите название растения.",
            PlantNameValidator.validate("   "),
        )
    }

    @Test
    fun `one character plant name is rejected`() {
        assertEquals(
            "Название должно содержать не менее 2 символов.",
            PlantNameValidator.validate("A"),
        )
    }

    @Test
    fun `plant name longer than forty characters is rejected`() {
        assertEquals(
            "Название не должно превышать 40 символов.",
            PlantNameValidator.validate("Р".repeat(41)),
        )
    }
}
