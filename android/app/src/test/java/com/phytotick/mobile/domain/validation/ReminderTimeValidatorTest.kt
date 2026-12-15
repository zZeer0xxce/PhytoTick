package com.phytotick.mobile.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTimeValidatorTest {
    @Test
    fun `valid time is accepted`() {
        assertNull(
            ReminderTimeValidator.validate("09:00"),
        )

        assertNull(
            ReminderTimeValidator.validate("23:59"),
        )

        assertNull(
            ReminderTimeValidator.validate("00:00"),
        )
    }

    @Test
    fun `hour above 23 is rejected`() {
        assertEquals(
            "Введите время в формате 00:00–23:59.",
            ReminderTimeValidator.validate("24:00"),
        )
    }

    @Test
    fun `minute above 59 is rejected`() {
        assertEquals(
            "Введите время в формате 00:00–23:59.",
            ReminderTimeValidator.validate("12:60"),
        )
    }

    @Test
    fun `time without leading zero is rejected`() {
        assertEquals(
            "Введите время в формате 00:00–23:59.",
            ReminderTimeValidator.validate("9:00"),
        )
    }
}
