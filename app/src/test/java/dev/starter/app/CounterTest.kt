package dev.starter.app

import dev.starter.app.domain.*
import org.junit.Assert.*
import org.junit.Test

class CounterTest {
    @Test fun countBoundaries() {
        assertEquals(0, nextTotal(0, -1))
        assertEquals(42, nextTotal(41, 1))
        assertEquals(Int.MAX_VALUE, nextTotal(Int.MAX_VALUE, 1))
    }

    @Test fun existingThemeKeys() {
        assertEquals(Appearance.Dark, Appearance.from("dark"))
        assertEquals(Appearance.System, Appearance.from("unknown"))
        assertEquals(Appearance.System, Appearance.from(null))
    }

    @Test fun localizedDigits() {
        assertEquals("۱۲۳۴۵۶۷۸۹۰", formatTotal(1234567890, true))
        assertEquals("42", formatTotal(42, false))
    }
}
