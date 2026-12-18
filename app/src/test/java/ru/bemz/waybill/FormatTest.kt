package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.bemz.waybill.util.Format

class FormatTest {

    @Test
    fun tripNumber_hasSixDigits() = assertEquals("ПЛ-2026-000008", Format.tripNumber(2026, 8))

    @Test
    fun shortName() {
        assertEquals("Орлова М.В.", Format.shortName("Орлова Марина Викторовна"))
        assertEquals("Орлова", Format.shortName("Орлова"))
    }

    @Test
    fun num_withoutExtraZeros() {
        assertEquals("85", Format.num(85.0))
        assertEquals("28,4", Format.num(28.4))
        assertEquals("2,5", Format.num(2.5))
        assertEquals("3,33", Format.num(10.0 / 3))
    }
}
